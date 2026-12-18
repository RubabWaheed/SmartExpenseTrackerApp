package com.student.smartexpense.network;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Downloads exchange rates (base PKR) from ExchangeRate-API. Call off the main thread. */
public final class RateClient {
    private static final String URL_PKR = "https://open.er-api.com/v6/latest/PKR";

    private RateClient() { }

    public static String fetch() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(URL_PKR).openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        try {
            int code = connection.getResponseCode();
            if (code != 200) throw new IOException("Server returned " + code);
            try (InputStream in = connection.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }
}
