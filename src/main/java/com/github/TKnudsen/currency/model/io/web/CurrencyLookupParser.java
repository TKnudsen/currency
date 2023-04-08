package com.github.TKnudsen.currency.model.io.web;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Date;

import org.apache.http.HttpStatus;
import org.json.JSONObject;

import com.github.TKnudsen.currency.api.openexchangerates.CurrencyLookupAPIKeys;
import com.github.TKnudsen.currency.api.openexchangerates.exceptions.CurrencyLookupException;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonObject;
import com.github.TKnudsen.currency.model.tools.DateFormatTools;

public class CurrencyLookupParser {

	private static String fileName = "CurrencyLookupParserLog.txt";

	public static CurrencyLookupJsonObject retrieveCurrencyLookup(Date date) throws CurrencyLookupException {
		return retrieveCurrencyLookup(DateFormatTools.pruneDate(date));
	}

	public static CurrencyLookupJsonObject retrieveCurrencyLookup(String date) throws CurrencyLookupException {
		System.out.print("CurrencyLookupParser.retrieveCurrencyLookup: retrieving currencies for date: " + date
				+ " from openexchangerates.org...");
		long l = System.currentTimeMillis();

		String internalDate = DateFormatTools.pruneDate(date);
		String URL = "https://openexchangerates.org/api/historical/" + internalDate + ".json?app_id="
				+ CurrencyLookupAPIKeys.CURRENCY_API_KEY;

		printRequest(date);

		try {
			URL myURL = new URL(URL);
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

			System.out.println("done in " + (System.currentTimeMillis() - l) + " ms");
			return currencyLookupJsonObject;
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

	private static void printRequest(String date) {

		StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
		StackTraceElement element = stackTrace[stackTrace.length - 1];

		String line = DateFormatTools.pruneDate(new Date()) + "\t" + date + "\t" + element.getFileName();

		Writer output;

		try {
			output = new BufferedWriter(new FileWriter(fileName, true));
			output.append(line);
			output.append("\n");
			output.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
