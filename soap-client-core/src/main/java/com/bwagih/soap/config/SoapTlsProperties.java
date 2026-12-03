package com.bwagih.soap.config;

public class SoapTlsProperties {
    private String trustStore;
    private String trustStorePassword;
    private String trustStoreType = "PKCS12";
    private boolean insecureSkipVerification;

    public String getTrustStore() {
        return trustStore;
    }

    public void setTrustStore(String trustStore) {
        this.trustStore = trustStore;
    }

    public String getTrustStorePassword() {
        return trustStorePassword;
    }

    public void setTrustStorePassword(String trustStorePassword) {
        this.trustStorePassword = trustStorePassword;
    }

    public String getTrustStoreType() {
        return trustStoreType;
    }

    public void setTrustStoreType(String trustStoreType) {
        this.trustStoreType = trustStoreType;
    }

    public boolean isInsecureSkipVerification() {
        return insecureSkipVerification;
    }

    public void setInsecureSkipVerification(boolean insecureSkipVerification) {
        this.insecureSkipVerification = insecureSkipVerification;
    }
}
