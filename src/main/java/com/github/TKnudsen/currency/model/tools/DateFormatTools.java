package com.github.TKnudsen.currency.model.tools;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import com.github.TKnudsen.timeseries.operations.tools.DateTools;

/**
 * the main motivation for this little helper is that sometimes the
 * SimpleDateFormat class provides parsed/converted dates which are one day too
 * low/high. I'm doing these conversions manually now.
 *
 */
public class DateFormatTools {

	public static final SimpleDateFormat dateFormatMonthly = new SimpleDateFormat("yyyy-MM", Locale.GERMANY);
	public static final SimpleDateFormat dateFormatFileSystem = new SimpleDateFormat("yyyy-MM-dd", Locale.GERMANY);
	private static final SimpleDateFormat dateTimeFormatFileSystem = new SimpleDateFormat("yyyy-MM-dd HH-mm-ss-SSSS",
			Locale.GERMANY);

	/**
	 * formats a date to the predefined GlobalConstantsStocks.dateFormatFileSystem,
	 * which is (YYYY-MM-dd).
	 * 
	 * Crops the within-day information, i.e., never rounds up to the next date even
	 * if it would be closer.
	 * 
	 * @param date
	 * @return
	 */
	public static synchronized Date formatDate(Date date) {
		if (date == null)
			return null;

		String format = pruneDate(date);

//		Date d = DateTools.roundDown(date, TimeQuantization.DAYS);
//		String format = dateFormatFileSystem.format(d);
//		if (format.equals(""))
//			System.err.println("GlobalConstantsStocks.formatDate: got a formatting error.");

		try {
			return dateFormatFileSystem.parse(format);
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (NumberFormatException e) {
			e.printStackTrace();
			return formatDate(date);
		}

		return null;
	}

	/**
	 * converts a given date to the internal String representation of dates using
	 * the German Locate system.
	 * 
	 * @param date
	 * @return
	 */
	public static String pruneDate(String date) {
		try {
			return pruneDate(parse(date));
		} catch (ParseException e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * converts a given date to the internal String representation of dates using
	 * the German Locate system.
	 * 
	 * @param date
	 * @return
	 */
	public static String pruneDate(Date date) {
		if (date == null)
			return null;

		// unfortunately this caused problems some times (unpredictably)
		// return dateFormatFileSystem.format(date);

		// V2: do it yourself
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		// calendar is returning the time zone the Java instance is running in
		int year = cal.get(Calendar.YEAR);
		int month = cal.get(Calendar.MONTH) + 1;
		int day = cal.get(Calendar.DATE);
		return year + "-" + ((String.valueOf(month).length() == 2) ? "" + month : "0" + month) + "-"
				+ ((String.valueOf(day).length() == 2) ? "" + day : "0" + day);
	}

	public static Date parse(String dateString) throws ParseException {
		return dateFormatFileSystem.parse(dateString);
	}

	public static String formatDateAndTime(Date date) {
		return dateTimeFormatFileSystem.format(date);
	}

	public static Date formatDateAndTime(String dateString) {
		try {
			return dateTimeFormatFileSystem.parse(dateString);
		} catch (ParseException e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * returns todays date in the internal String representation of dates using the
	 * German Locate system.
	 * 
	 * @param date
	 * @return
	 */
	public static String today() {
		return pruneDate(new Date());
	}
	
	/**
	 * retrieves the last week day (where the stock market should have had opened).
	 * Formats a date to the predefined GlobalConstantsStocks.dateFormatFileSystem,
	 * which is (YYYY-MM-dd).
	 * 
	 * @param date
	 * @return
	 */
	public static Date lastWeekDayInDateFormat(Date date) {
		Objects.requireNonNull(date);

		Date date2 = new Date(date.getTime());
		while (DateTools.isWeekend(date2))
			date2 = DateTools.addDateOrTime(date2, Calendar.DATE, -1);

		return DateFormatTools.formatDate(date2);
	}
}
