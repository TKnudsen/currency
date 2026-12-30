package com.github.TKnudsen.currency.model.io.file;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.json.JSONException;
import org.json.JSONObject;

import com.github.TKnudsen.currency.data.currency.CurrencyDateComplexDataObject;
import com.github.TKnudsen.currency.data.currency.CurrencyDateObjects;
import com.github.TKnudsen.currency.model.io.sql.ICurrencySource;

/**
 * Minimal, dependency-free {@link ICurrencySource} backed by one JSON file
 * per date in a local directory.
 *
 * <p>
 * Exists so the currency library is genuinely usable standalone -- a new
 * consumer bootstrapping, a demo, a test -- without first having to write a
 * real database-backed {@link ICurrencySource} (the only other
 * implementation, {@code PostgresCurrencySQL}, lives downstream in
 * {@code stocksapi} and depends on that project's own DB access layer).
 *
 * <p>
 * Not intended as a production-scale store: {@link #selectDailyCurrencies()}
 * reads and parses every file in the directory on every call, which is fine
 * for a few thousand dates but not for a multi-decade, high-frequency
 * archive.
 *
 * <p>
 * {@code ICurrencySource}'s methods declare {@code throws SQLException} for
 * every implementation, including this one -- a slightly awkward fit for a
 * file-based store, but changing the interface itself is out of scope here.
 * {@link IOException}s are wrapped as {@code SQLException} with the original
 * as cause.
 *
 * @version 1.1 (revised December 2026)
 * @since 2026
 */
public class FileCurrencySource implements ICurrencySource {

	private static final Path DEFAULT_DIRECTORY = Paths.get("data", "currency", "store");

	private final Path directory;

	/** Uses the default directory {@code data/currency/store} (relative to the working directory). */
	public FileCurrencySource() {
		this(DEFAULT_DIRECTORY);
	}

	public FileCurrencySource(Path directory) {
		this.directory = Objects.requireNonNull(directory, "directory must not be null");
		try {
			Files.createDirectories(directory);
		} catch (IOException e) {
			throw new IllegalArgumentException("FileCurrencySource: could not create directory " + directory, e);
		}
	}

	@Override
	public List<CurrencyDateComplexDataObject> selectDailyCurrencies() throws SQLException {
		List<CurrencyDateComplexDataObject> result = new ArrayList<>();

		File[] files = directory.toFile().listFiles((dir, name) -> name.endsWith(".json"));
		if (files == null)
			// listFiles returns null when the directory is missing or cannot be
			// read, which is a real storage failure. Returning an empty list here
			// would masquerade as an empty store and silently trigger live API
			// re-fetches, so surface it as the SQLException the contract declares.
			throw new SQLException(
					"FileCurrencySource: cannot list directory (missing or inaccessible): " + directory);

		Arrays.sort(files);

		for (File file : files) {
			try {
				String json = Files.readString(file.toPath(), StandardCharsets.UTF_8);
				result.add(fromJson(new JSONObject(json)));
			} catch (IOException e) {
				throw new SQLException("FileCurrencySource: failed to read " + file, e);
			} catch (JSONException e) {
				// A malformed or truncated file is a load failure, not a silently
				// skipped record: fail fast with the offending path so the bad
				// file can be found, rather than letting a runtime exception
				// propagate past the SQLException contract.
				throw new SQLException("FileCurrencySource: malformed JSON in " + file, e);
			}
		}

		return result;
	}

	@Override
	public void uploadCurrenciesForDate(CurrencyDateComplexDataObject cdo) throws SQLException {
		Objects.requireNonNull(cdo, "cdo must not be null");

		String date = cdo.getCurrencyDateUTC();
		Path file = directory.resolve(date + ".json");
		// Write to a sibling temporary file first, then move it into place, so an
		// interrupted write can never leave a partial ".json" file that the next
		// selectDailyCurrencies() would try (and fail) to parse. The temporary
		// name ends in ".tmp", so it is excluded by the ".json" read filter.
		Path tmp = directory.resolve(date + ".json.tmp");
		try {
			Files.writeString(tmp, toJson(cdo).toString(2), StandardCharsets.UTF_8);
			try {
				Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				// Some filesystems cannot move atomically; fall back to a plain
				// replace, which is still safer than writing the target in place.
				Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			try {
				Files.deleteIfExists(tmp);
			} catch (IOException suppressed) {
				e.addSuppressed(suppressed);
			}
			throw new SQLException("FileCurrencySource: failed to write " + file, e);
		}
	}

	// -------------------------------------------------------------------------
	// JSON (de)serialization
	// -------------------------------------------------------------------------

	private JSONObject toJson(CurrencyDateComplexDataObject cdo) {
		JSONObject json = new JSONObject();

		for (String key : cdo.getAttributes()) {
			Object value = cdo.getAttribute(key);
			// java.util.Date/java.sql.Date is not a JSON-native type and is not
			// needed for a round trip -- DATE_STRING alone is enough for
			// getCurrencyDateUTC() to resolve the date on read-back.
			if (value instanceof java.util.Date)
				continue;
			json.put(key, value);
		}

		json.put(CurrencyDateObjects.BASE_CURRENCY, cdo.getBaseCurrency());

		return json;
	}

	private CurrencyDateComplexDataObject fromJson(JSONObject json) {
		String dateStr = json.getString(CurrencyDateObjects.DATE_STRING);
		CurrencyDateComplexDataObject cdo = new CurrencyDateComplexDataObject(dateStr);

		for (String key : json.keySet()) {
			if (key.equals(CurrencyDateObjects.DATE_STRING))
				continue; // already set by the constructor
			if (key.equals(CurrencyDateObjects.BASE_CURRENCY))
				continue; // set explicitly below, not a currency rate
			cdo.add(key, json.get(key));
		}

		cdo.setBaseCurrency(json.optString(CurrencyDateObjects.BASE_CURRENCY, "EUR"));

		return cdo;
	}
}
