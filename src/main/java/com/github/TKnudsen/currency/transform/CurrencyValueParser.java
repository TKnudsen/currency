package com.github.TKnudsen.currency.transform;

import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.DoubleParser;

/**
 * <p>
 * {@link DoubleParser} extension that also recognizes a currency symbol/code
 * embedded in the raw value (e.g. {@code "USD 12.50"}) and converts the
 * parsed number to EUR via {@link CurrencyTransform} before returning it.
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public class CurrencyValueParser extends DoubleParser {

	private static final Logger LOG = Logger.getLogger(CurrencyValueParser.class.getName());

	private Date date;

	public CurrencyValueParser(boolean dotMeansThousands) {
		this(null, dotMeansThousands);
	}

	public CurrencyValueParser(Date date, boolean dotMeansThousands) {
		super(dotMeansThousands);
		this.date = date;
	}

	@Override
	public Double apply(Object object) {

		if (object == null)
			return Double.NaN;

		if (object instanceof Double) {
			Double d = (Double) object;
			return new Double(d.doubleValue());
		}

		if (object.equals("NaN"))
			return Double.NaN;

		if (object instanceof Boolean)
			return Double.NaN;

		Double d = super.apply(object);

		if (d != null && !Double.isNaN(d))
			return d;

		// handle currency identification
		String s = object.toString();
		if (s.isEmpty())
			return Double.NaN;
		else if (s.equals("-"))
			return Double.NaN;

		if (s.contains("EUR"))
			return apply(s.replace("EUR", "").trim());
		if (s.contains("&euro"))
			return apply(s.replace("&euro", "").trim());

		CurrencyTransform currencyTransform = null;

		if (s.contains("USD")) {
			currencyTransform = new CurrencyTransform("USD", "EUR");
			s = s.replace("USD", "").trim();
		} else if (s.contains("$")) {
			currencyTransform = new CurrencyTransform("USD", "EUR");
			s = s.replace("$", "").trim();
		} else if (s.contains("JPY")) {
			currencyTransform = new CurrencyTransform("JPY", "EUR");
			s = s.replace("JPY", "").trim();
		} else if (s.contains("GBP")) {
			currencyTransform = new CurrencyTransform("GBP", "EUR");
			s = s.replace("GBP", "").trim();
		} else if (s.contains("RUB")) {
			currencyTransform = new CurrencyTransform("RUB", "EUR");
			s = s.replace("RUB", "").trim();
		} else if (s.contains("CHF")) {
			currencyTransform = new CurrencyTransform("CHF", "EUR");
			s = s.replace("CHF", "").trim();
		} else if (s.contains("HKD")) {
			currencyTransform = new CurrencyTransform("HKD", "EUR");
			s = s.replace("HKD", "").trim();
		} else if (s.contains("ARS")) {
			currencyTransform = new CurrencyTransform("ARS", "EUR");
			s = s.replace("ARS", "").trim();
		} else if (s.contains("AUD")) {
			currencyTransform = new CurrencyTransform("AUD", "EUR");
			s = s.replace("AUD", "").trim();
		} else if (s.contains("BGN")) {
			currencyTransform = new CurrencyTransform("BGN", "EUR");
			s = s.replace("BGN", "").trim();
		} else if (s.contains("CNY")) {
			currencyTransform = new CurrencyTransform("CNY", "EUR");
			s = s.replace("CNY", "").trim();
		} else if (s.contains("DKK")) {
			currencyTransform = new CurrencyTransform("DKK", "EUR");
			s = s.replace("DKK", "").trim();
		} else if (s.contains("HUF")) {
			currencyTransform = new CurrencyTransform("HUF", "EUR");
			s = s.replace("HUF", "").trim();
		} else if (s.contains("NOK")) {
			currencyTransform = new CurrencyTransform("NOK", "EUR");
			s = s.replace("NOK", "").trim();
		} else if (s.contains("PLN")) {
			currencyTransform = new CurrencyTransform("PLN", "EUR");
			s = s.replace("PLN", "").trim();
		} else if (s.contains("SEK")) {
			currencyTransform = new CurrencyTransform("SEK", "EUR");
			s = s.replace("SEK", "").trim();
		} else if (s.contains("SGD")) {
			currencyTransform = new CurrencyTransform("SGD", "EUR");
			s = s.replace("SGD", "").trim();
		} else if (s.contains("TRY")) {
			currencyTransform = new CurrencyTransform("TRY", "EUR");
			s = s.replace("TRY", "").trim();
		} else if (s.contains("CLP")) {
			currencyTransform = new CurrencyTransform("CLP", "EUR");
			s = s.replace("CLP", "").trim();
		} else if (s.contains("IRR")) {
			currencyTransform = new CurrencyTransform("IRR", "EUR");
			s = s.replace("IRR", "").trim();
		} else if (s.contains("PEN")) {
			currencyTransform = new CurrencyTransform("PEN", "EUR");
			s = s.replace("PEN", "").trim();
		} else if (s.contains("CAD")) {
			currencyTransform = new CurrencyTransform("CAD", "EUR");
			s = s.replace("CAD", "").trim();
		} else if (s.contains("BRL")) {
			currencyTransform = new CurrencyTransform("BRL", "EUR");
			s = s.replace("BRL", "").trim();
		} else if (s.contains("INR")) {
			currencyTransform = new CurrencyTransform("INR", "EUR");
			s = s.replace("INR", "").trim();
		} else if (s.contains("ILS")) {
			currencyTransform = new CurrencyTransform("ILS", "EUR");
			s = s.replace("ILS", "").trim();
		} else if (s.contains("KRW")) {
			currencyTransform = new CurrencyTransform("KRW", "EUR");
			s = s.replace("KRW", "").trim();
		} else {
			LOG.warning("CurrencyValueParser.apply: unrecognized currency in value: " + s);
			return Double.NaN;
		}

		// handle currency transformation
		try {
			d = super.apply(s);

			Double ratio = 1.0;
			if (date == null) {
				ratio = currencyTransform.apply(new Date());
			} else
				ratio = currencyTransform.apply(date);
			d *= ratio;
		} catch (Exception e) {
			LOG.log(Level.WARNING, "CurrencyValueParser.apply: currency conversion failed for value " + s, e);
			d = Double.NaN;
		}

		return d;
	}
}
