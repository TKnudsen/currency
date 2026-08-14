package com.github.TKnudsen.currency.transform;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.function.Function;

import com.github.TKnudsen.ComplexDataObject.model.tools.DateTools;
import com.github.TKnudsen.currency.api.openexchangerates.CurrencyDateNotAvailableException;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;
import com.github.TKnudsen.currency.model.io.CurrencyLookupHandler;
import com.github.TKnudsen.currency.model.io.CurrencyLookupHandlerRegistry;

/**
 * <p>
 * Transforms a {@link Date} into a currency exchange rate multiplier between a
 * source and destination currency.
 * </p>
 *
 * <p>
 * This class uses a {@link CurrencyLookupHandler} to retrieve exchange-rate
 * data for the requested date.
 * </p>
 *
 * <p>
 * Example one-off use:
 * </p>
 *
 * <pre>
 * double rate = CurrencyTransform.transform(handler, "USD", "EUR", someDate);
 * </pre>
 *
 * <p>
 * Example functional use:
 * </p>
 *
 * <pre>
 * Function&lt;Date, Double&gt; lookup = new CurrencyTransform(handler, "USD", "EUR");
 * </pre>
 *
 * @version 2.0 revised in March 2026
 * @since 2022
 */
public class CurrencyTransform implements Function<Date, Double> {

	private static final int MAX_LOOKBACK_DAYS = 7;

	private final CurrencyLookupHandler currencyLookupHandler;
	private final Currencies sourceCurrencyEnum;
	private final Currencies destinationCurrencyEnum;
	private final boolean tryWithOlderDateWhenNoInformationAvailable;

	public CurrencyTransform(String sourceCurrency, String destinationCurrency) {
		this(CurrencyLookupHandlerRegistry.getDefaultHandler(), sourceCurrency, destinationCurrency, true);
	}

	public CurrencyTransform(String sourceCurrency, String destinationCurrency,
			boolean tryWithOlderDateWhenNoInformationAvailable) {
		this(CurrencyLookupHandlerRegistry.getDefaultHandler(), sourceCurrency, destinationCurrency,
				tryWithOlderDateWhenNoInformationAvailable);
	}

	/**
	 * Creates a currency transform with fallback to older dates enabled.
	 *
	 * @param currencyLookupHandler handler used for currency lookup
	 * @param sourceCurrency        source currency code, for example {@code "USD"}
	 * @param destinationCurrency   destination currency code, for example
	 *                              {@code "EUR"}
	 */
	public CurrencyTransform(CurrencyLookupHandler currencyLookupHandler, String sourceCurrency,
			String destinationCurrency) {
		this(currencyLookupHandler, sourceCurrency, destinationCurrency, true);
	}

	/**
	 * Creates a currency transform.
	 *
	 * @param currencyLookupHandler                      handler used for currency
	 *                                                   lookup
	 * @param sourceCurrency                             source currency code, for
	 *                                                   example {@code "USD"}
	 * @param destinationCurrency                        destination currency code,
	 *                                                   for example {@code "EUR"}
	 * @param tryWithOlderDateWhenNoInformationAvailable whether to retry with older
	 *                                                   dates when no data is
	 *                                                   available for the requested
	 *                                                   date
	 */
	public CurrencyTransform(CurrencyLookupHandler currencyLookupHandler, String sourceCurrency,
			String destinationCurrency, boolean tryWithOlderDateWhenNoInformationAvailable) {

		this.currencyLookupHandler = Objects.requireNonNull(currencyLookupHandler,
				"currencyLookupHandler must not be null");
		Objects.requireNonNull(sourceCurrency, "sourceCurrency must not be null");
		Objects.requireNonNull(destinationCurrency, "destinationCurrency must not be null");

		CurrenciesCurrencyConversionTransform transform = new CurrenciesCurrencyConversionTransform();

		String normalizedSource = sourceCurrency.toUpperCase();
		String normalizedDestination = destinationCurrency.toUpperCase();

		this.sourceCurrencyEnum = Objects.requireNonNull(transform.apply(normalizedSource),
				"sourceCurrency could not be converted: " + sourceCurrency);

		this.destinationCurrencyEnum = Objects.requireNonNull(transform.apply(normalizedDestination),
				"destinationCurrency could not be converted: " + destinationCurrency);

		this.tryWithOlderDateWhenNoInformationAvailable = tryWithOlderDateWhenNoInformationAvailable;
	}

	/**
	 * Returns the exchange rate multiplier for the given date.
	 *
	 * @param date date for which to look up the exchange rate
	 * @return exchange rate from source to destination currency
	 */
	@Override
	public Double apply(Date date) {
		Objects.requireNonNull(date, "date must not be null");

		if (sourceCurrencyEnum.equals(destinationCurrencyEnum))
			return 1.0;

		Date lookupDate = date;
		int maxAttempts = tryWithOlderDateWhenNoInformationAvailable ? MAX_LOOKBACK_DAYS + 1 : 1;

		for (int attempt = 0; attempt < maxAttempts; attempt++) {
			try {
				CurrencyDateObject object = currencyLookupHandler.getCurrencyLookup(lookupDate);
				if (object == null)
					throw new IllegalArgumentException(
							"CurrencyTransform: lookup returned null for date " + lookupDate);

				return apply(object);
			} catch (CurrencyDateNotAvailableException e) {
				if (attempt + 1 >= maxAttempts) {
					int fallbackAttempts = Math.max(0, maxAttempts - 1);
					throw new IllegalArgumentException("CurrencyTransform: no data available for date " + date
							+ " after " + fallbackAttempts + " fallback attempt(s)", e);
				}

				lookupDate = DateTools.addDateOrTime(lookupDate, Calendar.DATE, -1);
			} catch (SQLException e) {
				throw new IllegalArgumentException(
						"CurrencyTransform: database error during lookup for date " + lookupDate, e);
			}
		}

		throw new IllegalArgumentException("CurrencyTransform: no data available for date " + date);
	}

	/**
	 * Returns the exchange rate multiplier from the given currency object.
	 *
	 * @param object pre-fetched currency data
	 * @return exchange rate from source to destination currency
	 */
	public Double apply(CurrencyDateObject object) {
		Objects.requireNonNull(object, "currencyDateObject must not be null");

		if (sourceCurrencyEnum.equals(destinationCurrencyEnum))
			return 1.0;

		Double sourceRate = getRateForCurrency(object, sourceCurrencyEnum);
		Double destinationRate = getRateForCurrency(object, destinationCurrencyEnum);

		if (sourceRate != null && destinationRate != null && !Double.isNaN(sourceRate)
				&& !Double.isNaN(destinationRate))
			return destinationRate / sourceRate;

		throw new IllegalArgumentException("CurrencyTransform: missing rates for " + sourceCurrencyEnum.name() + " or "
				+ destinationCurrencyEnum.name() + " in object: " + object);
	}

	/**
	 * Returns the lookup handler used by this transform.
	 *
	 * @return currency lookup handler
	 */
	public CurrencyLookupHandler getCurrencyLookupHandler() {
		return currencyLookupHandler;
	}

	/**
	 * Returns whether this transform retries with older dates.
	 *
	 * @return true if fallback to older dates is enabled
	 */
	public boolean isTryWithOlderDateWhenNoInformationAvailable() {
		return tryWithOlderDateWhenNoInformationAvailable;
	}

	/**
	 * Resolves a rate for one currency from the given object.
	 *
	 * <p>
	 * {@code ZAC} is resolved through {@code ZAR}.
	 * </p>
	 *
	 * @param object   currency data
	 * @param currency currency to resolve
	 * @return currency rate, or null if unavailable
	 */
	private Double getRateForCurrency(CurrencyDateObject object, Currencies currency) {
		String key = currency.equals(Currencies.ZAC) ? Currencies.ZAR.name() : currency.name();
		return object.getRateForCurrency(key);
	}

	/**
	 * Convenience method for one-off currency conversion on a specific date.
	 *
	 * @param sourceCurrency      source currency code, for example {@code "USD"}
	 * @param destinationCurrency destination currency code, for example
	 *                            {@code "EUR"}
	 * @param currencyDate        date for which to look up the exchange rate
	 * @return exchange rate multiplier from source to destination
	 */
	public static double transform(String sourceCurrency, String destinationCurrency, Date currencyDate) {

		Objects.requireNonNull(sourceCurrency, "sourceCurrency must not be null");
		Objects.requireNonNull(destinationCurrency, "destinationCurrency must not be null");
		Objects.requireNonNull(currencyDate, "currencyDate must not be null");

		return new CurrencyTransform(sourceCurrency, destinationCurrency).apply(currencyDate);
	}
}