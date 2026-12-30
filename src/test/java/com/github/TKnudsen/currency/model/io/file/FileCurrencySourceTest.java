package com.github.TKnudsen.currency.model.io.file;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.github.TKnudsen.currency.data.currency.CurrencyDateComplexDataObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObjects;

/**
 * <p>
 * Regression tests for {@link FileCurrencySource}: JSON round trip, the
 * integer-timestamp round-trip bug, malformed-input and inaccessible-directory
 * error reporting, and atomic writes.
 * </p>
 *
 * @version 1.0
 * @since 2026
 */
public class FileCurrencySourceTest {

	private Path dir;

	@Before
	public void setUp() throws IOException {
		dir = Files.createTempDirectory("currency-file-source-test");
	}

	@After
	public void tearDown() throws IOException {
		if (dir != null && Files.exists(dir)) {
			try (Stream<Path> paths = Files.walk(dir)) {
				paths.sorted(Comparator.reverseOrder()).forEach(p -> {
					try {
						Files.deleteIfExists(p);
					} catch (IOException ignore) {
						// best-effort temp cleanup
					}
				});
			}
		}
	}

	@Test
	public void writesAndReadsBackARate() throws SQLException {
		FileCurrencySource source = new FileCurrencySource(dir);

		CurrencyDateComplexDataObject written = new CurrencyDateComplexDataObject("2020-01-01");
		written.add("USD", 1.23);
		source.uploadCurrenciesForDate(written);

		List<CurrencyDateComplexDataObject> read = new FileCurrencySource(dir).selectDailyCurrencies();
		assertEquals(1, read.size());
		assertEquals(Double.valueOf(1.23), read.get(0).getRateForCurrency("USD"));
	}

	/**
	 * A timestamp that fits in 32 bits comes back from org.json as an Integer, so
	 * the previous {@code (Long)} cast in {@code getTimestampUTC()} threw a
	 * ClassCastException on round trip. It must now return the original value.
	 */
	@Test
	public void timestampRoundTripsThroughFileStore() throws SQLException {
		FileCurrencySource source = new FileCurrencySource(dir);

		long timestamp = 1622851191L; // fits in an int -> org.json narrows to Integer
		CurrencyDateComplexDataObject written = new CurrencyDateComplexDataObject("2021-06-05");
		written.add(CurrencyDateObjects.DATE_TIMESTAMP, timestamp);
		source.uploadCurrenciesForDate(written);

		CurrencyDateComplexDataObject read = new FileCurrencySource(dir).selectDailyCurrencies().get(0);
		assertEquals(Long.valueOf(timestamp), read.getTimestampUTC());
	}

	@Test
	public void malformedJsonReportsStorageFailureWithPath() throws IOException {
		Files.writeString(dir.resolve("2020-01-01.json"), "{ this is not valid json", StandardCharsets.UTF_8);

		try {
			new FileCurrencySource(dir).selectDailyCurrencies();
			fail("expected SQLException for malformed JSON");
		} catch (SQLException e) {
			assertNotNull(e.getMessage());
			assertTrue(e.getMessage().contains("2020-01-01.json"));
		}
	}

	@Test
	public void inaccessibleDirectoryReportsStorageFailure() throws IOException {
		FileCurrencySource source = new FileCurrencySource(dir);
		Files.delete(dir); // directory becomes inaccessible -> listFiles() returns null

		try {
			source.selectDailyCurrencies();
			fail("expected SQLException for an inaccessible directory");
		} catch (SQLException e) {
			assertTrue(e.getMessage().contains(dir.toString()));
		}
	}

	@Test
	public void writeLeavesNoTemporaryFileBehind() throws SQLException, IOException {
		FileCurrencySource source = new FileCurrencySource(dir);

		CurrencyDateComplexDataObject written = new CurrencyDateComplexDataObject("2020-02-02");
		written.add("USD", 1.0);
		source.uploadCurrenciesForDate(written);

		try (Stream<Path> paths = Files.list(dir)) {
			long tmpCount = paths.filter(p -> p.getFileName().toString().endsWith(".tmp")).count();
			assertEquals("no .tmp file should remain after a successful write", 0, tmpCount);
		}
		assertTrue(Files.exists(dir.resolve("2020-02-02.json")));
	}
}
