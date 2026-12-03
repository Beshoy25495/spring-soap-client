package com.bwagih.soap.utils;

import com.bwagih.soap.config.SoapTlsProperties;
import org.springframework.util.ResourceUtils;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;

final class SoapTlsSupport {
    private SoapTlsSupport() {
    }

    static void configure(InspectableHttpUrlConnectionMessageSender sender, SoapTlsProperties properties) {
        if (properties == null) return;
        boolean hasTrustStore = properties.getTrustStore() != null && !properties.getTrustStore().isBlank();
        if (hasTrustStore && properties.isInsecureSkipVerification()) {
            throw new IllegalArgumentException("Configure either tls.trust-store or tls.insecure-skip-verification, not both");
        }
        try {
            if (properties.isInsecureSkipVerification()) {
                sender.setSslSocketFactory(insecureContext().getSocketFactory());
                sender.setHostnameVerifier((hostname, session) -> true);
            } else if (hasTrustStore) {
                sender.setSslSocketFactory(trustStoreContext(properties).getSocketFactory());
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to configure SOAP TLS trust", ex);
        }
    }

    private static SSLContext trustStoreContext(SoapTlsProperties properties) throws Exception {
        String type = properties.getTrustStoreType();
        if (type == null || type.isBlank()) type = "PKCS12";
        char[] password = properties.getTrustStorePassword() == null
                ? new char[0] : properties.getTrustStorePassword().toCharArray();
        KeyStore trustStore = KeyStore.getInstance(type);
        try (InputStream input = ResourceUtils.getURL(properties.getTrustStore()).openStream()) {
            trustStore.load(input, password);
        }
        TrustManagerFactory factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        factory.init(trustStore);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, factory.getTrustManagers(), new SecureRandom());
        return context;
    }

    private static SSLContext insecureContext() throws Exception {
        TrustManager[] trustAll = {new X509TrustManager() {
            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }

            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) {
            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) {
            }
        }};
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, trustAll, new SecureRandom());
        return context;
    }
}
