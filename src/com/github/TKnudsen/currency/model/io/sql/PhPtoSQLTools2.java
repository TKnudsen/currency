package com.github.TKnudsen.currency.model.io.sql;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import org.apache.http.HttpStatus;
import org.json.JSONObject;

/**
 * exists twice (once more in cars) but I did not find a place to put it, argh.
 *
 */
public class PhPtoSQLTools2 {

	public static void main(String[] args) throws Exception {
		sendPost("SELECT * FROM darmstadt");
	}

	public static JSONObject sendPost(String query) throws MalformedURLException, IOException {

//		String url = "https://selfsolve.apple.com/wcResults.do";

		HttpsURLConnection httpClient = (HttpsURLConnection) new URL(SQLAuth.URL).openConnection();

		// add request header
		httpClient.setRequestMethod("POST");
		httpClient.setRequestProperty("User-Agent", "Mozilla/5.0");
		httpClient.setRequestProperty("Accept-Language", "en-US,en;q=0.5");
//		httpClient.setRequestProperty("Content-Type", "application/json; utf-8");
		httpClient.setRequestProperty("Accept", "application/json");

		SQLAuth.addAuth(httpClient);

//		String q = "SELECT * FROM darmstadt";
		String encoded = URLEncoder.encode(query, "UTF-8");
		String urlParameters = "db=DB1&q=" + encoded;

		// Send post request
		httpClient.setDoOutput(true);
		try (DataOutputStream wr = new DataOutputStream(httpClient.getOutputStream())) {
			wr.writeBytes(urlParameters);
			wr.flush();
		}

		int responseCode = httpClient.getResponseCode();
//		System.out.println("\nSending 'POST' request to URL : " + URL+ ", \t response code: "+responseCode);
//		System.out.println("Post parameters : " + urlParameters);
//		System.out.println("Response Code : " + responseCode);

		try (BufferedReader in = new BufferedReader(new InputStreamReader(httpClient.getInputStream()))) {

			String line;
			StringBuilder response = new StringBuilder();

			while ((line = in.readLine()) != null) {
				response.append(line);
			}

			// print result
//			System.out.println(response.toString());

			try {
				JSONObject jsonObject = new JSONObject(response.toString());
//				System.out.println(jsonObject);

				if (jsonObject.has("error"))
					if (!jsonObject.get("error").equals(""))
						System.err.println("PhPtoSQLTools: " + jsonObject.get("error"));

				return jsonObject;
			} catch (Exception e) {
				e.printStackTrace();
			}
			return null;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public static JSONObject sendGET(String query) throws IOException {

		String encoded = URLEncoder.encode(query, "UTF-8");

		URL myURL = new URL(SQLAuth.URL + "db=DB1&q=" + encoded);
		HttpURLConnection connection = (HttpURLConnection) myURL.openConnection();
		connection.setRequestMethod("GET");

		SQLAuth.addAuth(connection);

		connection.connect();
		int status = connection.getResponseCode();
		InputStream inputStream;
		if (status >= HttpStatus.SC_BAD_REQUEST)
			inputStream = connection.getErrorStream();
		else
			inputStream = connection.getInputStream();

		BufferedReader streamReader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
		StringBuilder responseStrBuilder = new StringBuilder();
		String inputStr;
		while ((inputStr = streamReader.readLine()) != null)
			responseStrBuilder.append(inputStr);

		streamReader.close();
		connection.disconnect();

		System.out.println(responseStrBuilder.toString());
		try {
			JSONObject jsonObject = new JSONObject(responseStrBuilder.toString());

			System.out.println(jsonObject);

			return jsonObject;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public static JSONObject asdfPOST(String query) throws IOException {

		URL myURL = new URL(SQLAuth.URL);
		HttpURLConnection connection = (HttpURLConnection) myURL.openConnection();

		connection.setRequestMethod("POST");

		connection.setRequestProperty("Content-Type", "application/json; utf-8");
//		connection.setRequestProperty("Accept", "application/json");

		SQLAuth.addAuth(connection);

//		// post body creation
//		String jsonInputString = "{db:DB1, q:" + query + "}";
//		try (OutputStream os = connection.getOutputStream()) {
//			byte[] input = jsonInputString.getBytes("utf-8");
//			os.write(input, 0, input.length);
//		}

		connection.setDoOutput(true);

		byte[] postDataBytes = postDataBytes(query);
		connection.getOutputStream().write(postDataBytes);

		BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
		StringBuilder builder = new StringBuilder();
		for (String line = null; (line = reader.readLine()) != null;) {
			builder.append(line).append("\n");
		}
		reader.close();
		connection.disconnect();
		System.out.println("INSTAGRAM token returned: " + builder.toString());

//		try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"))) {
//			StringBuilder response = new StringBuilder();
//			String responseLine = null;
//			while ((responseLine = br.readLine()) != null) {
//				response.append(responseLine.trim());
//			}
//			System.out.println(response.toString());
//		}
//
//		connection.disconnect();

		return null;
	}

	private static byte[] postDataBytes(String query) throws UnsupportedEncodingException {
		HashMap<String, String> params = new HashMap<String, String>();
		params.put("db", "DB1");
		params.put("q", query);

		StringBuilder postData = new StringBuilder();
		for (Map.Entry<String, String> param : params.entrySet()) {
			if (postData.length() != 0) {
				postData.append('&');
			}
			postData.append(URLEncoder.encode(param.getKey(), "UTF-8"));
			postData.append('=');
			postData.append(URLEncoder.encode(String.valueOf(param.getValue()), "UTF-8"));
		}

		return postData.toString().getBytes("UTF-8");
	}
}
