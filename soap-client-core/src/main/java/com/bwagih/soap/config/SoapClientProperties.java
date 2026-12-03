package com.bwagih.soap.config;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SoapClientProperties {
    private String endpoint;
    private List<String> packagesToScan = new ArrayList<>();
    private Duration connectionTimeout = Duration.ofSeconds(10);
    private Duration readTimeout = Duration.ofSeconds(30);
    private Map<String, SoapOperationProperties> operations = new LinkedHashMap<>();
    private List<SoapHeaderProperties> headers = new ArrayList<>();
    private Map<String, String> httpHeaders = new LinkedHashMap<>();
    private Map<String, String> cookies = new LinkedHashMap<>();
    private SoapAuthenticationProperties authentication = new SoapAuthenticationProperties();
    private SoapRetryProperties retry = new SoapRetryProperties();
    private SoapLoggingProperties logging = new SoapLoggingProperties();
    private SoapTlsProperties tls = new SoapTlsProperties();

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public List<String> getPackagesToScan() {
        return packagesToScan;
    }

    public void setPackagesToScan(List<String> packagesToScan) {
        this.packagesToScan = packagesToScan == null ? new ArrayList<>() : packagesToScan;
    }

    public Duration getConnectionTimeout() {
        return connectionTimeout;
    }

    public void setConnectionTimeout(Duration connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }

    public Map<String, SoapOperationProperties> getOperations() {
        return operations;
    }

    public void setOperations(Map<String, SoapOperationProperties> operations) {
        this.operations = operations == null ? new LinkedHashMap<>() : operations;
    }

    public List<SoapHeaderProperties> getHeaders() {
        return headers;
    }

    public void setHeaders(List<SoapHeaderProperties> headers) {
        this.headers = headers == null ? new ArrayList<>() : headers;
    }

    public Map<String, String> getHttpHeaders() {
        return httpHeaders;
    }

    public void setHttpHeaders(Map<String, String> httpHeaders) {
        this.httpHeaders = httpHeaders == null ? new LinkedHashMap<>() : httpHeaders;
    }

    public Map<String, String> getCookies() {
        return cookies;
    }

    public void setCookies(Map<String, String> cookies) {
        this.cookies = cookies == null ? new LinkedHashMap<>() : cookies;
    }

    public SoapAuthenticationProperties getAuthentication() {
        return authentication;
    }

    public void setAuthentication(SoapAuthenticationProperties authentication) {
        this.authentication = authentication == null ? new SoapAuthenticationProperties() : authentication;
    }

    public SoapRetryProperties getRetry() {
        return retry;
    }

    public void setRetry(SoapRetryProperties retry) {
        this.retry = retry == null ? new SoapRetryProperties() : retry;
    }

    public SoapLoggingProperties getLogging() {
        return logging;
    }

    public void setLogging(SoapLoggingProperties logging) {
        this.logging = logging == null ? new SoapLoggingProperties() : logging;
    }

    public SoapTlsProperties getTls() {
        return tls;
    }

    public void setTls(SoapTlsProperties tls) {
        this.tls = tls == null ? new SoapTlsProperties() : tls;
    }
}
