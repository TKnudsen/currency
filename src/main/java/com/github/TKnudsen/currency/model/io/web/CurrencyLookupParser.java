package com.github.TKnudsen.currency.model.io.web;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Date;
import java.util.logging.Logger;

import org.apache.http.HttpStatus;
import org.json.JSONObject;

import com.github.TKnudsen.ComplexDataObject.model.tools.DateFormatTools;
import com.github.TKnudsen.currency.api.openexchangerates.CurrencyLookupAPIKeys;
import com.github.TKnudsen.currency.api.openexchangerates.exceptions.CurrencyLookupException;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonObject;

/**
 * <p>
 * Fetches one date's currency rates live from OpenExchangeRates'
 * {@code /historical} endpoint. The lowest-level piece of the gathering
 * pipeline -- {@code CurrencyLookupHandler} is what decides when a live
 * fetch is actually needed (cache miss) and calls this class to perform it.
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public class CurrencyLookupParser {

	private static final Logger LOG = Logger.getLogger(CurrencyLookupParser.class.getName());

	public static CurrencyLookupJsonObject retrieveCurrencyLookup(Date date) throws CurrencyLookupException {
		return retrieveCurrencyLookup(DateFormatTools.pruneDate(date));
	}

	public static CurrencyLookupJsonObject retrieveCurrencyLookup(String date) throws CurrencyLookupException {
		// Fail fast and explicitly if no key is configured, instead of sending a
		// request with a literal "app_id=null" and only learning about the real
		// cause several layers later, if at all.
		String apiKey = CurrencyLookupAPIKeys.requireApiKey();

		long l = System.currentTimeMillis();

		String internalDate = DateFormatTools.pruneDate(date);
		String URL = "https://openexchangerates.org/api/historical/" + internalDate + ".json?app_id=" + apiKey;

		LOG.fine("CurrencyLookupParser: requesting currencies for date " + date + " from openexchangerates.org");

		try {
			URL myURL = new URI(URL).toURL();
			HttpURLConnection connection = (HttpURLConnection) myURL.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Accept", "*");
			connection.setDoOutput(false);
			connection.connect();
			int status = connection.getResponseCode();
			InputStream inputStream;
			if (status >= HttpStatus.SC_BAD_REQUEST)
				inputStream = connection.getErrorStream();
			else
				inputStream = connection.getInputStream();

			BufferedReader streamReader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
			StringBuilder responseStrBuilder = new StringBuilder();
			String inputStr;
			while ((inputStr = streamReader.readLine()) != null)
				responseStrBuilder.append(inputStr);

			JSONObject jsonObject = new JSONObject(responseStrBuilder.toString());
			CurrencyLookupJsonObject currencyLookupJsonObject = new CurrencyLookupJsonObject(jsonObject);

			inputStream.close();
			streamReader.close();

			if (currencyLookupJsonObject.isError())
				throw new CurrencyLookupException(currencyLookupJsonObject.errorMessage());

			LOG.fine("CurrencyLookupParser: retrieved currencies for date " + date + " in "
					+ (System.currentTimeMillis() - l) + " ms");
			return currencyLookupJsonObject;
		} catch (URISyntaxException | IOException e) {
			// Previously: e.printStackTrace(); return null; -- the caller then called
			// .toString() on the null result, producing an uninformative
			// NullPointerException with no indication this was a network/IO failure
			// during a currency lookup. Throwing here preserves the real cause.
			throw new CurrencyLookupException("CurrencyLookupParser: network/IO failure while retrieving currency "
					+ "rates for date " + date + " from openexchangerates.org: " + e.getClass().getSimpleName()
					+ (e.getMessage() != null ? (": " + e.getMessage()) : ""), e);
		}
	}
}
