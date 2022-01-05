package com.github.TKnudsen.currency.api.openexchangerates.test;

import java.io.File;
import java.io.FilenameFilter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.github.TKnudsen.ComplexDataObject.model.io.FileUtils;
import com.github.TKnudsen.ComplexDataObject.model.tools.Threads;
import com.github.TKnudsen.currency.api.openexchangerates.CurrencyDateNotAvailableException;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonIO;
import com.github.TKnudsen.currency.api.openexchangerates.json.CurrencyLookupJsonObject;
import com.github.TKnudsen.currency.model.io.sql.CurrencySQL;

public class CurrencyLookupFilesToDatabase {

	public static void main(String[] args) throws CurrencyDateNotAvailableException {

		List<File> files = new ArrayList<>();
		FileUtils.listFilesOfDirectoryAndSubdirectories("./data/currency/lookup/", files, new FilenameFilter() {

			@Override
			public boolean accept(File dir, String name) {
				return name.endsWith("json");
			}
		}, false,true);

		for (File file : files) {
			System.out.println(file.getAbsolutePath());
			CurrencyLookupJsonObject dailyCurrencyLookup = CurrencyLookupJsonIO.loadFile(file.getAbsolutePath());

			if (!CurrencySQL.tableExists())
				try {
					CurrencySQL.createTable(dailyCurrencyLookup);
				} catch (SQLException e) {
					e.printStackTrace();
				}

			CurrencySQL.addMissingColumns(dailyCurrencyLookup);
			CurrencySQL.insertCurrency(dailyCurrencyLookup);
			
			Threads.sleep(1000);
		}
	}

}
