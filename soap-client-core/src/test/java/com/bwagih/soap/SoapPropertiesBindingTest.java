package com.bwagih.soap;

import com.bwagih.soap.config.SoapProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoapPropertiesBindingTest {
    @Test
    void bindsNamedClientsUsingThePublicPrefix() {
        Binder binder = new Binder(new MapConfigurationPropertySource(Map.of(
                "soap.client.clients.customer.endpoint", "https://example.test/customer")));

        SoapProperties properties = binder.bind("soap.client", SoapProperties.class).get();

        assertEquals("https://example.test/customer", properties.getClients().get("customer").getEndpoint());
    }
}
