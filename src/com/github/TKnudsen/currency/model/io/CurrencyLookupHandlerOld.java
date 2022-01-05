package com.github.TKnudsen.currency.model.io;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.github.TKnudsen.ComplexDataObject.model.tools.ReflectionTools;
import com.github.TKnudsen.currency.api.openexchangerates.CurrencyDateNotAvailableException;
import com.github.TKnudsen.currency.api.openexchangerates.CurrencyLookupAPIKeys;
import com.github.TKnudsen.currency.api.openexchangerates.exceptions.CurrencyLookupException;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonIO;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonObject;
import com.github.TKnudsen.currency.model.io.web.CurrencyLookupParser;
import com.github.TKnudsen.currency.model.tools.DateFormatTools;
import com.github.TKnudsen.timeseries.operations.tools.DateTools;

/**
 * @deprecated replaced by a SQL-based variant.
 * @author jubernar
 *
 */
public class CurrencyLookupHandlerOld {

//	private static final String currencyLookupStorageFolder = "F:/data/currency/";
//	private static final String currencyLookupStorageFolder = ".\\data\\currency\\lookup\\";

	private static Map<String, CurrencyLookupJsonObject> currencyLookup = new HashMap<>();
	private static Set<String> apiAccess = new HashSet<>();

	public static CurrencyLookupJsonObject getCurrencyLookup(Date date) throws CurrencyDateNotAvailableException {

		// problem with future dates which would be stored as of today
		if (date.getTime() > new Date().getTime())
			throw new IllegalArgumentException("CurrencyLookupJsonObject: cannot retrieve currency of the future");

		String internalDate = DateFormatTools.pruneDate(date);
		String todayInternalDate = DateFormatTools.pruneDate(new Date());

		// problem with retrieval of new data just after midnight
		if (internalDate.equals(todayInternalDate)) {
			// between 0am and 1am no data is available. use yesterday's date instead.
			Date dateInternal = (new Date().getHours() < 2) ? DateTools.addDateOrTime(date, Calendar.DATE, -1) : date;
			internalDate = DateFormatTools.pruneDate(dateInternal);
		}

		// problem with future dates which would be stored as of today
		if (internalDate.compareTo(DateFormatTools.pruneDate(new Date())) > 0)
			throw new IllegalArgumentException("CurrencyLookupJsonObject: cannot retrieve currency of the future");

		// note that weekend is not an issue for currency transform in general

		// remaining problem: null may mean that a) not queried earlier or b) queried
		// without useful result. This is why API access is now also tracked with the
		// apiAccess
		CurrencyLookupJsonObject dailyCurrencyLookup = currencyLookup.get(internalDate);

		// V1 with an absolute path
		// String fileName = currencyLookupStorageFolder + internalDate + ".json";
		// V2 with a relative path within the currency lib (a bit tricky)
		// but for batch processes the data is first gathered locally (relative)
		String dataLocation = null;
		try {
			dataLocation = ReflectionTools.classLocation(CurrencyLookupHandlerOld.class);
//			dataLocation = dataLocation.substring(0, dataLocation.indexOf("currency/") + 8);
			dataLocation = dataLocation.substring(0, dataLocation.indexOf("/target"));
			dataLocation += "/data/currency/lookup/" + internalDate + ".json";
		} catch (Exception e) {
		}
		if (dataLocation == null)
			try {
				File file = new File("./data/currency/lookup/" + internalDate + ".json");
				if (file.exists())
					dataLocation = file.getAbsolutePath();
			} catch (Exception e) {
			}
//		if (dataLocation == null)
//			throw new CurrencyDateNotAvailableException(
//					"CurrencyLookupHandler unable to localize folder for currency lookup");
		String fileName = dataLocation;

		if (dailyCurrencyLookup == null && fileName != null)
			dailyCurrencyLookup = CurrencyLookupJsonIO.loadFile(fileName);
		else
			fileName = "./data/currency/lookup/" + internalDate + ".json";

		if (dailyCurrencyLookup == null && !apiAccess.contains(internalDate)) {
			apiAccess.add(internalDate);
			try {
				dailyCurrencyLookup = CurrencyLookupParser.retrieveCurrencyLookup(date);
			} catch (CurrencyLookupException e) {
				e.printStackTrace();
				System.out.println("API Key is: " + CurrencyLookupAPIKeys.CURRENCY_API_KEY);
				System.exit(-1);
			}

			if (dailyCurrencyLookup.toString().contains("Historical rates for the requested date are not available"))
				throw new CurrencyDateNotAvailableException();

			// save JSON
			if (dailyCurrencyLookup != null && !dailyCurrencyLookup.toString().contains("Access restricted until"))
				CurrencyLookupJsonIO.writeFile(fileName, dailyCurrencyLookup);
			else {
				System.err.println(
						"CurrencyLookupHandler.getCurrencyLookup: returned data with restricted access exception");
				System.err.println("Exiting now. change API key!");
				System.exit(-1);
			}
		}

		if (dailyCurrencyLookup != null)
			currencyLookup.put(internalDate, dailyCurrencyLookup);

		return dailyCurrencyLookup;
	}

//	public static String pruneDate(Date date) {
//		if (date == null)
//			return null;
//
//		return CurrencyFormatTools.dateFormatFileSystem.format(date);
//	}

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
