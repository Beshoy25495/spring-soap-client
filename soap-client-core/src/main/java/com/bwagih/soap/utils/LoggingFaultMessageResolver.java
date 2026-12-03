package com.bwagih.soap.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.WebServiceMessage;
import org.springframework.ws.client.core.FaultMessageResolver;
import org.springframework.ws.soap.SoapMessage;
import org.springframework.ws.soap.client.core.SoapFaultMessageResolver;

import java.io.IOException;

public class LoggingFaultMessageResolver implements FaultMessageResolver {
    private static final Logger log = LoggerFactory.getLogger(LoggingFaultMessageResolver.class);
    private final SoapFaultMessageResolver delegate = new SoapFaultMessageResolver();

    @Override
    public void resolveFault(WebServiceMessage message) throws IOException {
        if (message instanceof SoapMessage soapMessage && soapMessage.hasFault()) {
            log.error("SOAP Fault resolver invoked faultCode={} faultReason={}", soapMessage.getFaultCode(), soapMessage.getFaultReason());
        }
        delegate.resolveFault(message);
    }
}
