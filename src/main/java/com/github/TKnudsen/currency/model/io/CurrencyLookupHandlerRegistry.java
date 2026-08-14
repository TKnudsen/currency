package com.github.TKnudsen.currency.model.io;

import java.util.Objects;

/**
 * <p>
 * Static holder for the process-wide default {@link CurrencyLookupHandler},
 * so call sites that don't want to thread a handler instance through their
 * own constructors can reach a shared one.
 * </p>
 *
 * @version 1.0
 */
public final class CurrencyLookupHandlerRegistry {

	private static volatile CurrencyLookupHandler defaultHandler;

	private CurrencyLookupHandlerRegistry() {
	}

	public static void setDefaultHandler(CurrencyLookupHandler handler) {
		defaultHandler = Objects.requireNonNull(handler,
				"defaultHandler must not be null. TODO: setDefaultHandler(CurrencyLookupHandler handler)");
	}

	public static CurrencyLookupHandler getDefaultHandler() {
		CurrencyLookupHandler handler = defaultHandler;
		if (handler == null)
			throw new IllegalStateException(
					"CurrencyLookupHandlerRegistry: no default CurrencyLookupHandler configured");
		return handler;
	}

	public static void clearDefaultHandler() {
		defaultHandler = null;
	}

	public static boolean isDefaultHandlerConfigured() {
		return defaultHandler != null;
	}
}