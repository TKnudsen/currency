package com.github.TKnudsen.currency.transform;

import java.util.Date;
import java.util.Objects;
import java.util.logging.Logger;

import com.github.TKnudsen.ComplexDataObject.data.complexDataObject.ComplexDataObject;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.ParserTools;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.Parsers;
import com.github.TKnudsen.ComplexDataObject.model.tools.DateFormatTools;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateComplexDataObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObjects;

/**
 * <p>
 * Converts a {@link CurrencyLookupJsonObject} (USD-based, sourced from the
 * OpenExchangeRates API) into a {@link CurrencyDateComplexDataObject}
 * normalized to EUR as the base currency.
 * </p>
 *
 * <p>
 * This is the single authoritative place where the external API representation
 * crosses into the internal domain model. No other class should perform this
 * conversion.
 * </p>
 *
 * <p>
 * This class is not instantiable.
 * </p>
 *
 * @version 1.02 revised in August 2026: dropped the fixed-decimal-place
 *          rounding that quantized small-magnitude currencies (see
 *          {@link #toEurBased}), and the type-based upper-casing heuristic in
 *          {@link #transformCurrencyObject} (now handled unconditionally by
 *          {@link CurrencyDateComplexDataObject#add(String, Object)})
 * @since 2022
 */
public final class CurrencyJsonTransform {

	private static final Logger LOG = Logger.getLogger(CurrencyJsonTransform.class.getName());

	private CurrencyJsonTransform() {
		// utility class - not instantiable
	}

	/**
	 * Converts a USD-based {@link CurrencyLookupJsonObject} into a EUR-normalized
	 * {@link CurrencyDateComplexDataObject}.
	 *
	 * <p>
	 * Each currency rate {@code r_usd} is normalized as:
	 * 
	 * <pre>
	 * r_eur = round(r_usd / eur_usd_rate, 5)
	 * </pre>
	 *
	 * <p>
	 * Currencies whose rate is null or NaN are silently skipped and logged at
	 * WARNING level.
	 *
	 * @param source the raw API response object; must not be null
	 * @return a new EUR-based {@link CurrencyDateComplexDataObject}
	 * @throws IllegalArgumentException if {@code source} represents an API error
	 *                                  response, has a missing or zero EUR rate, or
	 *                                  has a malformed date string
	 */
	public static CurrencyDateComplexDataObject toEurBased(CurrencyLookupJsonObject source) {
		Objects.requireNonNull(source, "source must not be null");

		if (source.isError())
			throw new IllegalArgumentException(
					"CurrencyJsonTransform: cannot convert an error response: " + source.errorMessage());

		Double eurRate = source.getRateForCurrency("EUR");
		if (eurRate == null || eurRate.isNaN() || eurRate == 0.0)
			throw new IllegalArgumentException(
					"CurrencyJsonTransform: EUR rate missing or zero in source - cannot normalise. Date: "
							+ source.getCurrencyDateUTC());

		String dateStr = source.getCurrencyDateUTC();
		CurrencyDateComplexDataObject cdo = new CurrencyDateComplexDataObject(dateStr);

		// Persist the java.sql.Date for the Postgres date column
		try {
			cdo.add(CurrencyDateObjects.DATE_ATTRIBUTE, java.sql.Date.valueOf(dateStr));
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException(
					"CurrencyJsonTransform: malformed date string from API: '" + dateStr + "'", e);
		}

		cdo.add(CurrencyDateObjects.DATE_TIMESTAMP, source.getTimestampUTC());

		for (String currency : source.currencies()) {
			Double rate = source.getRateForCurrency(currency);
			if (rate == null || rate.isNaN()) {
				LOG.warning("CurrencyJsonTransform: skipping currency '" + currency
						+ "' - rate is null or NaN for date " + dateStr);
				continue;
			}
			// No fixed-decimal-place rounding here: a fixed number of decimal PLACES
			// is a fixed ABSOLUTE precision, which is fine for currencies whose rate
			// is of order 1 (e.g. USD ~1.15) but catastrophic for ones of order 1e-5
			// (e.g. BTC) -- 5 decimal places there is only ~1 significant digit,
			// which is what caused the storage layer to quantize BTC/XAU/XAG/XPT/XPD
			// rates into a handful of repeating "bucket" values instead of tracking
			// the real, continuously-varying market rate. The persistence layer
			// already narrows every value to a Java float on insert (see
			// SQLTableInserters.insertRow's useFloatInsteadOfDouble), which provides
			// ~7 significant decimal digits regardless of magnitude -- a RELATIVE
			// precision that is exactly what's appropriate here, so there is nothing
			// left for this step to usefully round away.
			double eurNormalized = rate / eurRate;
			// CurrencyDateComplexDataObject.add() upper-cases currency-code keys
			// automatically now, so the case used here no longer matters.
			cdo.add(currency, eurNormalized);
		}

		cdo.setBaseCurrency("EUR");

		return cdo;
	}

	/**
	 * Transforms raw currency data (e.g. a database row) into the
	 * {@link CurrencyDateComplexDataObject} shape {@code CurrencyLookupHandler}
	 * and {@code CurrencyTransform} require for downstream use.
	 *
	 * <p>
	 * Currency identifiers may arrive in either case (the database may store
	 * them lower-case; the API may deliver them lower-case) -- this no longer
	 * needs to be handled here specifically, since
	 * {@link CurrencyDateComplexDataObject#add(String, Object)} normalizes every
	 * currency-code key to upper-case itself.
	 *
	 * @param raw
	 * @return
	 */
	public static CurrencyDateComplexDataObject transformCurrencyObject(ComplexDataObject raw, String dateAttribute) {
		Date date = (Date) raw.getAttribute(dateAttribute);
		Objects.requireNonNull(date, "date column must not be null for currency object " + raw);

		CurrencyDateComplexDataObject cdo = new CurrencyDateComplexDataObject(DateFormatTools.pruneDate(date));

		for (String attribute : raw.getAttributes())
			cdo.add(attribute, parseAttribute(attribute, raw.getAttribute(attribute)));

		if (Parsers.parseFloat(cdo.getAttribute("EUR")) == 1.0f)
			cdo.setBaseCurrency("EUR");
		else
			throw new IllegalArgumentException(
					"CurrencyJsonTransform: Base currency unclear for currency object " + cdo);

		if (!cdo.containsAttribute(CurrencyDateObjects.DATE_STRING)
				|| cdo.getAttribute(CurrencyDateObjects.DATE_STRING) == null)
			cdo.add(CurrencyDateObjects.DATE_STRING, DateFormatTools.pruneDate(date));

		return cdo;
	}

	// -------------------------------------------------------------------------
	// Attribute parsing
	// -------------------------------------------------------------------------

	/**
	 * Parses a raw attribute value from databases into the appropriate Java type
	 * based on the attribute name.
	 * 
	 * TODO check for the DATE_ATTRIBUTE which is sql.Date
	 *
	 * @param attribute the attribute (column) name
	 * @param value     the raw value returned from the database
	 * @param <T>       the expected return type
	 * @return the parsed value
	 */
	@SuppressWarnings("unchecked")
	public static <T> T parseAttribute(String attribute, Object value) {
		if (attribute.equals(CurrencyDateObjects.DATE_ATTRIBUTE))
			return (T) value;
		if (attribute.equals(CurrencyDateObjects.DATE_STRING))
			return (T) String.valueOf(value);
		if (attribute.equals(CurrencyDateObjects.DATE_TIMESTAMP))
			return (T) ParserTools.parseLong(value);
		if (attribute.equals(CurrencyDateObjects.BASE_CURRENCY))
			return (T) String.valueOf(value);
		if (attribute.equals("Name"))
			return (T) String.valueOf(value);
		if (attribute.equals("Description"))
			return (T) String.valueOf(value);
		if (attribute.equals("ID"))
			return (T) ParserTools.parseLong(value);

		return (T) ParserTools.parseFloat(value);
	}
}