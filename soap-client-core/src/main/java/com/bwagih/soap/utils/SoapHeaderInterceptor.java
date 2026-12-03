package com.bwagih.soap.utils;

import com.bwagih.soap.SoapRequestContext;
import com.bwagih.soap.config.SoapHeaderProperties;
import org.springframework.ws.client.support.interceptor.ClientInterceptor;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.soap.SoapHeader;
import org.springframework.ws.soap.SoapMessage;

import javax.xml.transform.Result;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SoapHeaderInterceptor implements ClientInterceptor {
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final List<SoapHeaderProperties> headers;
    private final Map<String, String> overrides;

    public SoapHeaderInterceptor(List<SoapHeaderProperties> headers, SoapRequestContext context) {
        this.headers = headers == null ? List.of() : List.copyOf(headers);
        this.overrides = context == null ? Map.of() : context.getSoapHeaderOverrides();
    }

    @Override
    public boolean handleRequest(MessageContext messageContext) {
        if (headers.isEmpty()) return true;
        try {
            SoapMessage soapMessage = (SoapMessage) messageContext.getRequest();
            SoapHeader soapHeader = soapMessage.getSoapHeader();
            for (SoapHeaderProperties header : headers) {
                validateNode(header, true);
                Document document = newDocument();
                Element root = appendNode(document, null, header, header.getName());
                appendToSoapHeader(root, soapHeader.getResult());
            }
            return true;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to build configured SOAP header", ex);
        }
    }

    private static void appendToSoapHeader(Element root, Result result) throws Exception {
        TransformerFactory.newInstance().newTransformer().transform(new DOMSource(root), result);
    }

    private Element appendNode(Document document, Element parent, SoapHeaderProperties node, String path) {
        String namespace = blankToNull(node.getNamespace());
        String prefix = blankToNull(node.getPrefix());
        String qualifiedName = prefix == null ? node.getName() : prefix + ":" + node.getName();
        Element element = namespace == null
                ? document.createElement(qualifiedName)
                : document.createElementNS(namespace, qualifiedName);
        if (prefix != null && namespace != null) {
            element.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:" + prefix, namespace);
        }
        for (Map.Entry<String, String> attribute : node.getAttributes().entrySet()) {
            element.setAttribute(attribute.getKey(), render(attribute.getValue()));
        }
        if (parent != null) parent.appendChild(element);
        else document.appendChild(element);

        String effectiveValue = overrides.containsKey(path) ? overrides.get(path) : node.getValue();
        if (effectiveValue != null && !node.getChildren().isEmpty()) {
            throw new IllegalArgumentException("SOAP header node '" + path + "' cannot have both value and children");
        }
        if (effectiveValue != null) element.setTextContent(render(effectiveValue));
        for (SoapHeaderProperties child : node.getChildren()) {
            validateNode(child, false);
            appendNode(document, element, child, path + "." + child.getName());
        }
        return element;
    }

    private static void validateNode(SoapHeaderProperties node, boolean root) {
        if (node == null || node.getName() == null || node.getName().isBlank())
            throw new IllegalArgumentException("SOAP header name is required");
        if (root && (node.getNamespace() == null || node.getNamespace().isBlank()))
            throw new IllegalArgumentException("SOAP header root namespace is required for '" + node.getName() + "'");
        if (node.getPrefix() != null && !node.getPrefix().isBlank() && (node.getNamespace() == null || node.getNamespace().isBlank()))
            throw new IllegalArgumentException("SOAP header prefix requires a namespace for '" + node.getName() + "'");
    }

    private static Document newDocument() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        return factory.newDocumentBuilder().newDocument();
    }

    private static String render(String value) {
        if (value == null) return null;
        return value.replace("{uuid}", UUID.randomUUID().toString()).replace("{timestamp}", LocalDateTime.now().format(TIMESTAMP_FORMAT));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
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
