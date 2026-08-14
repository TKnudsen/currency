package com.github.TKnudsen.currency.api.openexchangerates.exceptions;

/**
 * <p>
 * Thrown when an OpenExchangeRates API call is attempted but no API key is
 * configured (the {@code OPENEXCHANGERATES_API_KEY} environment variable is
 * unset or empty).
 * </p>
 *
 * <p>
 * This is a distinct, explicitly named failure so that a missing key is
 * never something a caller has to infer from a generic downstream error --
 * the previous behavior logged the problem once, at class-load time, in
 * {@code CurrencyLookupAPIKeys}, with no way for a caller encountering a
 * failure later to connect it back to that root cause.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class CurrencyApiKeyMissingException extends CurrencyLookupException {

	private static final long serialVersionUID = 1L;

	public CurrencyApiKeyMissingException(String message) {
		super(message);
	}

}
