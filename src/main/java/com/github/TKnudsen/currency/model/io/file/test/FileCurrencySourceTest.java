package com.github.TKnudsen.currency.model.io.file.test;

import java.nio.file.Path;

import com.github.TKnudsen.currency.data.currency.CurrencyDateComplexDataObject;
import com.github.TKnudsen.currency.model.io.file.FileCurrencySource;

/**
 * <p>
 * Round-trip demo for {@link FileCurrencySource}: writes two days of
 * currency data, reads them back, and prints what came out.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class FileCurrencySourceTest {

	public static void main(String[] args) throws Exception {
		Path dir = Path.of(System.getProperty("java.io.tmpdir"), "FileCurrencySourceTest");

		FileCurrencySource source = new FileCurrencySource(dir);

		CurrencyDateComplexDataObject day1 = new CurrencyDateComplexDataObject("2026-01-15");
		day1.add("USD", 1.15);
		day1.add("GBP", 0.86);
		day1.setBaseCurrency("EUR");
		source.uploadCurrenciesForDate(day1);

		CurrencyDateComplexDataObject day2 = new CurrencyDateComplexDataObject("2026-01-16");
		day2.add("USD", 1.16);
		day2.add("GBP", 0.87);
		day2.setBaseCurrency("EUR");
		source.uploadCurrenciesForDate(day2);

		System.out.println("Wrote 2 days to " + dir);

		for (CurrencyDateComplexDataObject cdo : source.selectDailyCurrencies())
			System.out.println(cdo.getCurrencyDateUTC() + ": USD=" + cdo.getRateForCurrency("USD") + ", GBP="
					+ cdo.getRateForCurrency("GBP") + ", base=" + cdo.getBaseCurrency());
	}

}
