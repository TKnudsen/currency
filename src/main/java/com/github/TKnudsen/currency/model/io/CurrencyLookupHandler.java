package com.github.TKnudsen.currency.model.io;

import java.io.File;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.github.TKnudsen.ComplexDataObject.model.tools.DateFormatTools;
import com.github.TKnudsen.ComplexDataObject.model.tools.DateTools;
import com.github.TKnudsen.currency.api.openexchangerates.CurrencyDateNotAvailableException;
import com.github.TKnudsen.currency.api.openexchangerates.exceptions.CurrencyLookupException;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonIO;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateComplexDataObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObjects;
import com.github.TKnudsen.currency.model.io.sql.ICurrencySource;
import com.github.TKnudsen.currency.model.io.web.CurrencyLookupParser;
import com.github.TKnudsen.currency.transform.CurrencyJsonTransform;

/**
 * Handles currency exchange rate lookups by date.
 *
 * <p>
 * The handler keeps a lazy-loaded in-memory cache. Missing dates are loaded
 * from the configured currency source or, if needed, from the OpenExchangeRates
 * API.
 * </p>
 *
 * <p>
 * The handler is instance-based. Each instance owns its own cache and fetch
 * coordination state.
 * </p>
 *
 * @version 2.1 revised in March 2026
 * @since 2022
 */
public class CurrencyLookupHandler {

	private static final Logger LOG = Logger.getLogger(CurrencyLookupHandler.class.getName());

	private static final Path FOLDER = Path.of("data/currency/lookup/");

	private static final int HOUR_DATA_UNAVAILABLE_BEFORE = 8;
	private static final int HOUR_DATA_UNRELIABLE_AFTER = 21;

	private static final int MAX_API_RETRY_ATTEMPTS = 3;
	private static final long API_RETRY_SLEEP_MS = 100L;

	private final ICurrencySource currencySource;
	private final String globalResourcesDir;

	private volatile Map<String, CurrencyDateComplexDataObject> currencyLazyLookup;
	private final ReentrantLock lazyLookupLock = new ReentrantLock();

	/**
	 * Dates currently being fetched from the API. A date is removed after success
	 * or failure.
	 */
	private final Set<String> inFlightApiFetches = ConcurrentHashMap.newKeySet();

	/**
	 * Creates a handler with the given primary currency source.
	 *
	 * <p>
	 * The source is used both for the initial lazy cache load and for persistence
	 * of newly fetched currency data.
	 * </p>
	 *
	 * @param currencySource primary source for loading and persisting currency data
	 * @param globalResourcesDir the directory where currencies are saved to file. Null
	 *                     for the default location.
	 */
	public CurrencyLookupHandler(ICurrencySource currencySource, String globalResourcesDir) {
		this.currencySource = Objects.requireNonNull(currencySource, "currencySource must not be null");
		this.globalResourcesDir = globalResourcesDir;
	}

	/**
	 * Replaces the in-memory cache with the given currency data.
	 *
	 * <p>
	 * This method is mainly intended for tests or offline setup. It replaces the
	 * whole current cache. It does not merge with existing cache content. Null or
	 * empty input is ignored.
	 * </p>
	 *
	 * @param currencies currency objects to place into the cache
	 */
	public void setCurrencyLookup(Collection<CurrencyDateComplexDataObject> currencies) {
		if (currencies == null || currencies.isEmpty())
			return;

		Map<String, CurrencyDateComplexDataObject> map = new ConcurrentHashMap<>();
		for (CurrencyDateComplexDataObject cdo : currencies)
			map.put(cdo.getCurrencyDateUTC(), cdo);

		currencyLazyLookup = map;
		inFlightApiFetches.clear();
	}

	/**
	 * Returns currency data for the given date.
	 *
	 * @param date lookup date
	 * @return currency data for the resolved internal date
	 * @throws CurrencyDateNotAvailableException if no data can be obtained
	 * @throws SQLException                      if loading from the primary source
	 *                                           fails
	 */
	public CurrencyDateComplexDataObject getCurrencyLookup(Date date)
			throws CurrencyDateNotAvailableException, SQLException {
		Objects.requireNonNull(date, "date must not be null");

		if (date.getTime() > System.currentTimeMillis())
			throw new IllegalArgumentException(
					"CurrencyLookupHandler: cannot retrieve currency rates for a future date: " + date);

		String internalDate = resolveInternalDate(date);

		if (internalDate.compareTo(DateFormatTools.today()) > 0)
			throw new IllegalArgumentException("CurrencyLookupHandler: resolved internal date " + internalDate
					+ " is still in the future (input date: " + date + ")");

		for (int retry = 0; retry <= MAX_API_RETRY_ATTEMPTS; retry++) {
			Map<String, CurrencyDateComplexDataObject> cache = getCurrencyLazyLookup();
			CurrencyDateComplexDataObject cached = cache.get(internalDate);
			if (cached != null)
				return cached;

			boolean fetchStartedByThisThread = inFlightApiFetches.add(internalDate);

			if (fetchStartedByThisThread) {
				try {
					return fetchFromApi(internalDate, cache);
				} finally {
					inFlightApiFetches.remove(internalDate);
				}
			}

			if (retry == MAX_API_RETRY_ATTEMPTS)
				break;

			try {
				Thread.sleep(API_RETRY_SLEEP_MS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
		}

		throw new CurrencyDateNotAvailableException("CurrencyLookupHandler: data for " + internalDate
				+ " unavailable after " + MAX_API_RETRY_ATTEMPTS + " retry attempt(s)");
	}

	/**
	 * Resolves the internal lookup date.
	 *
	 * <p>
	 * For today's date, the method adjusts the lookup time to avoid known API
	 * publication windows with missing or unstable data.
	 * </p>
	 *
	 * @param date input date
	 * @return lookup date string
	 */
	private String resolveInternalDate(Date date) {
		String internalDate = DateFormatTools.pruneDate(date);
		if (!internalDate.equals(DateFormatTools.today()))
			return internalDate;

		LocalDateTime ldt = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
		int hour = ldt.getHour();

		Date adjusted = date;
		if (hour > HOUR_DATA_UNRELIABLE_AFTER)
			adjusted = DateTools.addDateOrTime(adjusted, Calendar.HOUR, -2);
		else if (hour < HOUR_DATA_UNAVAILABLE_BEFORE)
			adjusted = DateTools.addDateOrTime(adjusted, Calendar.HOUR, -(hour + 2));

		return DateFormatTools.pruneDate(adjusted);
	}

	/**
	 * Fetches missing currency data from the API.
	 *
	 * @param internalDate resolved lookup date
	 * @param cache        current cache reference
	 * @return converted currency data
	 * @throws CurrencyDateNotAvailableException if the API cannot provide data
	 * @throws SQLException                      if cache initialization from the
	 *                                           primary source fails
	 */
	private CurrencyDateComplexDataObject fetchFromApi(String internalDate,
			Map<String, CurrencyDateComplexDataObject> cache) throws CurrencyDateNotAvailableException, SQLException {

		CurrencyLookupJsonObject apiResponse;
		try {
			apiResponse = CurrencyLookupParser.retrieveCurrencyLookup(internalDate);
		} catch (CurrencyLookupException e) {
			throw new CurrencyDateNotAvailableException(
					"CurrencyLookupHandler: API lookup failed for date " + internalDate, e);
		}

		String responseBody = apiResponse.toString();

		if (responseBody.contains("Historical rates for the requested date are not available"))
			throw new CurrencyDateNotAvailableException(
					"CurrencyLookupHandler: historical rates not available for date: " + internalDate);

		if (responseBody.contains("Access restricted until"))
			throw new IllegalStateException(
					"CurrencyLookupHandler: API key is restricted. Update the API key. Response: " + responseBody);

		CurrencyDateComplexDataObject eurBasedLowerCase = CurrencyJsonTransform.toEurBased(apiResponse);
		CurrencyDateComplexDataObject eurBasedUpperCase = CurrencyJsonTransform
				.transformCurrencyObject(eurBasedLowerCase, CurrencyDateObjects.DATE_ATTRIBUTE);

		Objects.requireNonNull(eurBasedLowerCase.getAttribute(CurrencyDateObjects.DATE_ATTRIBUTE),
				"date column must not be null for currency object " + eurBasedLowerCase);

		cache.put(internalDate, eurBasedUpperCase);

		// Current behavior:
		// cache uses upper-case currency identifiers
		// persistence keeps the lower-case converted object
		persistToStores(eurBasedLowerCase, apiResponse);

		return eurBasedUpperCase;
	}

	/**
	 * Persists fetched data to the primary source and to the JSON archive.
	 *
	 * <p>
	 * This method never throws. Persistence failures are logged but do not affect
	 * the caller.
	 * </p>
	 *
	 * @param cdo         converted domain object
	 * @param apiResponse raw API response
	 */
	private void persistToStores(CurrencyDateComplexDataObject cdo, CurrencyLookupJsonObject apiResponse) {
		try {
			currencySource.uploadCurrenciesForDate(cdo);
		} catch (Exception e) {
			LOG.log(Level.SEVERE,
					"CurrencyLookupHandler: failed to persist to primary store for date " + cdo.getCurrencyDateUTC(),
					e);
		}

		try {
			String fileName = globalResourcesDir + File.separator
					+ FOLDER.resolve(cdo.getCurrencyDateUTC() + ".json").toString();
			CurrencyLookupJsonIO.writeFile(fileName, apiResponse);
		} catch (Exception e) {
			LOG.log(Level.WARNING,
					"CurrencyLookupHandler: failed to write JSON archive for date " + cdo.getCurrencyDateUTC(), e);
		}
	}

	/**
	 * Returns the lazy in-memory cache. Loads it from the primary source if needed.
	 *
	 * @return currency cache
	 * @throws SQLException if loading from the primary source fails
	 */
	private Map<String, CurrencyDateComplexDataObject> getCurrencyLazyLookup() throws SQLException {
		if (currencyLazyLookup != null)
			return currencyLazyLookup;

		lazyLookupLock.lock();
		try {
			if (currencyLazyLookup != null)
				return currencyLazyLookup;

			List<CurrencyDateComplexDataObject> currencies = currencySource.selectDailyCurrencies();
			Map<String, CurrencyDateComplexDataObject> map = new ConcurrentHashMap<>();

			if (currencies != null) {
				for (CurrencyDateComplexDataObject c : currencies)
					map.put(c.getCurrencyDateUTC(), c);
			}

			currencyLazyLookup = map;
			return currencyLazyLookup;
		} finally {
			lazyLookupLock.unlock();
		}
	}

	/**
	 * Returns a sorted snapshot of the current cache.
	 *
	 * <p>
	 * This is useful only when sorted iteration is needed.
	 * </p>
	 *
	 * @return sorted snapshot of the current cache
	 * @throws SQLException if loading from the primary source fails
	 */
	public TreeMap<String, CurrencyDateComplexDataObject> getCurrencyLookupSnapshotSorted() throws SQLException {
		return new TreeMap<>(getCurrencyLazyLookup());
	}
}