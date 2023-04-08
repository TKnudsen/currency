package com.github.TKnudsen.currency.data.currency;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import com.github.TKnudsen.ComplexDataObject.data.complexDataObject.ComplexDataObject;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.BooleanParser;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.DoubleParser;
import com.github.TKnudsen.currency.model.tools.DateFormatTools;

public class CurrencyDateComplexDataObject extends ComplexDataObject implements CurrencyDateObject {

	private static DoubleParser doubleParser = new DoubleParser();

	private String baseCurrency = "USD";

	public CurrencyDateComplexDataObject(String currencyDate) {
		Objects.requireNonNull(currencyDate);

		CurrencyDateObjects.validateDateFormat(currencyDate);

		add(CurrencyDateObjects.DATE_STRING, currencyDate);
	}

	@Override
	public Double getRateForCurrency(String currency) {
		Object attribute = getAttribute(currency);

		return doubleParser.apply(attribute);
	}

	@Override
	public String getCurrencyDateUTC() {
		Date date = null;
		if (containsAttribute(CurrencyDateObjects.DATE_STRING))
			return getAttribute(CurrencyDateObjects.DATE_STRING).toString();
		else {
			date = (Date) getAttribute(CurrencyDateObjects.DATE_ATTRIBUTE);
			return DateFormatTools.pruneDate(date);
		}
	}

	@Override
	public String getBaseCurrency() {
		return baseCurrency;
	}

	public void setBaseCurrency(String baseCurrency) {
		this.baseCurrency = baseCurrency;
	}

	@Override
	public LinkedHashSet<String> currencies() {
		Set<String> attributes2 = this.getAttributes();

		LinkedHashSet<String> currencies = new LinkedHashSet<String>();

		for (String attribute : attributes2)
			if (attribute.equals(CurrencyDateObjects.DATE_ATTRIBUTE))
				continue;
			else if (attribute.equals(CurrencyDateObjects.DATE_STRING))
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
		if (containsAttribute(CurrencyDateObjects.DATE_TIMESTAMP))
			return (Long) getAttribute(CurrencyDateObjects.DATE_TIMESTAMP);
		else
			return ((Date) getAttribute(CurrencyDateObjects.DATE_ATTRIBUTE)).getTime();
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
