package com.github.TKnudsen.currency.api.openexchangerates.json;

import java.io.File;
import java.io.IOException;

import com.JB.toolsLib.tools.FileTools;
import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

public class CurrencyLookupJsonIO {

	private static ObjectMapper mapper;

	public static boolean writeFile(String fileName, CurrencyLookupJsonObject currencyLookup) {
		if (mapper == null)
			createObjectMapper();

		String directoryName = FileTools.getDirectoryName(fileName);
		new File(directoryName).mkdirs();

		File file = new File(fileName);
		try {
			mapper.writeValue(file, currencyLookup);
			return true;
		} catch (IOException e) {
			e.printStackTrace();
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
			e.printStackTrace();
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
