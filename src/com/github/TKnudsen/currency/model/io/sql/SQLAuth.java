package com.github.TKnudsen.currency.model.io.sql;

import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class SQLAuth {

	static final String URL = "https://www.juergen-bernard.de/sql/sql.php";

	/**
	 * user credentials
	 * 
	 * @param connection
	 */
	static void addAuth(URLConnection connection) {
		String auth = "webuser:Stefan4Paulala";
		byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
		String authHeaderValue = "Basic " + new String(encodedAuth);
		connection.setRequestProperty("Authorization", authHeaderValue);
	}

}
