package com.bwagih.soap.example;

import com.bwagih.soap.SoapClient;
import com.bwagih.soap.example.contract.EchoRequest;
import com.bwagih.soap.example.contract.EchoResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/demo")
public class EchoDemoController {
    private final SoapClient soapClient;

    public EchoDemoController(SoapClient soapClient) {
        this.soapClient = soapClient;
    }

    @Operation(summary = "Echo through the typed JAXB API")
    @PostMapping(path = "/jaxb", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public EchoMessage jaxb(@RequestBody EchoMessage input) {
        String message = requireMessage(input);
        EchoResponse response = soapClient.call("echo", "echo", new EchoRequest(message), EchoResponse.class);
        return new EchoMessage(response.getMessage());
    }

    @Operation(summary = "Echo through the SOAP XML-template API")
    @PostMapping(path = "/xml", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public EchoMessage xml(@RequestBody EchoMessage input) {
        String message = requireMessage(input);
        EchoResponse response = soapClient.callXmlResource("echo", "echo", "classpath:soap/echo-request.xml",
                Map.of("message", message), EchoResponse.class);
        return new EchoMessage(response.getMessage());
    }

    private static String requireMessage(EchoMessage input) {
        if (input == null || input.message() == null || input.message().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message must not be blank");
        }
        return input.message();
    }
}
