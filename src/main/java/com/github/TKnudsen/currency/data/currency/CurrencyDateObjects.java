package com.github.TKnudsen.currency.data.currency;

import java.time.format.DateTimeParseException;
import java.util.Date;

import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.LongParser;
import com.github.TKnudsen.ComplexDataObject.model.tools.DateFormatTools;

/**
 * <p>
 * Shared attribute-key constants and small static helpers used across the
 * {@code CurrencyDateObject} implementations and the transform/lookup
 * classes that build them.
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public class CurrencyDateObjects {

	public static final LongParser longParser = new LongParser();

	public static final String DATE_ATTRIBUTE = "date";
	public static final String DATE_STRING = "DateString";
	public static final String DATE_TIMESTAMP = "Timestamp";
	public static final String BASE_CURRENCY = "BaseCurrency";

	/**
	 * Validates that the given string is a well-formed {@code yyyy-MM-dd} date.
	 *
	 * @param date the date string to validate; must not be null
	 * @throws IllegalArgumentException if the string is null, unparseable, or does
	 *                                  not round-trip cleanly through formatting
	 */
	public static void validateDateFormat(String date) {
		if (date == null)
			throw new IllegalArgumentException("CurrencyDateObjects.validateDateFormat: date must not be null");

		try {
			// Parse then reformat - if the output differs, the input was not canonical
			// (e.g. "2026-2-3" parses but does not round-trip to "2026-02-03")
			String roundTripped = DateFormatTools.pruneDate(date);
			if (!roundTripped.equals(date))
				throw new IllegalArgumentException("CurrencyDateObjects.validateDateFormat: date string '" + date
						+ "' is not in canonical yyyy-MM-dd format (round-tripped to '" + roundTripped + "')");
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException(
					"CurrencyDateObjects.validateDateFormat: unparseable date string: '" + date + "'", e);
		}
	}

	/**
	 * Returns the {@code yyyy-MM-dd} date string for the given currency object,
	 * derived from its UTC timestamp.
	 *
	 * <p>
	 * Two hours are subtracted from the timestamp before formatting. The
	 * OpenExchangeRates API returns timestamps at or near midnight UTC, and
	 * timezone offsets (e.g. CET = UTC+1, CEST = UTC+2) can shift the interpreted
	 * date forward by one day. Subtracting two hours keeps the result in the
	 * correct calendar day under CET and CEST without requiring an explicit UTC
	 * conversion.
	 *
	 * <p>
	 * Note: this is a pragmatic workaround tied to European machine timezones. If
	 * the machine timezone is ever set to UTC+3 or beyond, the two-hour buffer may
	 * be insufficient.
	 *
	 * @param currencyObject the currency object whose timestamp is used; must not
	 *                       be null
	 * @return the formatted date string, e.g. {@code "2026-02-23"}
	 */
	public static String getCurrencyDateUTC(CurrencyDateObject currencyObject) {
		long timestamp = currencyObject.getTimestampUTC() * 1000L;

		// Subtract two hours to guard against timezone-induced date roll-over.
		// See method Javadoc for rationale.
		timestamp -= 7_200_000L;

		return DateFormatTools.pruneDate(new Date(timestamp));
	}
}