package com.github.TKnudsen.currency.api.openexchangerates;

/**
 * <p>
 * Small string-cleanup helpers for currency-tagged text values (HTML entity
 * artifacts, currency symbols/codes embedded in a raw value string).
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public class CurrencyFormatTools {

	public static String convertEuro(String string) {
		if (string == null)
			return null;

		return string.replace("&euro", "ï¿½");
	}

	public static String remove(String string, String removePattern) {
		if (string == null)
			return null;

		return string.replace(removePattern, "");
	}

	public static String removeCurrency(String string) {
		String ret = new String(string);
		if (string == null)
			return null;

		ret = ret.replace("&euro", "");
		ret = ret.replace("&euro;", "");
		ret = ret.replace("EUR", "");
		ret = ret.replace("ï¿½", "");
		ret = ret.replace("\\$", "");
		ret = ret.replace("&#36;", "");
		ret = ret.replace("\\ï¿½", "");
		ret = ret.replace("ï¿½", "");
		ret = ret.replace("&pound", "");
		ret = ret.replace("&pound;", "");
		ret = ret.replaceAll("CHF", "");

		ret = ret.replaceAll("-", "");
		ret = ret.replaceAll(";", "");

		return ret;
	}

//	/**
//	 * formats a date to the predefined GlobalConstantsStocks.dateFormatFileSystem,
//	 * which is (YYYY-MM-dd).
//	 * 
//	 * Crops the within-day information, i.e., never rounds up to the next date even
//	 * if it would be closer.
//	 * 
//	 * @param date
//	 * @return
//	 */
//	public static Date formatDate(Date date) {
//		if (date == null)
//			return null;
//		
//		String format = pruneDate(date);
//
////		Date d = DateTools.roundDown(date, TimeQuantization.DAYS);
////		String format = dateFormatFileSystem.format(d);
////		if (format.equals(""))
////			System.err.println("GlobalConstantsStocks.formatDate: got a formatting error.");
//
//		try {
//			return dateFormatFileSystem.parse(format);
//		} catch (ParseException e) {
//			e.printStackTrace();
//		} catch (NumberFormatException e) {
//			e.printStackTrace();
//			return formatDate(date);
//		}
//
//		return null;
//	}

//	/**
//	 * converts a given date to the internal String representation of dates using
//	 * the German Locate system.
//	 * 
//	 * @param date
//	 * @return
//	 */
//	public static String pruneDate(Date date) {
//		if (date == null)
//			return null;
//
//		// unfortunately this caused problems some times (unpredictably)
//		// return dateFormatFileSystem.format(date);
//
//		// V2: do it yourself
//		Calendar cal = Calendar.getInstance();
//		cal.setTime(date);
//		// calendar is returning the time zone the Java instance is running in
//		int year = cal.get(Calendar.YEAR);
//		int month = cal.get(Calendar.MONTH) + 1;
//		int day = cal.get(Calendar.DATE);
//		return year + "-" + ((String.valueOf(month).length() == 2) ? "" + month : "0" + month) + "-"
//				+ ((String.valueOf(day).length() == 2) ? "" + day : "0" + day);
//	}

//	/**
//	 * returns todays date in the internal String representation of dates using the
//	 * German Locate system.
//	 * 
//	 * @param date
//	 * @return
//	 */
//	public static String today() {
//		return pruneDate(new Date());
//	}

}
