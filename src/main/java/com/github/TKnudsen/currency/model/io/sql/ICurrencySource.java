package com.github.TKnudsen.currency.model.io.sql;

import java.sql.SQLException;
import java.util.List;

import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;

public interface ICurrencySource {

	public List<CurrencyDateObject> selectDailyCurrencies() throws SQLException;

	public void uploadCurrenciesForDate(CurrencyDateObject currencyDateObject);
}
