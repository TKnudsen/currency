package com.github.TKnudsen.currency.api.openexchangerates;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.github.TKnudsen.currency.api.openexchangerates.exceptions.CurrencyApiKeyMissingException;

/**
 * <p>
 * Holds the OpenExchangeRates API key for the current process.
 * </p>
 *
 * <p>
 * Deliberately <em>not</em> self-loading (no environment variable, no file
 * access of its own) -- this module must not depend on any particular
 * application's credentials-file location or format. The key must be pushed
 * in explicitly via {@link #setApiKey(String)} during application startup,
 * before any currency lookup is attempted. In the stocksapi ecosystem this
 * happens automatically as part of {@code DBCredentialsLoader#load()}, which
 * reads it from {@code credentials.properties} (property key {@code
 * openexchangerates.api_key}) alongside the database credentials -- so any
 * caller that already does the usual {@code DBCredentialsLoader.load();}
 * startup call gets this for free, with no per-batch-job change needed.
 * </p>
 *
 * <p>
 * Previously loaded from the {@code OPENEXCHANGERATES_API_KEY} environment
 * variable via {@code setx}. That was fragile in a way that cost real
 * debugging time: {@code setx} only updates the registry, not any
 * already-running process's environment, and a scheduled task or service
 * running under a different account never sees a user-scoped {@code setx}
 * value at all -- the key can be completely valid and the failure still looks
 * identical to a broken key. A file read fresh on every run (matching how the
 * Python collectors already load their own OpenExchangeRates key from {@code
 * scripts/config/openex_config.json}) doesn't have that failure mode.
 * </p>
 *
 * @version 2.0 revised in August 2026: replaced environment-variable loading
 *          with explicit injection via {@link #setApiKey(String)}
 * @since 2022
 */
public class CurrencyLookupAPIKeys {

	private static final Logger LOG = Logger.getLogger(CurrencyLookupAPIKeys.class.getName());

	private static volatile String apiKey;

	private CurrencyLookupAPIKeys() {
		// utility class - not instantiable
	}

	/**
	 * Sets the API key for the current process. Called once during application
	 * startup (see class Javadoc) -- not meant to be called per-request.
	 *
	 * @param key the API key; {@code null} or blank clears it (treated the same
	 *            as never having been set)
	 */
	public static void setApiKey(String key) {
		String trimmed = key == null ? null : key.trim();
		apiKey = (trimmed == null || trimmed.isEmpty()) ? null : trimmed;

		if (apiKey == null)
			LOG.log(Level.FINE, "CurrencyLookupAPIKeys: setApiKey called with a null/blank key -- cleared.");
	}

	/**
	 * Returns the configured API key, failing fast and explicitly if none is
	 * set, instead of letting callers fail later with a generic, harder-to-trace
	 * error.
	 *
	 * @return the non-null, non-empty API key
	 * @throws CurrencyApiKeyMissingException if {@link #setApiKey(String)} was
	 *                                         never called (or was called with
	 *                                         null/blank) for this process
	 */
	public static String requireApiKey() throws CurrencyApiKeyMissingException {
		if (apiKey == null)
			throw new CurrencyApiKeyMissingException(
					"CurrencyLookupAPIKeys: no OpenExchangeRates API key configured for this process. "
							+ "Add 'openexchangerates.api_key = <key>' to credentials.properties and make sure "
							+ "DBCredentialsLoader.load() runs before any currency lookup -- or call "
							+ "CurrencyLookupAPIKeys.setApiKey(...) directly if this process doesn't use "
							+ "DBCredentialsLoader.");

		return apiKey;
	}
}
