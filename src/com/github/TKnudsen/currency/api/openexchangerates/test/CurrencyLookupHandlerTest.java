package com.github.TKnudsen.currency.api.openexchangerates.test;

import java.util.Date;

import com.github.TKnudsen.currency.api.openexchangerates.CurrencyDateNotAvailableException;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;
import com.github.TKnudsen.currency.model.io.CurrencyLookupHandler;
import com.github.TKnudsen.timeseries.operations.tools.DateTools;

public class CurrencyLookupHandlerTest {

	public static void main(String[] args) throws CurrencyDateNotAvailableException {

//		Date date = DateTools.createDate(2021, 5, 4, 6, 6, 6, 666)
		Date date = DateTools.createDate(2013, 1,12, 6, 6, 6, 666);
		
		CurrencyDateObject currencyLookup = CurrencyLookupHandler
				.getCurrencyLookup(date);
		
		System.out.println(currencyLookup);
	}

}
