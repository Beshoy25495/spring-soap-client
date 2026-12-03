package com.bwagih.soap.example.contract;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "EchoResponse", namespace = "urn:example:echo")
@XmlAccessorType(XmlAccessType.FIELD)
public class EchoResponse {
    @XmlElement(name = "Message", namespace = "urn:example:echo")
    private String message;

    public EchoResponse() {
    }

    public String getMessage() {
        return message;
    }
}
