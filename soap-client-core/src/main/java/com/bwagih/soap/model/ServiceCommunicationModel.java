package com.bwagih.soap.model;

import com.bwagih.soap.config.SoapHeaderProperties;
import com.bwagih.soap.config.SoapRootElementProperties;
import com.bwagih.soap.config.SoapAuthenticationProperties;
import com.bwagih.soap.config.SoapRetryProperties;
import com.bwagih.soap.config.SoapLoggingProperties;
import com.bwagih.soap.config.SoapTlsProperties;
import com.bwagih.soap.SoapRequestContext;
import org.springframework.lang.Nullable;

import jakarta.xml.bind.Marshaller;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generic SOAP communication model based on the proven soapWSDemo consumer model.
 * Configuration-specific values are supplied by the consuming application's properties.
 */
public class ServiceCommunicationModel<REQ> {
    private REQ request;
    @Nullable
    private String uri;
    private String soapAction;
    private SoapRootElementProperties rootElement;
    @Nullable
    private List<String> packagesToScan;
    private Duration connectionTimeout = Duration.ofSeconds(10);
    private Duration readTimeout = Duration.ofSeconds(30);
    private Map<String, Object> jaxbContextProperties = new HashMap<>();
    private Map<String, Object> marshallerProperties = new HashMap<>();
    private Map<String, Object> unmarshallerProperties = new HashMap<>();
    private List<SoapHeaderProperties> headers = new ArrayList<>();
    private String clientName;
    private String operationName;
    private int attempt = 1;
    private Map<String, String> httpHeaders = new HashMap<>();
    private Map<String, String> cookies = new HashMap<>();
    private SoapAuthenticationProperties authentication = new SoapAuthenticationProperties();
    private SoapRetryProperties retry = new SoapRetryProperties();
    private SoapLoggingProperties logging = new SoapLoggingProperties();
    private SoapTlsProperties tls = new SoapTlsProperties();
    private SoapRequestContext requestContext;

    public ServiceCommunicationModel(@Nullable String uri, @Nullable List<String> packagesToScan) {
        this.uri = uri;
        this.packagesToScan = packagesToScan;
        this.marshallerProperties.putAll(getDefaultMarshallerProperties());
    }

    public ServiceCommunicationModel(REQ request,
                                     @Nullable String uri,
                                     String soapAction,
                                     @Nullable List<String> packagesToScan) {
        this(uri, packagesToScan);
        this.request = request;
        this.soapAction = soapAction;
    }

    private Map<String, ?> getDefaultMarshallerProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put(Marshaller.JAXB_FRAGMENT, true);
        properties.put(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        properties.put(Marshaller.JAXB_ENCODING, "UTF-8");
        return properties;
    }

    public REQ getRequest() {
        return request;
    }

    public void setRequest(REQ request) {
        this.request = request;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getSoapAction() {
        return soapAction;
    }

    public void setSoapAction(String soapAction) {
        this.soapAction = soapAction;
    }

    public List<String> getPackagesToScan() {
        return packagesToScan;
    }

    public void setPackagesToScan(List<String> packagesToScan) {
        this.packagesToScan = packagesToScan;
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

    public Map<String, Object> getJaxbContextProperties() {
        return jaxbContextProperties;
    }

    public void setJaxbContextProperties(Map<String, Object> properties) {
        this.jaxbContextProperties = properties;
    }

    public Map<String, Object> getMarshallerProperties() {
        return marshallerProperties;
    }

    public void setMarshallerProperties(Map<String, Object> properties) {
        this.marshallerProperties = properties;
    }

    public Map<String, Object> getUnmarshallerProperties() {
        return unmarshallerProperties;
    }

    public void setUnmarshallerProperties(Map<String, Object> properties) {
        this.unmarshallerProperties = properties;
    }

    public List<SoapHeaderProperties> getHeaders() {
        return headers;
    }

    public void setHeaders(List<SoapHeaderProperties> headers) {
        this.headers = headers == null ? new ArrayList<>() : headers;
    }

    public SoapRootElementProperties getRootElement() {
        return rootElement;
    }

    public void setRootElement(SoapRootElementProperties rootElement) {
        this.rootElement = rootElement;
    }

    public String getClientName() {
        return clientName;
    }

    public String getOperationName() {
        return operationName;
    }

    public int getAttempt() {
        return attempt;
    }

    public void setAttempt(int attempt) {
        this.attempt = attempt;
    }

    public void setOperationName(String operationName) {
        this.operationName = operationName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Map<String, String> getHttpHeaders() {
        return httpHeaders;
    }

    public void setHttpHeaders(Map<String, String> httpHeaders) {
        this.httpHeaders = httpHeaders == null ? new HashMap<>() : httpHeaders;
    }

    public Map<String, String> getCookies() {
        return cookies;
    }

    public void setCookies(Map<String, String> cookies) {
        this.cookies = cookies == null ? new HashMap<>() : cookies;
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

    public SoapRequestContext getRequestContext() {
        return requestContext;
    }

    public void setRequestContext(SoapRequestContext requestContext) {
        this.requestContext = requestContext;
    }
}
