package com.github.TKnudsen.currency.api.openexchangerates.json;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.json.JSONObject;

import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.BooleanParser;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObjects;

/**
 * <p>
 * {@link CurrencyDateObject} view over a raw OpenExchangeRates JSON response
 * (USD-based). This is the shape data has immediately after being fetched,
 * before {@code CurrencyJsonTransform} normalizes it to the EUR-based
 * internal domain object.
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public final class CurrencyLookupJsonObject extends JSONObject implements CurrencyDateObject {

	private static final Logger LOG = Logger.getLogger(CurrencyLookupJsonObject.class.getName());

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

		try {
			if (currencySourceObject.get("rates") == null)
				return null;

			JSONObject rates = currencySourceObject.getJSONObject("rates");

			if (currency.toUpperCase().equals("ZAC"))
				return getRateForCurrency("ZAR") * 100;
			else if (!rates.has(currency)) {
				LOG.warning("CurrencyLookupJsonObject: unknown currency: " + currency);
				return null;
			}

			Object value = rates.get(currency);
			if (value instanceof Number)
				return ((Number) value).doubleValue();

			return null;
		} catch (Exception e) {
			LOG.log(Level.WARNING, "CurrencyLookupJsonObject: failed to read rate for currency " + currency, e);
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
			LOG.log(Level.WARNING, "CurrencyLookupJsonObject: failed to read currency list", e);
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
		// OpenExchangeRates' "message" field is a terse error code (e.g.
		// "invalid_app_id"); "description" carries the human-readable detail. Both
		// are included so a caller several layers downstream (e.g.
		// CurrencyDateNotAvailableException's message) doesn't need to already know
		// the API's error-code vocabulary to understand what went wrong.
		String message = stringField("message");
		String description = stringField("description");

		if (message.isEmpty())
			return description;
		if (description.isEmpty())
			return message;
		return message + " - " + description;
	}

	private String stringField(String field) {
		if (currencySourceObject == null || !currencySourceObject.has(field))
			return "";
		Object object = currencySourceObject.get(field);
		if (object == null)
			return "";
		return String.valueOf(object);
	}
}
