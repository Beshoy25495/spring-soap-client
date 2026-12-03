package com.bwagih.soap.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "soap.client")
public class SoapProperties {
    private Map<String, SoapClientProperties> clients = new LinkedHashMap<>();

    public Map<String, SoapClientProperties> getClients() {
        return clients;
    }

    public void setClients(Map<String, SoapClientProperties> clients) {
        this.clients = clients == null ? new LinkedHashMap<>() : clients;
    }
}
