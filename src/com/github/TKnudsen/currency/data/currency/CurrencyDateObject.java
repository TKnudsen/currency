package com.github.TKnudsen.currency.data.currency;

import java.util.LinkedHashSet;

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
