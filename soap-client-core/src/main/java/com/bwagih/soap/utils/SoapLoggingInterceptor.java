package com.bwagih.soap.utils;

import com.bwagih.soap.config.SoapLoggingProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.WebServiceMessage;
import org.springframework.ws.client.support.interceptor.ClientInterceptor;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.transport.HeadersAwareSenderWebServiceConnection;
import org.springframework.ws.transport.WebServiceConnection;
import org.springframework.ws.transport.context.TransportContextHolder;
import org.springframework.ws.soap.SoapMessage;

import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SoapLoggingInterceptor implements ClientInterceptor {
    private static final Logger log = LoggerFactory.getLogger(SoapLoggingInterceptor.class);
    private static final String START_TIME = SoapLoggingInterceptor.class.getName() + ".startTime";
    private final String clientName;
    private final String operationName;
    private final int attempt;
    private final SoapLoggingProperties properties;

    public SoapLoggingInterceptor(String clientName, String operationName, int attempt, SoapLoggingProperties properties) {
        this.clientName = clientName;
        this.operationName = operationName;
        this.attempt = attempt;
        this.properties = properties == null ? new SoapLoggingProperties() : properties;
    }

    @Override
    public boolean handleRequest(MessageContext context) {
        if (!properties.isEnabled()) return true;
        context.setProperty(START_TIME, System.nanoTime());
        log.info("SOAP REQUEST client={} operation={} attempt={} httpHeaders={} soapEnvelope={}", clientName, operationName, attempt,
                requestHeaders(), messageXml(context.getRequest(), properties.isIncludeSensitiveData()));
        return true;
    }

    @Override
    public boolean handleResponse(MessageContext context) {
        if (!properties.isEnabled()) return true;
        log.info("SOAP RESPONSE client={} operation={} attempt={} statusCode={} statusMessage={} responseHeaders={} elapsedMs={} soapEnvelope={}",
                clientName, operationName, attempt, statusCode(), statusMessage(), responseHeaders(), elapsedMs(context),
                messageXml(context.getResponse(), properties.isIncludeSensitiveData()));
        return true;
    }

    @Override
    public boolean handleFault(MessageContext context) {
        if (!properties.isEnabled()) return true;
        log.error("SOAP FAULT client={} operation={} attempt={} statusCode={} statusMessage={} responseHeaders={} elapsedMs={} soapEnvelope={}",
                clientName, operationName, attempt, statusCode(), statusMessage(), responseHeaders(), elapsedMs(context),
                messageXml(context.getResponse(), properties.isIncludeSensitiveData()));
        return true;
    }

    @Override
    public void afterCompletion(MessageContext context, Exception ex) {
        if (!properties.isEnabled() || ex == null) return;
        log.error("SOAP COMPLETION ERROR client={} operation={} attempt={} elapsedMs={} exception={}: {}", clientName, operationName, attempt,
                elapsedMs(context), ex.getClass().getName(), ex.getMessage(), ex);
    }

    private long elapsedMs(MessageContext context) {
        Object start = context.getProperty(START_TIME);
        return start instanceof Long value ? (System.nanoTime() - value) / 1_000_000L : -1L;
    }

    private String requestHeaders() {
        WebServiceConnection connection = currentConnection();
        if (connection instanceof InspectableHttpUrlConnection inspectable) {
            Map<String, List<String>> headers = inspectable.requestHeaders();
            return renderHeaders(headers);
        }
        return "{}";
    }

    private String responseHeaders() {
        WebServiceConnection connection = currentConnection();
        if (connection instanceof HeadersAwareSenderWebServiceConnection headers) {
            try {
                StringBuilder builder = new StringBuilder("{");
                Iterator<String> iterator = headers.getResponseHeaderNames();
                boolean first = true;
                while (iterator.hasNext()) {
                    String name = iterator.next();
                    if (!first) builder.append(", ");
                    first = false;
                    builder.append(name).append("=");
                    if (!properties.isIncludeSensitiveData() && isSensitive(name)) {
                        builder.append("[MASKED]");
                    } else {
                        List<String> values = new ArrayList<>();
                        Iterator<String> valuesIterator = headers.getResponseHeaders(name);
                        while (valuesIterator.hasNext()) values.add(valuesIterator.next());
                        builder.append(values);
                    }
                }
                return builder.append("}").toString();
            } catch (Exception ex) {
                return "{unavailable=" + ex.getMessage() + "}";
            }
        }
        return "{}";
    }

    private String renderHeaders(Map<String, List<String>> headers) {
        StringBuilder builder = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (!first) builder.append(", ");
            first = false;
            builder.append(entry.getKey()).append("=");
            if (!properties.isIncludeSensitiveData() && isSensitive(entry.getKey())) builder.append("[MASKED]");
            else builder.append(entry.getValue());
        }
        return builder.append("}").toString();
    }

    private WebServiceConnection currentConnection() {
        var transport = TransportContextHolder.getTransportContext();
        return transport == null ? null : transport.getConnection();
    }

    private String statusCode() {
        try {
            WebServiceConnection connection = currentConnection();
            return connection instanceof InspectableHttpUrlConnection inspectable ? String.valueOf(inspectable.statusCode()) : "n/a";
        } catch (Exception ex) {
            return "unavailable";
        }
    }

    private String statusMessage() {
        try {
            WebServiceConnection connection = currentConnection();
            return connection instanceof InspectableHttpUrlConnection inspectable ? String.valueOf(inspectable.statusMessage()) : "n/a";
        } catch (Exception ex) {
            return "unavailable";
        }
    }

    private static boolean isSensitive(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.equals("authorization") || lower.equals("cookie") || lower.equals("set-cookie") || lower.contains("token") || lower.contains("password");
    }

    private static String messageXml(WebServiceMessage message, boolean includeSensitiveData) {
        if (message == null) return "null";
        try {
            StringWriter writer = new StringWriter();
            if (!(message instanceof SoapMessage soapMessage)) return message.toString();
            TransformerFactory.newInstance().newTransformer().transform(soapMessage.getEnvelope().getSource(), new StreamResult(writer));
            String xml = writer.toString();
            return includeSensitiveData ? xml : maskXml(xml);
        } catch (Exception ex) {
            return "<unable to render SOAP message: " + ex.getMessage() + ">";
        }
    }

    private static String maskXml(String xml) {
        return xml.replaceAll("(?i)(<[^>]*(?:password|token|authorization|cookie)[^>]*>)(.*?)(</[^>]+>)", "$1[MASKED]$3");
    }
}
