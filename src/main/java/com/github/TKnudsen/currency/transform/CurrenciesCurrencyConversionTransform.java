package com.github.TKnudsen.currency.transform;

import java.util.function.Function;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class CurrenciesCurrencyConversionTransform implements Function<String, Currencies> {

	private final boolean throwErrorDialogOnFail;

	public CurrenciesCurrencyConversionTransform() {
		this(true);
	}

	public CurrenciesCurrencyConversionTransform(boolean throwErrorDialogOnFail) {
		this.throwErrorDialogOnFail = throwErrorDialogOnFail;
	}

	@Override
	public Currencies apply(String currency) {
		if (currency == null)
			return null;

		Currencies retrieveEnum = Currencies.retrieveEnum(currency);
		if (retrieveEnum != null)
			return retrieveEnum;

		String curr = currency.toUpperCase();
		retrieveEnum = Currencies.retrieveEnum(curr);
		if (retrieveEnum != null)
			return retrieveEnum;

		switch (currency) {
		case "Euro":
			return Currencies.EUR;
		case "Dollar":
			return Currencies.USD;
		case "Pound":
			return Currencies.GBP;
		case "GBp":
			return Currencies.GBP;
		case "MXP":
			return Currencies.MXN;
		case "ZAc":
			return Currencies.ZAC;// south African cent (not Rand ZAR)
		default:
			if (!throwErrorDialogOnFail)
				return null;

			System.err.println("CurrenciesCurrencyConversionTransform: undefined currency transform: " + currency);

			JOptionPane.showMessageDialog(new JFrame(),
					"CurrenciesCurrencyConversionTransform: undefined currency transform: " + currency
							+ ". User input needed.");
		}

		throw new IllegalArgumentException(
				"CurrenciesCurrencyConversionTransform.apply: unable to convert string to currency.");
	}

}
