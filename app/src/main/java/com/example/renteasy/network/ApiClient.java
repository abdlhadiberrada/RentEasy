
package com.example.renteasy.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiClient {

    private static final String BASE_URL =
            "http://192.168.100.8:3000/";

    public static String testConnection() {

        HttpURLConnection connection = null;

        try {
            URL url = new URL(BASE_URL + "test");

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            int code = connection.getResponseCode();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            code >= 400
                                    ? connection.getErrorStream()
                                    : connection.getInputStream()
                    )
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            return "Code HTTP : " + code +
                    " | Réponse : " + response;

        } catch (Exception e) {

            return "Erreur : " + e.toString();

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
