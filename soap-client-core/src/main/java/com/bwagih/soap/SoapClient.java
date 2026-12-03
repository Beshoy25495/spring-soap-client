package com.bwagih.soap;

import com.bwagih.soap.config.SoapProperties;
import com.bwagih.soap.utils.ServiceCommunicationUtil;
import jakarta.xml.bind.JAXBElement;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class SoapClient {
    private final SoapProperties properties;

    public SoapClient(SoapProperties properties) {
        this.properties = properties;
    }

    public <REQ, RES> RES call(String clientName, String operationName, REQ request) {
        return ServiceCommunicationUtil.externalCommunicationApi(properties, clientName, operationName, request);
    }

    public <REQ, RES> RES call(String clientName, String operationName, REQ request, SoapRequestContext context) {
        return ServiceCommunicationUtil.externalCommunicationApi(properties, clientName, operationName, request, context);
    }

    public <REQ, RES> RES call(String clientName, String operationName, REQ request,
                               SoapRequestContext context, SoapFallbackHandler<RES> fallbackHandler) {
        return ServiceCommunicationUtil.externalCommunicationApi(properties, clientName, operationName, request, context, fallbackHandler);
    }

    public <REQ, RES> RES call(String clientName, String operationName, REQ request, Class<RES> responseType) {
        Object response = ServiceCommunicationUtil.externalCommunicationApi(properties, clientName, operationName, request);
        return castResponse(response, responseType);
    }

    public <REQ, RES> RES call(String clientName, String operationName, REQ request,
                               Class<RES> responseType, SoapRequestContext context) {
        Object response = ServiceCommunicationUtil.externalCommunicationApi(properties, clientName, operationName, request, context);
        return castResponse(response, responseType);
    }

    public <REQ, RES> RES call(String clientName, String operationName, REQ request,
                               Class<RES> responseType, SoapRequestContext context,
                               SoapFallbackHandler<RES> fallbackHandler) {
        RES response = ServiceCommunicationUtil.externalCommunicationApi(properties, clientName, operationName, request, context, fallbackHandler);
        return castResponse(response, responseType);
    }

    public String callXml(String clientName, String operationName, String envelopeTemplate,
                          Map<String, ?> variables) {
        return ServiceCommunicationUtil.externalCommunicationXmlApi(
                properties, clientName, operationName, envelopeTemplate, variables, null);
    }

    public String callXml(String clientName, String operationName, String envelopeTemplate,
                          Map<String, ?> variables, SoapRequestContext context) {
        return ServiceCommunicationUtil.externalCommunicationXmlApi(
                properties, clientName, operationName, envelopeTemplate, variables, context);
    }

    public <RES> RES callXml(String clientName, String operationName, String envelopeTemplate,
                             Map<String, ?> variables, Class<RES> responseType) {
        String response = callXml(clientName, operationName, envelopeTemplate, variables);
        return ServiceCommunicationUtil.convertSoapEnvelopeToPojo(response, responseType);
    }

    public <RES> RES callXml(String clientName, String operationName, String envelopeTemplate,
                             Map<String, ?> variables, Class<RES> responseType, SoapRequestContext context) {
        String response = callXml(clientName, operationName, envelopeTemplate, variables, context);
        return ServiceCommunicationUtil.convertSoapEnvelopeToPojo(response, responseType);
    }

    public String callXmlResource(String clientName, String operationName, String resourceLocation,
                                  Map<String, ?> variables) {
        return callXml(clientName, operationName, readResource(resourceLocation), variables);
    }

    public String callXmlResource(String clientName, String operationName, String resourceLocation,
                                  Map<String, ?> variables, SoapRequestContext context) {
        return callXml(clientName, operationName, readResource(resourceLocation), variables, context);
    }

    public <RES> RES callXmlResource(String clientName, String operationName, String resourceLocation,
                                     Map<String, ?> variables, Class<RES> responseType) {
        return callXml(clientName, operationName, readResource(resourceLocation), variables, responseType);
    }

    public <RES> RES callXmlResource(String clientName, String operationName, String resourceLocation,
                                     Map<String, ?> variables, Class<RES> responseType,
                                     SoapRequestContext context) {
        return callXml(clientName, operationName, readResource(resourceLocation), variables, responseType, context);
    }

    private static String readResource(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("SOAP XML resource location must not be blank");
        }
        Resource resource = new DefaultResourceLoader().getResource(location);
        try (var input = resource.getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalArgumentException("Unable to read SOAP XML resource '" + location + "'", ex);
        }
    }

    private static <RES> RES castResponse(Object response, Class<RES> responseType) {
        Object value = response instanceof JAXBElement<?> element ? element.getValue() : response;
        if (!responseType.isInstance(value)) {
            throw new IllegalStateException("Unexpected SOAP response type. Expected "
                    + responseType.getName() + " but received "
                    + (value == null ? "null" : value.getClass().getName()));
        }
        return responseType.cast(value);
    }
}
