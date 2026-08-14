package com.github.TKnudsen.currency.model.io.sql;

import java.sql.SQLException;
import java.util.List;

import com.github.TKnudsen.currency.data.currency.CurrencyDateComplexDataObject;

/**
 * <p>
 * Contract for loading and persisting currency exchange rate data. This is
 * the pluggable storage boundary {@code CurrencyLookupHandler} depends on --
 * {@link com.github.TKnudsen.currency.model.io.file.FileCurrencySource} is
 * the only implementation shipped in this project itself; a real deployment
 * typically supplies its own database-backed one instead (e.g.
 * {@code PostgresCurrencySQL} in {@code stocksapi}).
 * </p>
 *
 * <p>
 * Both read and write operations work exclusively with
 * {@link CurrencyDateComplexDataObject} - the internal domain representation
 * with EUR as the base currency.
 * </p>
 *
 * <p>
 * Callers are responsible for converting from external API formats (e.g.
 * {@code CurrencyLookupJsonObject}) into a
 * {@link CurrencyDateComplexDataObject} before calling
 * {@link #uploadCurrenciesForDate}. See
 * {@code com.github.TKnudsen.currency.transform.CurrencyJsonTransform} for that
 * conversion.
 * </p>
 *
 * @version 2.0 revised in February, now specific to
 *          CurrencyDateComplexDataObject.
 * @since 2023
 */
public interface ICurrencySource {

	/**
	 * Loads all available daily currency records from the underlying store.
	 *
	 * @return list of {@link CurrencyDateComplexDataObject}, EUR-based; never null
	 * @throws SQLException if a database error occurs
	 */
	List<CurrencyDateComplexDataObject> selectDailyCurrencies() throws SQLException;

	/**
	 * Persists the currency rates for a single date to the underlying store.
	 *
	 * <p>
	 * The provided object must already be EUR-normalised. Implementations are not
	 * required to perform any currency conversion.
	 *
	 * @param currencyDateObject the EUR-normalised currency data to persist; must
	 *                           not be null
	 * @throws SQLException if a database error occurs
	 */
	void uploadCurrenciesForDate(CurrencyDateComplexDataObject currencyDateObject) throws SQLException;

}