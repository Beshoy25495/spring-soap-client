package com.bwagih.soap.example;

import com.bwagih.soap.config.SoapProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EchoDemoIntegrationTest {
    @Autowired
    private Environment environment;

    @Autowired
    private SoapProperties properties;

    private RestClient client;

    @BeforeEach
    void setUp() {
        int port = environment.getRequiredProperty("local.server.port", Integer.class);
        properties.getClients().get("echo").setEndpoint("http://localhost:" + port + "/mock/soap");
        client = RestClient.create("http://localhost:" + port);
    }

    @Test
    void bothApisEchoThroughTheLocalSoapEndpoint() {
        EchoMessage input = new EchoMessage("Hello <SOAP> & friends");
        for (String path : new String[]{"/demo/jaxb", "/demo/xml"}) {
            EchoMessage output = client.post().uri(path).body(input).retrieve().body(EchoMessage.class);
            assertEquals(input, output);
        }
    }

    @Test
    void blankMessageIsRejected() {
        RestClientResponseException exception = assertThrows(RestClientResponseException.class,
                () -> client.post().uri("/demo/jaxb").body(new EchoMessage(" ")).retrieve().toBodilessEntity());
        assertEquals(400, exception.getStatusCode().value());
    }

    @Test
    void openApiDocumentsOnlyTheDemoRoutes() {
        String api = client.get().uri("/v3/api-docs").retrieve().body(String.class);
        assertTrue(api.contains("/demo/jaxb"));
        assertTrue(api.contains("/demo/xml"));
        assertFalse(api.contains("/mock/soap"));

        HttpStatusCode swaggerStatus = client.get().uri("/swagger-ui/index.html")
                .retrieve().toBodilessEntity().getStatusCode();
        assertEquals(200, swaggerStatus.value());
    }
}
