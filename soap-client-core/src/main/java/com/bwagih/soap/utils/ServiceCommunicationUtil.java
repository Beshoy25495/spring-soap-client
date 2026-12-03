package com.bwagih.soap.utils;

import com.bwagih.soap.SoapFallbackHandler;
import com.bwagih.soap.SoapRequestContext;
import com.bwagih.soap.config.SoapClientProperties;
import com.bwagih.soap.config.SoapOperationProperties;
import com.bwagih.soap.config.SoapProperties;
import com.bwagih.soap.config.SoapRootElementProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.bwagih.soap.model.ServiceCommunicationModel;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.client.support.interceptor.ClientInterceptor;
import org.springframework.ws.client.core.FaultMessageResolver;
import org.springframework.ws.soap.client.core.SoapActionCallback;
import org.springframework.ws.soap.SoapMessage;
import org.springframework.ws.soap.SoapVersion;
import org.springframework.ws.soap.saaj.SaajSoapMessageFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import javax.xml.namespace.QName;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ServiceCommunicationUtil {
    private static final Logger log = LoggerFactory.getLogger(ServiceCommunicationUtil.class);
    private static final ConcurrentMap<String, Jaxb2Marshaller> MARSHALLER_CACHE = new ConcurrentHashMap<>();

    private ServiceCommunicationUtil() {
    }

    public static <REQ, RES> RES externalCommunicationApi(
            SoapProperties properties,
            String clientName,
            String operationName,
            REQ request) {
        return externalCommunicationApi(properties, clientName, operationName, request, null, null);
    }

    public static <REQ, RES> RES externalCommunicationApi(
            SoapProperties properties,
            String clientName,
            String operationName,
            REQ request,
            SoapRequestContext requestContext) {
        return externalCommunicationApi(properties, clientName, operationName, request, requestContext, null);
    }

    public static <REQ, RES> RES externalCommunicationApi(
            SoapProperties properties,
            String clientName,
            String operationName,
            REQ request,
            SoapRequestContext requestContext,
            SoapFallbackHandler<RES> fallbackHandler) {

        SoapClientProperties client = requireClient(properties, clientName);
        SoapOperationProperties operation = requireOperation(client, clientName, operationName);

        ServiceCommunicationModel<REQ> model = new ServiceCommunicationModel<>(
                request,
                client.getEndpoint(),
                operation.getSoapAction(),
                client.getPackagesToScan());
        model.setClientName(clientName);
        model.setOperationName(operationName);
        model.setConnectionTimeout(defaultDuration(client.getConnectionTimeout(), Duration.ofSeconds(10)));
        model.setReadTimeout(defaultDuration(client.getReadTimeout(), Duration.ofSeconds(30)));
        model.setHeaders(client.getHeaders());
        model.setRootElement(operation.getRootElement());
        model.setHttpHeaders(client.getHttpHeaders());
        model.setCookies(client.getCookies());
        model.setAuthentication(client.getAuthentication());
        model.setRetry(client.getRetry());
        model.setLogging(client.getLogging());
        model.setTls(client.getTls());
        model.setRequestContext(requestContext);

        int maxAttempts = model.getRetry().isEnabled() ? Math.max(1, model.getRetry().getMaxAttempts()) : 1;
        Exception lastException = null;
        long totalStart = System.nanoTime();

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                model.setAttempt(attempt);
                RES response = externalCommunicationApiOnce(model);
                log.info("SOAP call completed client={} operation={} attemptsUsed={} totalElapsedMs={}",
                        clientName, operationName, attempt, elapsedMs(totalStart));
                return response;
            } catch (Exception ex) {
                lastException = ex;
                if (attempt == maxAttempts) break;
                log.warn("SOAP call failed client={} operation={} attempt={}/{}. Retrying after {} ms",
                        clientName, operationName, attempt, maxAttempts, model.getRetry().getDelay().toMillis(), ex);
                sleepBeforeRetry(model.getRetry().getDelay());
            }
        }

        if (fallbackHandler != null) {
            log.warn("SOAP fallback invoked client={} operation={} after {} attempt(s) totalElapsedMs={}",
                    clientName, operationName, maxAttempts, elapsedMs(totalStart), lastException);
            return fallbackHandler.fallback(clientName, operationName, maxAttempts, lastException);
        }
        throw propagate(lastException);
    }

    public static String externalCommunicationXmlApi(
            SoapProperties properties,
            String clientName,
            String operationName,
            String envelopeTemplate,
            Map<String, ?> variables,
            SoapRequestContext requestContext) {

        SoapClientProperties client = requireClient(properties, clientName);
        SoapOperationProperties operation = requireOperation(client, clientName, operationName);
        String xml = SoapXmlTemplate.render(envelopeTemplate, variables);
        Document envelope = SoapXmlTemplate.parseEnvelope(xml);

        ServiceCommunicationModel<String> model = new ServiceCommunicationModel<>(
                xml, client.getEndpoint(), operation.getSoapAction(), List.of());
        model.setClientName(clientName);
        model.setOperationName(operationName);
        model.setConnectionTimeout(defaultDuration(client.getConnectionTimeout(), Duration.ofSeconds(10)));
        model.setReadTimeout(defaultDuration(client.getReadTimeout(), Duration.ofSeconds(30)));
        model.setHttpHeaders(client.getHttpHeaders());
        model.setCookies(client.getCookies());
        model.setAuthentication(client.getAuthentication());
        model.setRetry(client.getRetry());
        model.setLogging(client.getLogging());
        model.setTls(client.getTls());
        model.setRequestContext(requestContext);

        int maxAttempts = model.getRetry().isEnabled() ? Math.max(1, model.getRetry().getMaxAttempts()) : 1;
        Exception lastException = null;
        long totalStart = System.nanoTime();
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                model.setAttempt(attempt);
                String response = externalCommunicationXmlApiOnce(model, envelope);
                log.info("SOAP XML call completed client={} operation={} attemptsUsed={} totalElapsedMs={}",
                        clientName, operationName, attempt, elapsedMs(totalStart));
                return response;
            } catch (Exception ex) {
                lastException = ex;
                if (attempt == maxAttempts) break;
                log.warn("SOAP XML call failed client={} operation={} attempt={}/{}. Retrying after {} ms",
                        clientName, operationName, attempt, maxAttempts, model.getRetry().getDelay().toMillis(), ex);
                sleepBeforeRetry(model.getRetry().getDelay());
            }
        }
        throw propagate(lastException);
    }

    public static <REQ, RES> RES externalCommunicationApi(ServiceCommunicationModel<REQ> communicationModel) {
        return externalCommunicationApiOnce(communicationModel);
    }

    private static <REQ, RES> RES externalCommunicationApiOnce(ServiceCommunicationModel<REQ> model) {
        WebServiceTemplate serviceTemplate = webServiceTemplate(model);
        Object request = prepareRequest(model.getRequest(), model.getRootElement());
        Object response = serviceTemplate.marshalSendAndReceive(
                model.getUri(),
                request,
                new SoapActionCallback(requireValue(model.getSoapAction(), "SOAPAction")));
        @SuppressWarnings("unchecked")
        RES returnObject = (RES) response;
        return returnObject;
    }

    private static String externalCommunicationXmlApiOnce(ServiceCommunicationModel<String> model, Document envelope) {
        WebServiceTemplate template = rawWebServiceTemplate(model, envelope);
        return template.sendAndReceive(
                model.getUri(),
                request -> {
                    if (!(request instanceof SoapMessage soapMessage)) {
                        throw new IllegalStateException("Configured message factory did not create a SOAP message");
                    }
                    soapMessage.setDocument(envelope);
                    soapMessage.setSoapAction(requireValue(model.getSoapAction(), "SOAPAction"));
                },
                response -> {
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    response.writeTo(output);
                    return output.toString(StandardCharsets.UTF_8);
                });
    }

    private static WebServiceTemplate rawWebServiceTemplate(ServiceCommunicationModel<?> model, Document envelope) {
        String namespace = envelope.getDocumentElement().getNamespaceURI();
        SaajSoapMessageFactory messageFactory = new SaajSoapMessageFactory();
        messageFactory.setSoapVersion(SoapXmlTemplate.SOAP_12_NAMESPACE.equals(namespace)
                ? SoapVersion.SOAP_12 : SoapVersion.SOAP_11);
        messageFactory.afterPropertiesSet();

        WebServiceTemplate template = new WebServiceTemplate(messageFactory);
        template.setMessageSender(createMessageSender(model));
        template.setFaultMessageResolver(faultMessageResolver());
        ClientInterceptor[] interceptors = {
                new SoapHttpHeadersInterceptor(toClientProperties(model), model.getRequestContext()),
                new SoapLoggingInterceptor(model.getClientName(), model.getOperationName(), model.getAttempt(), model.getLogging())
        };
        template.setInterceptors(interceptors);
        return template;
    }

    public static <REQ> WebServiceTemplate webServiceTemplate(ServiceCommunicationModel<REQ> model) {
        Jaxb2Marshaller marshaller = jaxb2Marshaller(model);
        WebServiceTemplate template = new WebServiceTemplate(marshaller);
        template.setUnmarshaller(marshaller);
        template.setMessageSender(createMessageSender(model));
        template.setFaultMessageResolver(faultMessageResolver());

        ClientInterceptor[] interceptors = {
                new SoapHeaderInterceptor(model.getHeaders(), model.getRequestContext()),
                new SoapHttpHeadersInterceptor(toClientProperties(model), model.getRequestContext()),
                new SoapLoggingInterceptor(model.getClientName(), model.getOperationName(), model.getAttempt(), model.getLogging())
        };
        template.setInterceptors(interceptors);
        return template;
    }

    public static <REQ> Jaxb2Marshaller jaxb2Marshaller(ServiceCommunicationModel<REQ> model) {
        String cacheKey = model.getClientName();
        if (cacheKey != null && !cacheKey.isBlank()) {
            return MARSHALLER_CACHE.computeIfAbsent(cacheKey, ignored -> createMarshaller(model));
        }
        return createMarshaller(model);
    }

    private static <REQ> Jaxb2Marshaller createMarshaller(ServiceCommunicationModel<REQ> model) {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        List<String> packages = model.getPackagesToScan();
        if (packages == null || packages.isEmpty())
            throw new IllegalArgumentException("At least one JAXB package must be configured");
        marshaller.setPackagesToScan(packages.toArray(String[]::new));
        marshaller.setMarshallerProperties(model.getMarshallerProperties());
        marshaller.setJaxbContextProperties(model.getJaxbContextProperties());
        marshaller.setUnmarshallerProperties(model.getUnmarshallerProperties());
        try {
            marshaller.afterPropertiesSet();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to initialize JAXB marshaller", ex);
        }
        return marshaller;
    }

    private static InspectableHttpUrlConnectionMessageSender createMessageSender(ServiceCommunicationModel<?> model) {
        InspectableHttpUrlConnectionMessageSender sender = new InspectableHttpUrlConnectionMessageSender();
        sender.setConnectionTimeout(model.getConnectionTimeout());
        sender.setReadTimeout(model.getReadTimeout());
        SoapTlsSupport.configure(sender, model.getTls());
        return sender;
    }

    private static FaultMessageResolver faultMessageResolver() {
        return new LoggingFaultMessageResolver();
    }

    private static SoapClientProperties toClientProperties(ServiceCommunicationModel<?> model) {
        SoapClientProperties properties = new SoapClientProperties();
        properties.setHttpHeaders(model.getHttpHeaders());
        properties.setCookies(model.getCookies());
        properties.setAuthentication(model.getAuthentication());
        return properties;
    }

    public static <RES> RES convertFromXmlToPojoClass(String data, Class<RES> instance) throws JAXBException {
        Unmarshaller unmarshaller = JAXBContext.newInstance(instance).createUnmarshaller();
        Object value = unmarshaller.unmarshal(new StringReader(data));
        if (value instanceof JAXBElement<?> element) return instance.cast(element.getValue());
        return instance.cast(value);
    }

    public static <RES> RES convertSoapEnvelopeToPojo(String envelopeXml, Class<RES> responseType) {
        Document document = SoapXmlTemplate.parseEnvelope(envelopeXml);
        String soapNamespace = document.getDocumentElement().getNamespaceURI();
        Node body = document.getElementsByTagNameNS(soapNamespace, "Body").item(0);
        if (body == null) {
            throw new IllegalArgumentException("SOAP response does not contain a Body element");
        }
        Node payload = body.getFirstChild();
        while (payload != null && payload.getNodeType() != Node.ELEMENT_NODE) {
            payload = payload.getNextSibling();
        }
        if (payload == null) {
            throw new IllegalArgumentException("SOAP response Body does not contain a payload");
        }
        try {
            Unmarshaller unmarshaller = JAXBContext.newInstance(responseType).createUnmarshaller();
            return unmarshaller.unmarshal(payload, responseType).getValue();
        } catch (JAXBException ex) {
            throw new IllegalArgumentException(
                    "Unable to convert SOAP response payload to " + responseType.getName(), ex);
        }
    }

    public static <REQ> String convertFromPojoClassToXml(REQ data, Class<REQ> instance) throws JAXBException {
        Marshaller marshaller = JAXBContext.newInstance(instance).createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true);
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.setProperty(Marshaller.JAXB_ENCODING, StandardCharsets.UTF_8.name());
        StringWriter writer = new StringWriter();
        marshaller.marshal(data, writer);
        return writer.toString();
    }

    public static void clearTemplateCache() {
        MARSHALLER_CACHE.clear();
    }

    private static Object prepareRequest(Object request, SoapRootElementProperties rootElement) {
        if (request == null || rootElement == null || hasXmlRootElement(request.getClass())) return request;
        String name = requireValue(rootElement.getName(), "operation.root-element.name");
        String namespace = requireValue(rootElement.getNamespace(), "operation.root-element.namespace");
        @SuppressWarnings("unchecked")
        Class<Object> declaredType = (Class<Object>) request.getClass();
        return new JAXBElement<>(new QName(namespace, name), declaredType, request);
    }

    private static boolean hasXmlRootElement(Class<?> type) {
        return type.isAnnotationPresent(jakarta.xml.bind.annotation.XmlRootElement.class);
    }

    private static SoapClientProperties requireClient(SoapProperties properties, String clientName) {
        if (properties == null) throw new IllegalArgumentException("SOAP properties are not configured");
        SoapClientProperties client = properties.getClients().get(clientName);
        if (client == null) throw new IllegalArgumentException("SOAP client '" + clientName + "' is not configured");
        return client;
    }

    private static SoapOperationProperties requireOperation(SoapClientProperties client, String clientName, String operationName) {
        SoapOperationProperties operation = client.getOperations().get(operationName);
        if (operation == null)
            throw new IllegalArgumentException("SOAP operation '" + operationName + "' is not configured for client '" + clientName + "'");
        return operation;
    }

    private static String requireValue(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " must be configured");
        return value;
    }

    private static Duration defaultDuration(Duration value, Duration fallback) {
        return value == null ? fallback : value;
    }

    private static long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000L;
    }

    private static void sleepBeforeRetry(Duration delay) {
        if (delay == null || delay.isZero() || delay.isNegative()) return;
        try {
            Thread.sleep(delay.toMillis());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("SOAP retry interrupted", ex);
        }
    }

    private static RuntimeException propagate(Exception exception) {
        if (exception instanceof RuntimeException runtimeException) return runtimeException;
        return new IllegalStateException("SOAP call failed", exception);
    }
}
