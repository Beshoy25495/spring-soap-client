package com.bwagih.soap.utils;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SoapXmlTemplateTest {
    private static final String ENVELOPE = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
              <soapenv:Header>
                <id><!-- soap-template:$randomUUID -->00000000-0000-0000-0000-000000000000</id>
                <time><!-- soap-template:$timestamp -->1970-01-01T00:00:00Z</time>
              </soapenv:Header>
              <soapenv:Body><mobile><!-- soap-template:mobile -->000000000000</mobile></soapenv:Body>
            </soapenv:Envelope>
            """;

    @Test
    void rendersBuiltInsAndEscapesVariablesIntoAValidEnvelope() {
        String xml = SoapXmlTemplate.render(ENVELOPE, Map.of("mobile", "1<&\"'"));

        assertTrue(xml.contains("<mobile>1&lt;&amp;&quot;&apos;</mobile>"));
        var document = SoapXmlTemplate.parseEnvelope(xml);
        assertEquals("Envelope", document.getDocumentElement().getLocalName());
        UUID.fromString(document.getElementsByTagName("id").item(0).getTextContent());
        Instant.parse(document.getElementsByTagName("time").item(0).getTextContent());
        assertTrue(!xml.contains("soap-template:"));
        assertTrue(!xml.contains("00000000-0000-0000-0000-000000000000"));
        assertTrue(!xml.contains("1970-01-01T00:00:00Z"));
    }

    @Test
    void rejectsMissingVariables() {
        assertThrows(IllegalArgumentException.class, () -> SoapXmlTemplate.render(ENVELOPE, Map.of()));
    }

    @Test
    void rejectsXmlThatIsNotASoapEnvelope() {
        assertThrows(IllegalArgumentException.class, () -> SoapXmlTemplate.parseEnvelope("<request/>"));
    }
}
