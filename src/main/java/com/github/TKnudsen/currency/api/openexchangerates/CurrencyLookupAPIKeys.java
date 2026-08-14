package com.github.TKnudsen.currency.api.openexchangerates;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.github.TKnudsen.currency.api.openexchangerates.exceptions.CurrencyApiKeyMissingException;

/**
 * <p>
 * Provides the OpenExchangeRates API key.
 * </p>
 *
 * <p>
 * The key is loaded from the {@code OPENEXCHANGERATES_API_KEY} environment
 * variable. It must never be hard coded in source (this class previously
 * shipped three plaintext keys directly in the file).
 * </p>
 *
 * <p>
 * To set it permanently on Windows, run in PowerShell:
 *
 * <pre>
 * setx OPENEXCHANGERATES_API_KEY "your-key-here"
 * </pre>
 * </p>
 *
 * @version 1.1 revised in August 2026 to fail fast via {@link #requireApiKey()}
 *          instead of only logging a missing key once at class-load time
 * @since 2022
 */
public class CurrencyLookupAPIKeys {

	private static final Logger LOG = Logger.getLogger(CurrencyLookupAPIKeys.class.getName());

	public static final String CURRENCY_API_KEY = loadApiKey();

	private CurrencyLookupAPIKeys() {
		// utility class - not instantiable
	}

	/**
	 * Returns the configured API key, failing fast and explicitly if none is
	 * set, instead of letting callers fail later with a generic, harder-to-trace
	 * error.
	 *
	 * @return the non-null, non-empty API key
	 * @throws CurrencyApiKeyMissingException if OPENEXCHANGERATES_API_KEY is not
	 *                                         set or empty
	 */
	public static String requireApiKey() throws CurrencyApiKeyMissingException {
		if (CURRENCY_API_KEY == null)
			throw new CurrencyApiKeyMissingException(
					"CurrencyLookupAPIKeys: no OpenExchangeRates API key configured. Set the "
							+ "OPENEXCHANGERATES_API_KEY environment variable, e.g. in Windows PowerShell: "
							+ "setx OPENEXCHANGERATES_API_KEY \"your-key-here\" -- then restart the terminal/JVM so "
							+ "it picks up the new environment variable.");

		return CURRENCY_API_KEY;
	}

	private static String loadApiKey() {
		String key = System.getenv("OPENEXCHANGERATES_API_KEY");

		if (key == null || key.trim().isEmpty()) {
			LOG.log(Level.SEVERE,
					"CurrencyLookupAPIKeys: no OpenExchangeRates API key found. Set the OPENEXCHANGERATES_API_KEY "
							+ "environment variable, e.g. in Windows PowerShell: setx OPENEXCHANGERATES_API_KEY \"your-key-here\"");
			return null;
		}

		return key.trim();
	}
}
