package com.github.TKnudsen.currency.transform;

import java.util.Calendar;
import java.util.Date;
import java.util.function.Function;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import com.github.TKnudsen.currency.api.openexchangerates.CurrencyDateNotAvailableException;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;
import com.github.TKnudsen.currency.model.io.CurrencyLookupHandler;
import com.github.TKnudsen.timeseries.operations.tools.DateTools;

public class CurrencyTransform implements Function<Date, Double> {

	private Currencies sourceCurrencyEnum;
	private Currencies destinationCurrencyEnum;
	private final boolean tryWithOlderDateWhenNoInformationAvailable;

	public CurrencyTransform(String sourceCurrency, String destinationCurrency) {
		this(sourceCurrency, destinationCurrency, true);
	}

	public CurrencyTransform(String sourceCurrency, String destinationCurrency,
			boolean tryWithOlderDateWhenNoInformationAvailable) {
		CurrenciesCurrencyConversionTransform transform = new CurrenciesCurrencyConversionTransform();
		sourceCurrencyEnum = transform.apply(sourceCurrency);
		destinationCurrencyEnum = transform.apply(destinationCurrency);

		this.tryWithOlderDateWhenNoInformationAvailable = tryWithOlderDateWhenNoInformationAvailable;
	}

	@Override
	public Double apply(Date t) {
		if (sourceCurrencyEnum.equals(destinationCurrencyEnum))
			return 1.0;

		CurrencyDateObject object;
		try {
			object = CurrencyLookupHandler.getCurrencyLookup(t);
		} catch (CurrencyDateNotAvailableException e) {
			if (tryWithOlderDateWhenNoInformationAvailable) {
				Date minusOne = DateTools.addDateOrTime(t, Calendar.DATE, -1);
				return apply(minusOne);
			} else
				throw new IllegalArgumentException("CurrencyTransform has a problem with the given date: " + t);
		}

		if (object != null) {
			Double valueSourceRelativeToUSD = object.getRateForCurrency(sourceCurrencyEnum.name());
			Double valueDestinationRelativeToUSD = object.getRateForCurrency(destinationCurrencyEnum.name());

			if (valueSourceRelativeToUSD != null && valueDestinationRelativeToUSD != null)
				if (!Double.isNaN(valueSourceRelativeToUSD) && !Double.isNaN(valueDestinationRelativeToUSD))
					return valueDestinationRelativeToUSD / valueSourceRelativeToUSD;
		} else {
			JOptionPane.showMessageDialog(new JFrame(), "CurrencyTransform: unable to lookup data for date " + t + ".");
		}

		JOptionPane.showMessageDialog(new JFrame(), "CurrencyTransform: unable to transform " + sourceCurrencyEnum
				+ " into " + destinationCurrencyEnum + ".");

		throw new IllegalArgumentException(
				"CurrencyTransform has a problem with one of the enums: " + sourceCurrencyEnum.name() + " or "
						+ destinationCurrencyEnum.name() + ". CurrencyLookupJsonObject: " + object);
	}

	public boolean isTryWithOlderDateWhenNoInformationAvailable() {
		return tryWithOlderDateWhenNoInformationAvailable;
	}

	/**
	 * convenient method to keep internal currency logic out of other classes
	 * 
	 * @param sourceCurrency
	 * @param destinationCurrency
	 * @param currencyDate
	 * @return
	 */
	public static double transform(String sourceCurrency, String destinationCurrency, Date currencyDate) {
		CurrencyTransform currencyTransform = new CurrencyTransform(sourceCurrency, destinationCurrency);
		double multiplier = currencyTransform.apply(currencyDate);
		return multiplier;
	}
}
