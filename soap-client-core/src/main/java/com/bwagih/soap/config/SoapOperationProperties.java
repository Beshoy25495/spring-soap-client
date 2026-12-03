package com.bwagih.soap.config;

public class SoapOperationProperties {
    private String soapAction;
    private SoapRootElementProperties rootElement;

    public String getSoapAction() {
        return soapAction;
    }

    public void setSoapAction(String soapAction) {
        this.soapAction = soapAction;
    }

    public SoapRootElementProperties getRootElement() {
        return rootElement;
    }

    public void setRootElement(SoapRootElementProperties rootElement) {
        this.rootElement = rootElement;
    }
}
