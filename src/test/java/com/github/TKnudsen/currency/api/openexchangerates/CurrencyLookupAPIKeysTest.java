package com.github.TKnudsen.currency.api.openexchangerates;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

import com.github.TKnudsen.currency.api.openexchangerates.exceptions.CurrencyApiKeyMissingException;

/**
 * <p>
 * Tests for the explicit-injection behavior of {@link CurrencyLookupAPIKeys}:
 * an injected key is returned (trimmed), and a missing or blank key fails fast.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class CurrencyLookupAPIKeysTest {

	@Test
	public void returnsTheInjectedKeyTrimmed() throws CurrencyApiKeyMissingException {
		CurrencyLookupAPIKeys.setApiKey("  my-key  ");
		assertEquals("my-key", CurrencyLookupAPIKeys.requireApiKey());
	}

	@Test
	public void missingKeyFailsFast() {
		CurrencyLookupAPIKeys.setApiKey(null);
		try {
			CurrencyLookupAPIKeys.requireApiKey();
			fail("expected CurrencyApiKeyMissingException when no key is set");
		} catch (CurrencyApiKeyMissingException expected) {
			// expected
		}
	}

	@Test
	public void blankKeyIsTreatedAsUnset() {
		CurrencyLookupAPIKeys.setApiKey("   ");
		try {
			CurrencyLookupAPIKeys.requireApiKey();
			fail("expected CurrencyApiKeyMissingException for a blank key");
		} catch (CurrencyApiKeyMissingException expected) {
			// expected
		}
	}

	@Test
	public void clearingAPreviouslySetKeyFailsFast() {
		CurrencyLookupAPIKeys.setApiKey("something");
		CurrencyLookupAPIKeys.setApiKey(null);
		try {
			CurrencyLookupAPIKeys.requireApiKey();
			fail("expected CurrencyApiKeyMissingException after the key was cleared");
		} catch (CurrencyApiKeyMissingException expected) {
			// expected
		}
	}
}
