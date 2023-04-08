package com.github.TKnudsen.currency.data.currency;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.LongParser;

public class CurrencyDateObjects {

	public static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	public static final LongParser longParser = new LongParser();

	public static final String DATE_ATTRIBUTE = "Date";
	public static final String DATE_STRING = "DateString";
	public static final String DATE_TIMESTAMP = "Timestamp";
	public static final String BASE_CURRENCY = "BaseCurrency";

	public static void validateDateFormat(String date) {
		Date dateValidation;
		try {
			dateValidation = dateFormat.parse(date);

			if (dateValidation == null)
				throw new IllegalArgumentException();

			String output = dateFormat.format(dateValidation);
			if (!output.equals(date))
				throw new IllegalArgumentException();

		} catch (ParseException e) {
			e.printStackTrace();
			throw new IllegalArgumentException();
		}

//		System.out.println("Date Validation: input: " + date + ", parsed: " + dateValidation);

		return;
	}

	public static String getCurrencyDateUTC(CurrencyDateObject currencyObject) {
		Long timestamp = currencyObject.getTimestampUTC() * 1000L;

		// subtract two hours to be on the safe side: too often time offset to UTC has
		// swapped the date to the next day
		timestamp -= 7200000L;

		return dateFormat.format(new Date(timestamp));
	}

}
