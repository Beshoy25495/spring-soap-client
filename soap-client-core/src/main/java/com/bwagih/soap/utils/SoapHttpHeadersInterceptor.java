package com.bwagih.soap.utils;

import com.bwagih.soap.SoapRequestContext;
import com.bwagih.soap.config.SoapAuthenticationProperties;
import com.bwagih.soap.config.SoapClientProperties;
import org.springframework.ws.client.support.interceptor.ClientInterceptor;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.transport.HeadersAwareSenderWebServiceConnection;
import org.springframework.ws.transport.WebServiceConnection;
import org.springframework.ws.transport.context.TransportContextHolder;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

public class SoapHttpHeadersInterceptor implements ClientInterceptor {
    private final Map<String, String> configuredHeaders;
    private final Map<String, String> configuredCookies;
    private final SoapAuthenticationProperties configuredAuthentication;
    private final SoapRequestContext context;

    public SoapHttpHeadersInterceptor(SoapClientProperties properties, SoapRequestContext context) {
        this.configuredHeaders = properties.getHttpHeaders();
        this.configuredCookies = properties.getCookies();
        this.configuredAuthentication = properties.getAuthentication();
        this.context = context;
    }

    @Override
    public boolean handleRequest(MessageContext messageContext) {
        var transportContext = TransportContextHolder.getTransportContext();
        if (transportContext == null) return true;
        WebServiceConnection connection = transportContext.getConnection();
        if (!(connection instanceof HeadersAwareSenderWebServiceConnection headersConnection)) return true;
        try {
            Map<String, String> headers = new LinkedHashMap<>(configuredHeaders);
            if (context != null) headers.putAll(context.getHttpHeaders());

            Map<String, String> cookies = new LinkedHashMap<>(configuredCookies);
            if (context != null) cookies.putAll(context.getCookies());

            for (Map.Entry<String, String> entry : headers.entrySet()) {
                headersConnection.addRequestHeader(entry.getKey(), entry.getValue());
            }
            if (!cookies.isEmpty()) {
                String cookieHeader = cookies.entrySet().stream()
                        .map(entry -> entry.getKey() + "=" + entry.getValue())
                        .reduce((a, b) -> a + "; " + b)
                        .orElse("");
                headersConnection.addRequestHeader("Cookie", cookieHeader);
            }

            SoapRequestContext.Authentication runtimeAuth = context == null ? null : context.getAuthentication();
            if (runtimeAuth != null) {
                applyRuntimeAuthentication(headersConnection, runtimeAuth);
            } else {
                applyConfiguredAuthentication(headersConnection, configuredAuthentication);
            }
            return true;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to configure HTTP SOAP request headers", ex);
        }
    }

    private static void applyRuntimeAuthentication(HeadersAwareSenderWebServiceConnection connection, SoapRequestContext.Authentication auth) throws Exception {
        switch (auth.getType()) {
            case BASIC ->
                    connection.addRequestHeader("Authorization", "Basic " + Base64.getEncoder().encodeToString((auth.getUsername() + ":" + auth.getPassword()).getBytes(StandardCharsets.UTF_8)));
            case BEARER -> connection.addRequestHeader("Authorization", "Bearer " + auth.getToken());
            case API_KEY -> connection.addRequestHeader(auth.getHeaderName(), auth.getToken());
        }
    }

    private static void applyConfiguredAuthentication(HeadersAwareSenderWebServiceConnection connection, SoapAuthenticationProperties auth) throws Exception {
        if (auth == null || auth.getType() == SoapAuthenticationProperties.Type.NONE) return;
        switch (auth.getType()) {
            case BASIC ->
                    connection.addRequestHeader("Authorization", "Basic " + Base64.getEncoder().encodeToString((auth.getUsername() + ":" + auth.getPassword()).getBytes(StandardCharsets.UTF_8)));
            case BEARER -> connection.addRequestHeader("Authorization", "Bearer " + auth.getToken());
            case API_KEY -> connection.addRequestHeader(auth.getHeaderName(), auth.getToken());
            case NONE -> {
            }
        }
    }

    @Override
    public boolean handleResponse(MessageContext messageContext) {
        return true;
    }

    @Override
    public boolean handleFault(MessageContext messageContext) {
        return true;
    }

    @Override
    public void afterCompletion(MessageContext messageContext, Exception ex) {
    }
}
