package com.github.TKnudsen.currency.transform.test;

import com.github.TKnudsen.currency.transform.CurrencyTransform;
import com.github.TKnudsen.timeseries.operations.tools.DateTools;

public class CurrencyTransformTest {

	public static void main(String[] args) {
		CurrencyTransform currencyTransform = new CurrencyTransform("GBP", "EUR");
		Double value = currencyTransform.apply(DateTools.createDate(2010, 1, 1));
		System.out.println(value);
	}

}
