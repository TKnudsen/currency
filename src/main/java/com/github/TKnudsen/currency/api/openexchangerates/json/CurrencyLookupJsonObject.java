package com.github.TKnudsen.currency.api.openexchangerates.json;

import java.util.LinkedHashSet;
import java.util.Objects;

import org.json.JSONObject;

import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.BooleanParser;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObjects;

public final class CurrencyLookupJsonObject extends JSONObject implements CurrencyDateObject {

	private JSONObject currencySourceObject;

	/**
	 * for serialization issues
	 */
	@SuppressWarnings("unused")
	private CurrencyLookupJsonObject() {
	}

	public CurrencyLookupJsonObject(JSONObject currencySourceObject) {
		this.currencySourceObject = currencySourceObject;
	}

	@Override
	public Double getRateForCurrency(String currency) {
		if (currencySourceObject == null)
			return Double.NaN;

//		if (currency.equals("USD"))
//			return 1.0;

		try {
			if (currencySourceObject.get("rates") == null)
				return null;

			JSONObject rates = currencySourceObject.getJSONObject("rates");

			if (currency.toUpperCase().equals("ZAC"))
				return getRateForCurrency("ZAR") * 100;
			else if (!rates.has(currency)) {
				System.err.println("CurrencyLookupJsonObject: unknown currency: " + currency);
				return null;
			}

			Object value = rates.get(currency);
			if (value instanceof Number)
				return ((Number) value).doubleValue();

			return null;
		} catch (Exception e) {
		}

		return null;
	}

	@Override
	public String toString() {
		if (currencySourceObject == null)
			return "";
		return currencySourceObject.toString();
	}

	@Override
	public String getBaseCurrency() {
		return "USD";
	}

	@Override
	public String getCurrencyDateUTC() {
		return CurrencyDateObjects.getCurrencyDateUTC(this);
	}

	@Override
	public LinkedHashSet<String> currencies() {
		try {
			if (currencySourceObject.get("rates") == null)
				return null;

			JSONObject rates = currencySourceObject.getJSONObject("rates");
			return new LinkedHashSet<>(rates.keySet());
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@Override
	public Long getTimestampUTC() {
		Object object = currencySourceObject.get("timestamp");
		Objects.requireNonNull(object);

		Long timestamp = CurrencyDateObjects.longParser.apply(object);

		return timestamp;
	}

	@Override
	public boolean isError() {
		if (!currencySourceObject.has("error"))
			return false;
		Object object = currencySourceObject.get("error");
		if (object == null)
			return false;
		return (new BooleanParser().apply(object) == true);
	}

	@Override
	public String errorMessage() {
		if (!currencySourceObject.has("message"))
			return "";
		Object object = currencySourceObject.get("message");
		if (object == null)
			return "";
		return String.valueOf(object);
	}
}
