package com.bwagih.soap.utils;

import org.springframework.ws.transport.http.HttpUrlConnection;

import java.io.IOException;
import java.net.HttpURLConnection;

public class InspectableHttpUrlConnection extends HttpUrlConnection {
    public InspectableHttpUrlConnection(HttpURLConnection connection) {
        super(connection);
    }

    public int statusCode() throws IOException {
        return getResponseCode();
    }

    public String statusMessage() throws IOException {
        return getResponseMessage();
    }

    public java.util.Map<String, java.util.List<String>> requestHeaders() {
        return getConnection().getRequestProperties();
    }
}
