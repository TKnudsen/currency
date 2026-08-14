package com.github.TKnudsen.currency.api.openexchangerates.exceptions;

/**
 * <p>
 * General-purpose failure for an OpenExchangeRates API lookup -- an error
 * response from the API, or a network/IO failure while retrieving one. See
 * {@link CurrencyApiKeyMissingException} for the more specific missing-key
 * case.
 * </p>
 *
 * @version 1.1 revised in August 2026, added the (message, cause) constructor
 *          so a wrapped network/IO failure keeps its original cause
 * @since 2022
 */
public class CurrencyLookupException extends Exception {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public CurrencyLookupException(String message) {
		super(message);
	}

	public CurrencyLookupException(String message, Throwable cause) {
		super(message, cause);
	}

}
