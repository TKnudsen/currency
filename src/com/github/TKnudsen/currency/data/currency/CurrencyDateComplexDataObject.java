package com.github.TKnudsen.currency.data.currency;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import com.github.TKnudsen.ComplexDataObject.data.complexDataObject.ComplexDataObject;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.BooleanParser;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.DoubleParser;

public class CurrencyDateComplexDataObject extends ComplexDataObject implements CurrencyDateObject {

	private static DoubleParser doubleParser = new DoubleParser();

	public CurrencyDateComplexDataObject(String currencyDate) {
		Objects.requireNonNull(currencyDate);

		CurrencyDateObjects.validateDateFormat(currencyDate);

		add(CurrencyDateObjects.DATE_ATTRIBUTE, currencyDate);
	}

	@Override
	public Double getRateForCurrency(String currency) {
		Object attribute = getAttribute(currency);

		return doubleParser.apply(attribute);
	}

	@Override
	public String getCurrencyDateUTC() {
		return getAttribute(CurrencyDateObjects.DATE_ATTRIBUTE).toString();
	}

	@Override
	public String getBaseCurrency() {
		return "USD";
	}

	@Override
	public LinkedHashSet<String> currencies() {
		Set<String> attributes2 = this.getAttributes();

		LinkedHashSet<String> currencies = new LinkedHashSet<String>();

		for (String attribute : attributes2)
			if (attribute.equals(CurrencyDateObjects.DATE_ATTRIBUTE))
				continue;
			else if (attribute.equals(CurrencyDateObjects.DATE_ATTRIBUTE))
				continue;
			else if (attribute.equals(CurrencyDateObjects.DATE_TIMESTAMP))
				continue;
			else if (attribute.equals("Name"))
				continue;
			else if (attribute.equals("Description"))
				continue;
			else if (attribute.equals("ID"))
				continue;
			else
				currencies.add(attribute);

		System.out.println(currencies);

		return currencies;
	}

	@Override
	public Long getTimestampUTC() {
		return (Long) getAttribute(CurrencyDateObjects.DATE_TIMESTAMP);
	}

	@Override
	public boolean isError() {
		Object object = getAttribute("error");
		if (object == null)
			return false;
		return (new BooleanParser().apply(object) == true);
	}

	@Override
	public String errorMessage() {
		Object object = getAttribute("message");
		if (object == null)
			return "";
		return String.valueOf(object);
	}

}
