package com.github.TKnudsen.currency.api.openexchangerates;

/**
 * <p>
 * Thrown when no currency rate data can be obtained for a requested date,
 * neither from the configured {@code ICurrencySource} nor from a live
 * OpenExchangeRates lookup.
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public class CurrencyDateNotAvailableException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public CurrencyDateNotAvailableException() {
		super();
	}

	public CurrencyDateNotAvailableException(String message) {
		super(message);
	}

	public CurrencyDateNotAvailableException(String message, Throwable cause) {
		super(message, cause);
	}

}
