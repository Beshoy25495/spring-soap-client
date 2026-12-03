package com.bwagih.soap;

import com.bwagih.soap.config.SoapHeaderProperties;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SoapHeaderPropertiesTest {
    @Test
    void supportsNestedConfiguredHeaderTree() {
        SoapHeaderProperties root = new SoapHeaderProperties();
        root.setName("MsgHdr");
        root.setNamespace("urn:test");
        root.setPrefix("t");

        SoapHeaderProperties child = new SoapHeaderProperties();
        child.setName("RqUID");
        child.setValue("{uuid}");
        root.setChildren(List.of(child));

        assertEquals("MsgHdr", root.getName());
        assertEquals("urn:test", root.getNamespace());
        assertEquals("t", root.getPrefix());
        assertEquals("{uuid}", root.getChildren().getFirst().getValue());
    }
}
