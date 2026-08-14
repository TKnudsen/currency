package com.github.TKnudsen.currency.transform;

import java.util.Objects;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * <p>
 * Converts a currency string (ISO code, display name, or known alias) into a
 * {@link Currencies} enum value.
 * </p>
 *
 * <p>
 * Lookup is attempted in the following order:
 * </p>
 * <ol>
 * <li>Direct match via {@link Currencies#retrieveEnum(String)}</li>
 * <li>Case-insensitive match (upper-cased input)</li>
 * <li>Known display name and alias mappings (e.g. "Euro", "GBp", "MXP")</li>
 * </ol>
 *
 * <p>
 * If {@code returnNullOnFail} is true, unknown currencies return {@code null}
 * instead of throwing. Useful for optional or best-effort lookups.
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public class CurrenciesCurrencyConversionTransform implements Function<String, Currencies> {

	private static final Logger LOG = Logger.getLogger(CurrenciesCurrencyConversionTransform.class.getName());

	private final boolean returnNullOnFail;

	/**
	 * Constructs a transform that throws {@link IllegalArgumentException} for
	 * unrecognized currencies.
	 */
	public CurrenciesCurrencyConversionTransform() {
		this(false);
	}

	/**
	 * Constructs a transform with configurable failure behavior.
	 *
	 * @param returnNullOnFail if true, returns {@code null} for unrecognized
	 *                         currencies instead of throwing
	 */
	public CurrenciesCurrencyConversionTransform(boolean returnNullOnFail) {
		this.returnNullOnFail = returnNullOnFail;
	}

	/**
	 * Converts a currency string to a {@link Currencies} enum value.
	 *
	 * @param currency the currency string to convert; must not be null
	 * @return the matching {@link Currencies} value, or {@code null} if not found
	 *         and {@code returnNullOnFail} is true
	 * @throws IllegalArgumentException if the currency is unrecognized and
	 *                                  {@code returnNullOnFail} is false
	 */
	@Override
	public Currencies apply(String currency) {
		Objects.requireNonNull(currency, "currency must not be null");

		// Direct match
		Currencies result = Currencies.retrieveEnum(currency);
		if (result != null)
			return result;

		// Case-insensitive match
		result = Currencies.retrieveEnum(currency.toUpperCase());
		if (result != null)
			return result;

		// Known display names
		switch (currency) {
		case "Euro":
			return Currencies.EUR;
		case "Dollar":
			return Currencies.USD;
		case "Pound":
			return Currencies.GBP;
		}

		// Known code aliases and sub-unit variants
		switch (currency) {
		case "GBp":
			return Currencies.GBP; // pence - mapped to parent GBP (sub-unit not separately listed)
		case "MXP":
			return Currencies.MXN; // legacy MXP alias for Mexican Peso
		case "ZAc":
			return Currencies.ZAC; // South African cent (distinct from ZAR)
		case "ILA":
			LOG.warning("CurrenciesCurrencyConversionTransform: unrecognized currency: " + currency
					+ ". ILA is not a current ISO currency code but 100 ILA are 1 ILS (Israeli New Shekel). Skip");
			return null;
		}

		if (returnNullOnFail) {
			LOG.warning("CurrenciesCurrencyConversionTransform: unrecognized currency: " + currency);
			return null;
		}

		throw new IllegalArgumentException(
				"CurrenciesCurrencyConversionTransform: unable to convert currency string: " + currency);
	}
}