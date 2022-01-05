package com.github.TKnudsen.currency.api.openexchangerates;

public class CurrencyLookupAPIKeys {
	//2021-07-13 - too many requests
	private static String GRIS = "REDACTED-OPENEXCHANGERATES-KEY";

	// 2021-06-10 - produced hundreds of calls per hour, dead until June 27
	private static String MAX = "REDACTED-OPENEXCHANGERATES-KEY";

	// juni 04: got blocked due to batch process installation fail
	private static String IFI = "REDACTED-OPENEXCHANGERATES-KEY";
	
	public static String CURRENCY_API_KEY = IFI;
}
