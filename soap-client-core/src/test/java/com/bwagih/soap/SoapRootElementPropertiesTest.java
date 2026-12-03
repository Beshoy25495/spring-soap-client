package com.bwagih.soap;

import com.bwagih.soap.config.SoapOperationProperties;
import com.bwagih.soap.config.SoapRootElementProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoapRootElementPropertiesTest {
    @Test
    void operationSupportsConfiguredRootElement() {
        SoapRootElementProperties root = new SoapRootElementProperties();
        root.setName("CreateCustomerRequest");
        root.setNamespace("https://example.test/customer/service");

        SoapOperationProperties operation = new SoapOperationProperties();
        operation.setRootElement(root);

        assertEquals("CreateCustomerRequest", operation.getRootElement().getName());
        assertEquals("https://example.test/customer/service", operation.getRootElement().getNamespace());
    }
}
