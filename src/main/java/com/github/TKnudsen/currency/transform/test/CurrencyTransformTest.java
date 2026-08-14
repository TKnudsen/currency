package com.github.TKnudsen.currency.transform.test;

import com.github.TKnudsen.ComplexDataObject.model.tools.DateTools;
import com.github.TKnudsen.currency.transform.CurrencyTransform;

/**
 * <p>
 * Minimal usage demo for {@link CurrencyTransform}: converts one fixed date's
 * GBP rate to EUR and prints it.
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public class CurrencyTransformTest {

	public static void main(String[] args) {
		CurrencyTransform currencyTransform = new CurrencyTransform("GBP", "EUR");
		Double value = currencyTransform.apply(DateTools.createDate(2010, 1, 1));
		System.out.println(value);
	}

}
