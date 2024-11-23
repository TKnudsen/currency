package com.github.TKnudsen.currency.model.io.sql;

import java.io.IOException;
import java.net.MalformedURLException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import org.json.JSONObject;

import com.github.TKnudsen.ComplexDataObject.data.complexDataObject.ComplexDataContainer;
import com.github.TKnudsen.ComplexDataObject.data.complexDataObject.ComplexDataObject;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.ParserTools;
import com.github.TKnudsen.ComplexDataObject.model.io.parsers.objects.IntegerParser;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.PostgreSQL;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.SQLTableCreator;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.SQLTableInserter;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.SQLTableSelector;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.SQLTableSelector.Order;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.SQLUtils;
import com.github.TKnudsen.ComplexDataObject.model.io.sql.complexDataObject.SQLTableCreators;
import com.github.TKnudsen.currency.data.currency.CurrencyDateComplexDataObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObjects;

/**
 * used for the communication with my Strato Database. Uses PhP communication. A
 * bit tedious but at least a web-based solution.
 * 
 */
public class StratoCurrencySQL implements ICurrencySource {

	// JDBC driver name and database URL
	static final String JDBC_DRIVER = "com.mysql.jdbc.Driver";
	static final String LOCAL_SCHEMA = "cars";
	static final String WEB_SCHEMA = "cars";
	static final String LOCAL_DB_URL = "jdbc:mysql://localhost:3306/";
	static final String WEB_DB_URL = "jdbc:mysql://rdbms.strato.de";

	private static final String schema = "DB4381649";
	private static final String tableName = "currencies";

	// Database credentials
	static final String LOCAL_USER = "stocks";
	static final String LOCAL_PASSWORD = "REDACTED";
	static final String WEB_USER = "REDACTED";
	static final String WEB_PASSWORD = "REDACTED";

	public static boolean useFloatInsteadOfBoolean = true;
	private static final String PRIMARY_KEY_ATTRIBUTE = CurrencyDateObjects.DATE_ATTRIBUTE;

//	private static final LongParser longparser = new LongParser();

	/**
	 * only needed for the creation of prepared statements
	 * 
	 * @return
	 */
	public static Connection getFakeConnection() {

		try {
			return DriverManager.getConnection(LOCAL_DB_URL + LOCAL_SCHEMA, LOCAL_USER, LOCAL_PASSWORD);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		throw new IllegalArgumentException("no connection fake connection");
	}

	public static boolean tableExists() {
		String tableExistsString = "SHOW TABLES LIKE '" + tableName + "'";
		try {
			JSONObject sendPost = PhPtoSQLTools2.sendPost(tableExistsString);

			if (sendPost != null && sendPost.has("data")) {
				Iterator<String> iterator = sendPost.getJSONObject("data").keys();
				while (iterator.hasNext()) {
					String no = iterator.next();
					JSONObject object = (JSONObject) sendPost.getJSONObject("data").get(no);
					if (object.has("Tables_in_" + schema + " (" + tableName + ")"))
						return true;
				}
			}
		} catch (MalformedURLException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return false;
	}

	public static void createTable(Iterable<CurrencyDateObject> currencyDateObjects) throws SQLException {
		ComplexDataContainer container = createComplexDataContainer(currencyDateObjects);
		createTable(container);
	}

	public static void createTable(CurrencyDateObject cdo) throws SQLException {
		createTable(Arrays.asList(cdo));
	}

	private static ComplexDataContainer createComplexDataContainer(Iterable<CurrencyDateObject> currencyDateObjects) {

		List<ComplexDataObject> list = new ArrayList<>();

		for (CurrencyDateObject currency : currencyDateObjects)
			list.add(wrapToComplexDataObject(currency));

		return new ComplexDataContainer(list, "Date");
	}

	private static ComplexDataObject wrapToComplexDataObject(CurrencyDateObject currency) {
		ComplexDataObject cdo = new ComplexDataObject();
		cdo.add(CurrencyDateObjects.DATE_ATTRIBUTE, currency.getCurrencyDateUTC());
		cdo.add(CurrencyDateObjects.DATE_TIMESTAMP, currency.getTimestampUTC());
		cdo.add(CurrencyDateObjects.BASE_CURRENCY, currency.getBaseCurrency());

		// TODO do not expect that currencies are sorted. Change in the KeyValueObject
		// does not guarantee this any more
		for (String c : currency.currencies())
			cdo.add(c, currency.getRateForCurrency(c));

		return cdo;
	}

	private static void createTable(ComplexDataContainer dataContainer) throws SQLException {
		Objects.requireNonNull(dataContainer);
		Objects.requireNonNull(tableName);

		// no postgreSQL
		String createTableString = SQLTableCreators.createTableString(tableName, dataContainer,
				Arrays.asList(PRIMARY_KEY_ATTRIBUTE), true, false);
		try {
			PhPtoSQLTools2.sendPost(createTableString);
		} catch (MalformedURLException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static Set<String> columnNames() {
		try {
			JSONObject sendPost = PhPtoSQLTools2.sendPost("desc " + schema + "." + tableName);

			IntegerParser integerParser = new IntegerParser();
			SortedMap<Integer, String> attributes = new TreeMap<>();
			for (String no : sendPost.getJSONObject("data").keySet()) {
				JSONObject object = (JSONObject) sendPost.getJSONObject("data").get(no);
				for (String string : object.keySet()) {
					if (string.equals("Field"))
						attributes.put(integerParser.apply(no), object.get(string).toString());
				}
			}

			return new LinkedHashSet<>(attributes.values());
		} catch (MalformedURLException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return null;
	}

	public static void addMissingColumns(CurrencyDateObject currency) {
		ComplexDataObject cdo = wrapToComplexDataObject(currency);

		try {
			Set<String> columnNames = columnNames();
			for (String attribute : cdo.keySet()) {
				if (!columnNames.contains(attribute)) {
					System.err.println("CurrencySQL.addMissingColumns: new attribute deteced. adding to table...");
					Class<?> javaClass = null;
					List<Object> values = new ArrayList<Object>();
					LinkedHashMap<String, Object> keyValuePairs = SQLUtils.createKeyValuePairs(cdo);
					if (!keyValuePairs.containsKey(attribute))
						continue;
					if (keyValuePairs.get(attribute) == null)
						continue;
					if (javaClass == null)
						javaClass = keyValuePairs.get(attribute).getClass();
					else if (javaClass.equals(keyValuePairs.get(attribute).getClass()))
						throw new IllegalArgumentException("Attribute " + attribute
								+ " not in table, attempt to add column faile because the data was of different types ("
								+ javaClass + " and " + keyValuePairs.get(attribute).getClass() + ").");
					values.add(keyValuePairs.get(attribute));
					// no postgreSQL
					String sql = SQLTableCreator.addColumnString(tableName, attribute, javaClass, values, columnNames,
							true, false);

					JSONObject sendPost = PhPtoSQLTools2.sendPost(sql);

					if (!sendPost.get("error").equals("")) {
						System.err.println(sendPost.get("error"));
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static boolean insertCurrency(CurrencyDateObject currency) {
		System.out.print("CurrencySQL.insertCurrency started... ");
		long start = System.currentTimeMillis();

		ComplexDataObject cdo = wrapToComplexDataObject(currency);
		List<LinkedHashMap<String, Object>> keyValuePairs = new ArrayList<LinkedHashMap<String, Object>>();
		LinkedHashMap<String, Object> kvp = SQLUtils.createKeyValuePairs(cdo);
		keyValuePairs.add(kvp);

		try {
			Connection fakeConnection = getFakeConnection();
			String sql = SQLTableInserter.insertRowPreparedStatementString(fakeConnection, schema, tableName, "REPLACE",
					kvp, PostgreSQL.isPostgreSQLConnection(fakeConnection));

			JSONObject sendPost = PhPtoSQLTools2.sendPost(sql);
			System.out.println("done in " + (System.currentTimeMillis() - start) + " ms");

			if (!sendPost.get("error").equals("")) {
				System.err.println(sendPost.get("error"));
				return false;
			}
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	/**
	 * 
	 * @param attributes
	 * @param values     outer list is the rows, inner list the attribute values
	 * @return
	 */
	public static boolean insertAttributeForCurrencyObject(String attribute, Object attributeValue, String primaryKey) {

		try {
			String sql = "update " + tableName + " set " + attribute + "='" + attributeValue + "' where id='"
					+ primaryKey + "'";
			JSONObject sendPost = PhPtoSQLTools2.sendPost(sql);
			if (!sendPost.get("error").equals("")) {
				System.err.println(sendPost.get("error"));
				return false;
			}
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public static List<CurrencyDateObject> selectCurrencies() throws SQLException {
		System.out.print("CurrencySQL.selectCurrencies started... ");
		long start = System.currentTimeMillis();

		List<CurrencyDateObject> cdos = new ArrayList<>();

		if (!tableExists()) {
			System.err.println("CurrencySQL.selectCurrencies: table " + tableName + " does not exist");
			return null;
		}

		Connection fakeConnection = getFakeConnection();

		PreparedStatement pstmt = SQLTableSelector.selectAllFromTablePreparedStatement(fakeConnection,
				"DOESNOTMATTERNEVERUSED", tableName, CurrencyDateObjects.DATE_ATTRIBUTE, Order.DESC);

		String pSQL = pstmt.toString();
		pstmt.close();
		// hack: remove the first part before the SQL query starts
		if (pSQL.contains("ClientPreparedStatement: "))
			pSQL = pSQL.substring(pSQL.indexOf("ClientPreparedStatement: ") + 25, pSQL.length());
		else
			throw new NullPointerException("CurrencySQL.selectCurrencies: unable to create SQL String for " + pSQL);

		System.out.print("sending prepared statement... ");
		int i = 0;
		try {
			JSONObject sendPost = PhPtoSQLTools2.sendPost(pSQL);
			System.out.print("interpreting sql data:");
			if (!sendPost.get("error").equals("")) {
				System.err.println(sendPost.get("error"));
			} else {
				JSONObject jsonObject = sendPost.getJSONObject("data");
				Iterator<String> keys = jsonObject.keys();
				while (keys.hasNext()) {
					String id = keys.next();
//					System.out.println(jsonObject.get(id));
					JSONObject jsonObject2 = jsonObject.getJSONObject(id);
					try {
						Object date = jsonObject2.get(CurrencyDateObjects.DATE_ATTRIBUTE);
						Objects.requireNonNull(date);
						CurrencyDateComplexDataObject cdo = new CurrencyDateComplexDataObject((String) date);

						Iterator<String> keys2 = jsonObject2.keys();
						while (keys2.hasNext()) {
							String attribute = keys2.next();
							cdo.add(attribute, parseAttribute(attribute, jsonObject2.get(attribute)));
						}

						if (i % 100 == 0)
							System.out.print("[" + i + "]");
						i++;
						cdos.add(cdo);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		System.out.println("[" + (i) + "] ");

		System.out.println("done in " + (System.currentTimeMillis() - start) + " ms");
		return cdos;
	}

	@SuppressWarnings("unchecked")
	public static <T> T parseAttribute(String attribute, Object value) {

		if (attribute.equals(CurrencyDateObjects.DATE_ATTRIBUTE))
			return (T) String.valueOf(value);
		if (attribute.equals(CurrencyDateObjects.DATE_TIMESTAMP))
			return (T) ParserTools.parseLong(value);
		if (attribute.equals(CurrencyDateObjects.BASE_CURRENCY))
			return (T) String.valueOf(value);
		if (attribute.equals("Name"))
			return (T) String.valueOf(value);
		if (attribute.equals("Description"))
			return (T) String.valueOf(value);
		if (attribute.equals("ID"))
			return (T) ParserTools.parseLong(value);

		return (T) ParserTools.parseFloat(value);
	}

	@Override
	public List<CurrencyDateObject> selectDailyCurrencies() throws SQLException {
		return selectCurrencies();
	}

	/**
	 * write to database
	 */
	public static void uploadCurrencyDateObjecty(CurrencyDateObject currencyDateObject) {
		if (!StratoCurrencySQL.tableExists())
			try {
				// create table
				StratoCurrencySQL.createTable(currencyDateObject);
			} catch (SQLException e) {
				e.printStackTrace();
			}

		StratoCurrencySQL.addMissingColumns(currencyDateObject);

		StratoCurrencySQL.insertCurrency(currencyDateObject);
	}

	@Override
	/**
	 * write to database
	 */
	public void uploadCurrenciesForDate(CurrencyDateObject currencyDateObject) {
		uploadCurrencyDateObjecty(currencyDateObject);
	}

}
