package com.github.TKnudsen.currency.api.openexchangerates.json;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.github.TKnudsen.ComplexDataObject.model.tools.FileTools;

/**
 * <p>
 * Reads and writes a {@link CurrencyLookupJsonObject} (a raw OpenExchangeRates
 * API response) to a local JSON file -- the archive
 * {@code CurrencyLookupHandler} keeps of every date it has ever fetched
 * live, independent of whatever {@code ICurrencySource} is configured.
 * </p>
 *
 * @version 1.0
 * @since 2022
 */
public class CurrencyLookupJsonIO {

	private static final Logger LOG = Logger.getLogger(CurrencyLookupJsonIO.class.getName());

	private static ObjectMapper mapper;

	public static boolean writeFile(String fileName, CurrencyLookupJsonObject currencyLookup) throws IOException {
		if (mapper == null)
			createObjectMapper();

		String directoryName = FileTools.getParentDirectory(fileName);
		FileTools.createDirectory(directoryName);

		File file = new File(fileName);
		try {
			mapper.writeValue(file, currencyLookup);
			return true;
		} catch (IOException e) {
			LOG.log(Level.WARNING, "CurrencyLookupJsonIO: failed to write " + fileName, e);
		}

		return false;
	}

	public static CurrencyLookupJsonObject loadFile(String fileName) {
		if (mapper == null)
			createObjectMapper();

		CurrencyLookupJsonObject jsonObject;
		try {
			File file = new File(fileName);
			if (!file.exists())
				return null;

			jsonObject = mapper.readValue(file, CurrencyLookupJsonObject.class);
			return jsonObject;
		} catch (IOException e) {
			LOG.log(Level.WARNING, "CurrencyLookupJsonIO: failed to read " + fileName, e);
		}

		return null;
	}

	private static void createObjectMapper() {
		mapper = new ObjectMapper();

		// SerializationFeature.FAIL_ON_EMPTY_BEANS
		mapper.enableDefaultTyping(ObjectMapper.DefaultTyping.NON_FINAL);
		mapper.configure(SerializationFeature.WRITE_NULL_MAP_VALUES, true);
		mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
		mapper.setVisibility(PropertyAccessor.ALL, Visibility.NONE);
		mapper.setVisibility(PropertyAccessor.FIELD, Visibility.ANY);
	}
}
