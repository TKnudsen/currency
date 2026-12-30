package com.github.TKnudsen.currency.data.currency;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import com.github.TKnudsen.ComplexDataObject.data.complexDataObject.ComplexDataObject;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.BooleanParser;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.DoubleParser;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.Parsers;
import com.github.TKnudsen.ComplexDataObject.model.tools.DateFormatTools;

/**
 * <p>
 * {@link ComplexDataObject}-based implementation of {@link CurrencyDateObject}
 * -- the internal domain representation of one date's currency rates, always
 * EUR-based. Currency-code attribute keys are normalized to upper-case on
 * {@link #add(String, Object)} regardless of the case they arrive in, so
 * every {@code ICurrencySource} implementation produces consistently-keyed
 * objects without needing to handle that itself.
 * </p>
 *
 * @version 1.1 revised in August 2026, added upper-case key normalization
 * @since 2022
 */
public class CurrencyDateComplexDataObject extends ComplexDataObject implements CurrencyDateObject {

	private static DoubleParser doubleParser = new DoubleParser();

	/**
	 * Attribute keys that are metadata, not currency codes -- exempt from the
	 * automatic upper-casing {@link #add(String, Object)} otherwise applies to
	 * every key. Keeping this as the single shared list (rather than each of
	 * {@link #add(String, Object)}, {@link #currencies()}, {@link #isError()},
	 * and {@link #errorMessage()} hard-coding their own copy) is what makes it
	 * safe to add a new metadata field later without silently breaking one of
	 * the others.
	 */
	private static final Set<String> NON_CURRENCY_ATTRIBUTES = new HashSet<>(Arrays.asList(
			CurrencyDateObjects.DATE_ATTRIBUTE, CurrencyDateObjects.DATE_STRING, CurrencyDateObjects.DATE_TIMESTAMP,
			CurrencyDateObjects.BASE_CURRENCY, "Name", "Description", "ID", "error", "message"));

	private String baseCurrency = "USD";

	public CurrencyDateComplexDataObject(String currencyDate) {
		Objects.requireNonNull(currencyDate);

		CurrencyDateObjects.validateDateFormat(currencyDate);

		add(CurrencyDateObjects.DATE_STRING, currencyDate);
	}

	/**
	 * Upper-cases currency-code attributes on the way in, so every attribute key
	 * is canonically upper-case regardless of which code path built this object
	 * (a live API fetch, a database read, a file-based store, ...) or what case
	 * it happened to use.
	 *
	 * <p>
	 * Previously this normalization only happened incidentally, in
	 * {@code CurrencyJsonTransform.transformCurrencyObject()}, via a heuristic
	 * that upper-cased a key only if its parsed value happened to be a
	 * {@code Float} -- correct for the two call sites that existed, but not part
	 * of this class's own contract, so a new {@code ICurrencySource}
	 * implementation that never went through that method (e.g.
	 * {@code FileCurrencySource}) could silently produce objects with lower-case
	 * keys that {@code CurrencyTransform} (which always looks up the upper-case
	 * {@code Currencies} enum name) could not read -- failing with a
	 * "missing rates" error indistinguishable from an actual data gap.
	 */
	@Override
	public void add(String attribute, Object value) {
		if (attribute != null && !NON_CURRENCY_ATTRIBUTES.contains(attribute))
			attribute = attribute.toUpperCase();

		super.add(attribute, value);
	}

	@Override
	public Double getRateForCurrency(String currency) {
		Object attribute = getAttribute(currency == null ? null : currency.toUpperCase());

		return doubleParser.apply(attribute);
	}

	@Override
	public String getCurrencyDateUTC() {
		Date date = null;

		date = (Date) getAttribute(CurrencyDateObjects.DATE_ATTRIBUTE);
		if (date != null)
			return DateFormatTools.pruneDate(date);

		return Parsers.parseString(getAttribute(CurrencyDateObjects.DATE_STRING));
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
		LinkedHashSet<String> currencies = new LinkedHashSet<String>();

		for (String attribute : getAttributes())
			if (!NON_CURRENCY_ATTRIBUTES.contains(attribute))
				currencies.add(attribute);

		return currencies;
	}

	@Override
	public Long getTimestampUTC() {
		if (containsAttribute(CurrencyDateObjects.DATE_TIMESTAMP))
			// Parse rather than hard-cast: a timestamp round-tripped through JSON
			// comes back as an Integer when it fits in 32 bits (org.json narrows
			// to the smallest type), so a direct (Long) cast throws
			// ClassCastException. LongParser normalizes Integer/Long/String alike.
			return CurrencyDateObjects.longParser.apply(getAttribute(CurrencyDateObjects.DATE_TIMESTAMP));

		if (containsAttribute(CurrencyDateObjects.DATE_ATTRIBUTE))
			return ((Date) getAttribute(CurrencyDateObjects.DATE_ATTRIBUTE)).getTime();

		// Neither is set -- e.g. an object reconstructed from a store that only
		// persists DATE_STRING, such as FileCurrencySource. DATE_STRING is
		// guaranteed by the constructor, so derive the time stamp from it instead
		// of failing. Previously this fell through to
		// ((Date) getAttribute(DATE_ATTRIBUTE)).getTime() unconditionally, which
		// threw an un-informative NullPointerException with no indication of what
		// was actually missing.
		String dateString = getCurrencyDateUTC();
		if (dateString == null)
			throw new IllegalStateException("CurrencyDateComplexDataObject.getTimestampUTC: none of "
					+ CurrencyDateObjects.DATE_TIMESTAMP + ", " + CurrencyDateObjects.DATE_ATTRIBUTE + ", or "
					+ CurrencyDateObjects.DATE_STRING + " is set on this object: " + this);

		return DateFormatTools.parse(dateString).getTime();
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
