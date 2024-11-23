package com.github.TKnudsen.currency.model.io.sql;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import com.github.TKnudsen.ComplexDataObject.data.complexDataObject.ComplexDataObject;
import com.github.TKnudsen.ComplexDataObject.data.complexDataObject.PrimaryKeyDataContainer;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.SQLTableSelector;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.SQLTableSelector.Order;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.complexDataObject.SQLTableCreators;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.complexDataObject.SQLTableInserters;
import com.github.TKnudsen.currency.data.currency.CurrencyDateComplexDataObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObjects;

public class PostgresCurrencySQL implements ICurrencySource {

	public static final String SCHEMA_POSTGRES = "public";
	public static final String TABLE_POSTGRES = "euro_conversion";
	public static final String DATE_COLUMN_POSTGRES = "date";

	private final Connection connection;

	private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

	public PostgresCurrencySQL(Connection connection) {
		this.connection = connection;
	}

	@Override
	/**
	 * Selects the currency CDOs from the PostgresQL Database (not from the
	 * php-based solution I was using earlier).
	 * 
	 * @return
	 * @throws SQLException
	 */
	public List<CurrencyDateObject> selectDailyCurrencies() throws SQLException {

		List<ComplexDataObject> temp = SQLTableSelector.selectAllFromTable(connection, SCHEMA_POSTGRES, TABLE_POSTGRES,
				DATE_COLUMN_POSTGRES, Order.DESC);

		int i = 0;
		List<CurrencyDateObject> out = new ArrayList<>();
		for (ComplexDataObject cdo : temp) {
			Date date = (Date) cdo.getAttribute(DATE_COLUMN_POSTGRES);
			cdo.add(CurrencyDateObjects.DATE_ATTRIBUTE, date);

			Objects.requireNonNull(date);
			CurrencyDateComplexDataObject c = new CurrencyDateComplexDataObject(dateFormat.format(date));

			for (String attribute : cdo.getAttributes()) {
				Object o = com.github.TKnudsen.currency.model.io.sql.StratoCurrencySQL.parseAttribute(attribute,
						cdo.getAttribute(attribute));
				if (o instanceof Float)
					c.add(attribute.toUpperCase(), o);
				else
					c.add(attribute, o);
			}

			c.setBaseCurrency("EUR");

			if (i % 100 == 0)
				System.out.print("[" + i + "]");
			i++;
			out.add(c);
		}

		// ID is interpreted as 0 even if null
		// which causes evil map collisions in the complex data container
		for (CurrencyDateObject cdo : out)
			((CurrencyDateComplexDataObject) cdo).add("ID", null);

		return out;
	}

	@Override
	/**
	 * TODO: needs testing.
	 */
	public void uploadCurrenciesForDate(CurrencyDateObject currencyDateObject) {
		Objects.requireNonNull(currencyDateObject);

		CurrencyDateComplexDataObject cdo = null;
		if (currencyDateObject instanceof CurrencyDateComplexDataObject)
			cdo = (CurrencyDateComplexDataObject) currencyDateObject;
		else {
			cdo = new CurrencyDateComplexDataObject(currencyDateObject.getCurrencyDateUTC());
			// TODO do not expect that currencies are sorted. Change in the KeyValueObject
			// does not guarantee this any more
			for (String currency : currencyDateObject.currencies())
				cdo.add(currency.toLowerCase(), currencyDateObject.getRateForCurrency(currency));
		}

		PrimaryKeyDataContainer container = new PrimaryKeyDataContainer(cdo, DATE_COLUMN_POSTGRES);

		try {
			SQLTableCreators.createTable(connection, SCHEMA_POSTGRES, TABLE_POSTGRES, container,
					Arrays.asList(DATE_COLUMN_POSTGRES), true);

			SQLTableInserters.insertRow(connection, SCHEMA_POSTGRES, TABLE_POSTGRES, DATE_COLUMN_POSTGRES, cdo, true);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
