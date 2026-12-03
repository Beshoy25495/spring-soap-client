package com.bwagih.soap.utils;

import org.springframework.ws.transport.WebServiceConnection;
import org.springframework.ws.transport.http.HttpTransportConstants;
import org.springframework.ws.transport.http.HttpUrlConnectionMessageSender;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;

public class InspectableHttpUrlConnectionMessageSender extends HttpUrlConnectionMessageSender {
    private SSLSocketFactory sslSocketFactory;
    private HostnameVerifier hostnameVerifier;

    public void setSslSocketFactory(SSLSocketFactory sslSocketFactory) {
        this.sslSocketFactory = sslSocketFactory;
    }

    public void setHostnameVerifier(HostnameVerifier hostnameVerifier) {
        this.hostnameVerifier = hostnameVerifier;
    }

    @Override
    public WebServiceConnection createConnection(URI uri) throws IOException {
        URL url = uri.toURL();
        URLConnection connection = url.openConnection();
        if (!(connection instanceof HttpURLConnection httpURLConnection)) {
            throw new IllegalStateException("URI [" + uri + "] is not an HTTP URL");
        }
        prepareConnection(httpURLConnection);
        if (httpURLConnection instanceof HttpsURLConnection httpsURLConnection) {
            if (sslSocketFactory != null) httpsURLConnection.setSSLSocketFactory(sslSocketFactory);
            if (hostnameVerifier != null) httpsURLConnection.setHostnameVerifier(hostnameVerifier);
        }
        return new InspectableHttpUrlConnection(httpURLConnection);
    }
}
