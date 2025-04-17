package com.github.TKnudsen.currency.model.io;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import javax.swing.JOptionPane;

import com.github.TKnudsen.ComplexDataObject.model.tools.Threads;
import com.github.TKnudsen.currency.api.openexchangerates.CurrencyDateNotAvailableException;
import com.github.TKnudsen.currency.api.openexchangerates.CurrencyLookupAPIKeys;
import com.github.TKnudsen.currency.api.openexchangerates.exceptions.CurrencyLookupException;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonIO;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;
import com.github.TKnudsen.currency.model.io.sql.ICurrencySource;
import com.github.TKnudsen.currency.model.io.sql.StratoCurrencySQL;
import com.github.TKnudsen.currency.model.io.web.CurrencyLookupParser;
import com.github.TKnudsen.currency.model.tools.DateFormatTools;
import com.github.TKnudsen.timeseries.operations.tools.DateTools;

public class CurrencyLookupHandler {

	/**
	 * this folder is not part of the global unification of file IO locations.
	 * Reason: it lives isolated, in the currency library
	 */
	private static final String folder = "./data/currency/lookup/";

	private static ICurrencySource currencySource;

	/**
	 * was private, but now it is possible to set if even from an inheriting
	 * library. Necessary since Strato is not the only currency lookup any more.
	 */
	private static SortedMap<String, CurrencyDateObject> currencyLazyLookup;
	private static boolean currencyLazyLookupProcessRunning = false;
	private static Set<String> apiAccess = new HashSet<>();

	public static CurrencyDateObject getCurrencyLookup(Date date) throws CurrencyDateNotAvailableException {

		// problem with future dates which would be stored as of today
		if (date.getTime() > new Date().getTime()) {
			System.err.println("ERROR: CurrencyLookupHandler.getCurrencyLookup for given date " + date
					+ " failed, was greater than todays date " + DateFormatTools.today());
			for (StackTraceElement ste : Thread.currentThread().getStackTrace())
				System.err.println(ste);

			JOptionPane.showMessageDialog(null, null, "CurrencyLookupHandler: cannot retrieve currency of the future",
					JOptionPane.ERROR_MESSAGE);
			throw new IllegalArgumentException("CurrencyLookupHandler: cannot retrieve currency of the future");
		}

		String internalDate = DateFormatTools.pruneDate(date);
		String todayInternalDate = DateFormatTools.today();

		// problem with retrieval of new dates during the night
		// (clock change to UK time, etc.)
		if (internalDate.equals(todayInternalDate)) {
			Date dateInternal = date;

//			System.out.print("CurrencyLookupHandler.getCurrencyLookup: special treatment of today's date " + date
//					+ ", hour of day: " + dateInternal.getHours());

			// between 10pm and midnight problems occurred for Sunday night.
			// Use earlier hour instead.
			dateInternal = (dateInternal.getHours() > 21) ? DateTools.addDateOrTime(dateInternal, Calendar.HOUR, -2)
					: dateInternal;

			// until 9am no data is available is suppose.
			// Use yesterday's date instead.
			dateInternal = (dateInternal.getHours() < 8)
					? DateTools.addDateOrTime(dateInternal, Calendar.HOUR, -(dateInternal.getHours() + 2))
					: dateInternal;
			internalDate = DateFormatTools.pruneDate(dateInternal);

//			System.out.println("... to internal date " + internalDate);
		}

//		// decrease date until no weekend time is on any more
//		//no need. openexchangerates can do weekend lookups
//		try {
//			while (DateTools.isWeekend(DateFormatTools.parse(internalDate))) {
//				try {
//					internalDate = DateFormatTools
//							.pruneDate(DateTools.addDateOrTime(DateFormatTools.parse(internalDate), Calendar.DATE, -1));
//				} catch (ParseException e) {
//					e.printStackTrace();
//				}
//			}
//		} catch (ParseException e1) {
//			e1.printStackTrace();
//		}

		// problem with future dates which would be stored as of today
		if (internalDate.compareTo(DateFormatTools.today()) > 0) {
			System.err.println("ERROR: CurrencyLookupHandler.getCurrencyLookup for internal date " + internalDate
					+ "(given date: " + date + ")" + " failed, was greater than todays date " + new Date()
					+ ", pruned to +" + DateFormatTools.today());
			for (StackTraceElement ste : Thread.currentThread().getStackTrace())
				System.err.println(ste);

			JOptionPane.showMessageDialog(null, null, "CurrencyLookupHandler: cannot retrieve currency of the future",
					JOptionPane.ERROR_MESSAGE);
			throw new IllegalArgumentException("CurrencyLookupHandler: cannot retrieve currency of the future");
		}

		// note that weekend is not an issue for currency transform in general

		// remaining problem: null may mean that a) not queried earlier or b) queried
		// without useful result. This is why API access is now also tracked with the
		// apiAccess
		CurrencyDateObject lookup = getcurrencyLazyLookup().get(internalDate);
		if (lookup != null)
			return lookup;
		// end of internal date lookup.
		// From here the API is called, always using the given date

		// make attempt with API to get new data:

		if (!apiAccess.contains(internalDate)) {
			apiAccess.add(internalDate);
			CurrencyLookupJsonObject dailyCurrencyLookup = null;
			try {
				dailyCurrencyLookup = CurrencyLookupParser.retrieveCurrencyLookup(internalDate);
			} catch (CurrencyLookupException e) {
				e.printStackTrace();
				System.out.println("API Key used was: " + CurrencyLookupAPIKeys.CURRENCY_API_KEY);
				System.exit(-1);
			}

			if (dailyCurrencyLookup.toString().contains("Historical rates for the requested date are not available"))
				throw new CurrencyDateNotAvailableException();

			if (currencySource == null) {
				System.err.println(
						"CurrencyLookupHandler: unable to store daily currency data in database. use the setCurrencySource function to add a data source upfront.");
			} else {
				currencySource.uploadCurrenciesForDate(dailyCurrencyLookup);
			}
			if (!(currencySource instanceof StratoCurrencySQL)) {
				// write to database, create table first
				if (!StratoCurrencySQL.tableExists())
					try {
						StratoCurrencySQL.createTable(dailyCurrencyLookup);
					} catch (SQLException e) {
						e.printStackTrace();
					}
				StratoCurrencySQL.addMissingColumns(dailyCurrencyLookup);
				StratoCurrencySQL.insertCurrency(dailyCurrencyLookup);
			}

			getcurrencyLazyLookup().put(internalDate, dailyCurrencyLookup);

			// save JSON, not necessary any more but for file-based data set purposes
			if (!dailyCurrencyLookup.toString().contains("Access restricted until"))
				CurrencyLookupJsonIO.writeFile(folder + internalDate + ".json", dailyCurrencyLookup);
			else {
				System.err.println(
						"CurrencyLookupHandler.getCurrencyLookup: returned data with restricted access exception");
				System.err.println("Exiting now. change API key!");
				System.exit(-1);
			}

			return dailyCurrencyLookup;
		} else {
			System.err.println(
					"CurrencyLookupHandler.getCurrencyLookup: multiple trials to access currency API. Solution: wait a bit and hope that earlier requests will be handled successfully.");

			Threads.sleep(100);

			return getCurrencyLookup(date);
		}
	}

	private static Map<String, CurrencyDateObject> getcurrencyLazyLookup() {
		if (currencyLazyLookupProcessRunning)
			while (currencyLazyLookupProcessRunning)
				Threads.sleep(25);

		if (currencyLazyLookup == null) {
			if (currencySource == null) {
				System.err.println(
						"CurrencyLookupHandler: unable to retrieve data from database use the static setCurrencySource function to add a data source upfront.");
				return null;
			}
			currencyLazyLookupProcessRunning = true;
			try {
				currencyLazyLookup = new TreeMap<String, CurrencyDateObject>();

//				List<CurrencyDateObject> currencies = StratoCurrencySQL.selectCurrencies();
				List<CurrencyDateObject> currencies = currencySource.selectDailyCurrencies();
				if (currencies != null && !currencies.isEmpty())
					for (CurrencyDateObject cdo : currencies)
						currencyLazyLookup.put(cdo.getCurrencyDateUTC(), cdo);

			} catch (SQLException e) {
				e.printStackTrace();

				currencyLazyLookup = new TreeMap<String, CurrencyDateObject>();
			}
			currencyLazyLookupProcessRunning = false;

			Objects.requireNonNull(currencyLazyLookup);
			if (currencyLazyLookup.isEmpty()) {
				System.err
						.println("CurrencyLookupHandler.getcurrencyLazyLookup: unable to access currency SQL database");
				System.exit(-1);
			}
		}

		return currencyLazyLookup;
	}

	public static void setCurrencyLookup(Collection<CurrencyDateObject> currencies) {
		if (currencies != null && !currencies.isEmpty()) {
			currencyLazyLookup = new TreeMap<String, CurrencyDateObject>();

			for (CurrencyDateObject cdo : currencies)
				currencyLazyLookup.put(cdo.getCurrencyDateUTC(), cdo);
		}
	}

	/**
	 * evil, I know...
	 * 
	 * @param currencySource
	 * @throws SQLException
	 */
	public static void setCurrencySource(ICurrencySource currencySource) throws SQLException {
		CurrencyLookupHandler.currencySource = currencySource;
	}

// /**
// * List of currencies supported by the API
// * https://openexchangerates.org/api/historical
// *
// * @return
// * @deprecated use Currency enum
// */
// public static List<String> getSupportedCurrencies() {
// List<String> supported = new ArrayList<>();
// supported.add("AED");
// supported.add("AFN");
// supported.add("ALL");
// supported.add("AMD");
// supported.add("ANG");
// supported.add("AOA");
// supported.add("ARS");
// supported.add("AUD");
// supported.add("AWG");
// supported.add("AZN");
// supported.add("BAM");
// supported.add("BBD");
// supported.add("BDT");
// supported.add("BGN");
// supported.add("BHD");
// supported.add("BIF");
// supported.add("BMD");
// supported.add("BND");
// supported.add("BOB");
// supported.add("BRL");
// supported.add("BSD");
// supported.add("BTC");
// supported.add("BTN");
// supported.add("BWP");
// supported.add("BYR");
// supported.add("BZD");
// supported.add("CAD");
// supported.add("CDF");
// supported.add("CHF");
// supported.add("CLF");
// supported.add("CLP");
// supported.add("CNY");
// supported.add("COP");
// supported.add("CRC");
// supported.add("CUP");
// supported.add("CVE");
// supported.add("CZK");
// supported.add("DJF");
// supported.add("DKK");
// supported.add("DOP");
// supported.add("DZD");
// supported.add("EEK");
// supported.add("EGP");
// supported.add("ERN");
// supported.add("ETB");
// supported.add("EUR");
// supported.add("FJD");
// supported.add("FKP");
// supported.add("GBP");
// supported.add("GEL");
// supported.add("GHS");
// supported.add("GIP");
// supported.add("GMD");
// supported.add("GNF");
// supported.add("GTQ");
// supported.add("GYD");
// supported.add("HKD");
// supported.add("HNL");
// supported.add("HRK");
// supported.add("HTG");
// supported.add("HUF");
// supported.add("IDR");
// supported.add("ILS");
// supported.add("INR");
// supported.add("IQD");
// supported.add("IRR");
// supported.add("ISK");
// supported.add("JEP");
// supported.add("JMD");
// supported.add("JOD");
// supported.add("JPY");
// supported.add("KES");
// supported.add("KGS");
// supported.add("KHR");
// supported.add("KMF");
// supported.add("KPW");
// supported.add("KRW");
// supported.add("KWD");
// supported.add("KYD");
// supported.add("KZT");
// supported.add("LAK");
// supported.add("LBP");
// supported.add("LKR");
// supported.add("LRD");
// supported.add("LSL");
// supported.add("LTL");
// supported.add("LVL");
// supported.add("LYD");
// supported.add("MAD");
// supported.add("MDL");
// supported.add("MGA");
// supported.add("MKD");
// supported.add("MMK");
// supported.add("MNT");
// supported.add("MOP");
// supported.add("MRO");
// supported.add("MTL");
// supported.add("MUR");
// supported.add("MVR");
// supported.add("MWK");
// supported.add("MXN");
// supported.add("MYR");
// supported.add("MZN");
// supported.add("NAD");
// supported.add("NGN");
// supported.add("NIO");
// supported.add("NOK");
// supported.add("NPR");
// supported.add("NZD");
// supported.add("OMR");
// supported.add("PAB");
// supported.add("PEN");
// supported.add("PGK");
// supported.add("PHP");
// supported.add("PKR");
// supported.add("PLN");
// supported.add("PYG");
// supported.add("QAR");
// supported.add("RON");
// supported.add("RSD");
// supported.add("RUB");
// supported.add("RWF");
// supported.add("SAR");
// supported.add("SBD");
// supported.add("SCR");
// supported.add("SDG");
// supported.add("SEK");
// supported.add("SGD");
// supported.add("SHP");
// supported.add("SLL");
// supported.add("SOS");
// supported.add("SRD");
// supported.add("STD");
// supported.add("SVC");
// supported.add("SYP");
// supported.add("SZL");
// supported.add("THB");
// supported.add("TJS");
// supported.add("TMT");
// supported.add("TND");
// supported.add("TOP");
// supported.add("TRY");
// supported.add("TTD");
// supported.add("TWD");
// supported.add("TZS");
// supported.add("UAH");
// supported.add("UGX");
// supported.add("USD");
// supported.add("UYU");
// supported.add("UZS");
// supported.add("VEF");
// supported.add("VND");
// supported.add("VUV");
// supported.add("WST");
// supported.add("XAF");
// supported.add("XAG");
// supported.add("XAU");
// supported.add("XCD");
// supported.add("XDR");
// supported.add("XOF");
// supported.add("XPF");
// supported.add("YER");
// supported.add("ZAR");
// supported.add("ZMK");
// supported.add("ZMW");
// supported.add("ZWL");
//
// return supported;
// }
}
