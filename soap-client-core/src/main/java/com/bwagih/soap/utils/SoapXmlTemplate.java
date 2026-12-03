package com.bwagih.soap.utils;

import org.w3c.dom.Document;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.xml.sax.InputSource;

final class SoapXmlTemplate {
    static final String SOAP_11_NAMESPACE = "http://schemas.xmlsoap.org/soap/envelope/";
    static final String SOAP_12_NAMESPACE = "http://www.w3.org/2003/05/soap-envelope";
    private static final Pattern DIRECTIVE = Pattern.compile(
            "<!--\\s*soap-template:\\s*([^\\s]+)\\s*-->\\s*([^<]*)");
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{\\s*([^{}]+?)\\s*}}");

    private SoapXmlTemplate() {
    }

    static String render(String template, Map<String, ?> variables) {
        if (template == null || template.isBlank()) {
            throw new IllegalArgumentException("SOAP XML template must not be blank");
        }
        Map<String, ?> values = variables == null ? Map.of() : variables;
        String randomUuid = UUID.randomUUID().toString();
        String timestamp = Instant.now().toString();

        String withDirectives = replaceMatches(
                template, DIRECTIVE, values, randomUuid, timestamp);
        return replaceMatches(
                withDirectives, PLACEHOLDER, values, randomUuid, timestamp);
    }

    private static String replaceMatches(String template, Pattern pattern, Map<String, ?> values,
                                         String randomUuid, String timestamp) {
        Matcher matcher = pattern.matcher(template);
        StringBuilder rendered = new StringBuilder();
        while (matcher.find()) {
            String name = matcher.group(1).trim();
            Object value = resolve(name, values, randomUuid, timestamp);
            if (value == null) {
                throw new IllegalArgumentException("No value supplied for SOAP XML template variable '" + name + "'");
            }
            matcher.appendReplacement(rendered, Matcher.quoteReplacement(escapeXml(value.toString())));
        }
        matcher.appendTail(rendered);
        return rendered.toString();
    }

    private static Object resolve(String name, Map<String, ?> values, String randomUuid, String timestamp) {
        return switch (name) {
            case "$randomUUID" -> randomUuid;
            case "$timestamp", "$isoTimestamp" -> timestamp;
            default -> values.get(name);
        };
    }

    static Document parseEnvelope(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            String localName = document.getDocumentElement().getLocalName();
            String namespace = document.getDocumentElement().getNamespaceURI();
            if (!"Envelope".equals(localName)
                    || (!SOAP_11_NAMESPACE.equals(namespace) && !SOAP_12_NAMESPACE.equals(namespace))) {
                throw new IllegalArgumentException("SOAP XML must contain a SOAP 1.1 or SOAP 1.2 Envelope root element");
            }
            return document;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid SOAP XML envelope", ex);
        }
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
