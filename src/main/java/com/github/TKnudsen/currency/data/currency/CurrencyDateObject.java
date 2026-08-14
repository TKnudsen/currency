package com.github.TKnudsen.currency.data.currency;

import java.util.LinkedHashSet;

/**
 * <p>
 * A single date's currency exchange rates, in some base currency (see
 * {@link #getBaseCurrency()}). Implemented by {@link CurrencyDateComplexDataObject}
 * (the EUR-based internal domain object) and
 * {@code CurrencyLookupJsonObject} (the raw, USD-based OpenExchangeRates API
 * response).
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public interface CurrencyDateObject {

	public Double getRateForCurrency(String currency);

	/**
	 * date of currency, in the format yyyy-MM-dd
	 * 
	 * @return
	 */
	public String getCurrencyDateUTC();

	public Long getTimestampUTC();

	public String getBaseCurrency();

	public LinkedHashSet<String> currencies();

	public boolean isError();

	public String errorMessage();

}
