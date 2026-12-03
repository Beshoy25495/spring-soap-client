package com.bwagih.soap;

import com.bwagih.soap.model.ServiceCommunicationModel;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceCommunicationModelTest {
    @Test
    void appliesSafeDefaultsFromDemoModel() {
        ServiceCommunicationModel<String> model = new ServiceCommunicationModel<>("http://localhost", List.of("com.example.generated"));

        assertEquals(Duration.ofSeconds(10), model.getConnectionTimeout());
        assertEquals(Duration.ofSeconds(30), model.getReadTimeout());
        assertEquals(Boolean.TRUE, model.getMarshallerProperties().get(jakarta.xml.bind.Marshaller.JAXB_FRAGMENT));
        assertEquals("UTF-8", model.getMarshallerProperties().get(jakarta.xml.bind.Marshaller.JAXB_ENCODING));
    }
}
