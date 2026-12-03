package com.bwagih.soap.example;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

@Hidden
@RestController
public class LocalSoapEchoController {
    private static final String SOAP_NAMESPACE = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String ECHO_NAMESPACE = "urn:example:echo";

    @PostMapping(path = "/mock/soap", consumes = MediaType.TEXT_XML_VALUE, produces = MediaType.TEXT_XML_VALUE)
    public String echo(@RequestBody String envelope) {
        String message = readMessage(envelope);
        return """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:echo="urn:example:echo">
                  <soapenv:Body><echo:EchoResponse><echo:Message>%s</echo:Message></echo:EchoResponse></soapenv:Body>
                </soapenv:Envelope>
                """.formatted(escapeXml(message));
    }

    private static String readMessage(String envelope) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(envelope)));
            Element root = document.getDocumentElement();
            if (!"Envelope".equals(root.getLocalName()) || !SOAP_NAMESPACE.equals(root.getNamespaceURI())) {
                throw new IllegalArgumentException("Expected a SOAP 1.1 envelope");
            }
            Element body = (Element) root.getElementsByTagNameNS(SOAP_NAMESPACE, "Body").item(0);
            Element request = body == null ? null : (Element) body.getElementsByTagNameNS(ECHO_NAMESPACE, "EchoRequest").item(0);
            Element value = request == null ? null : (Element) request.getElementsByTagNameNS(ECHO_NAMESPACE, "Message").item(0);
            if (value == null) {
                throw new IllegalArgumentException("Expected EchoRequest/Message");
            }
            return value.getTextContent();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid SOAP echo request", ex);
        }
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
