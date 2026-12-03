package com.bwagih.soap.config;

public class SoapLoggingProperties {
    private boolean enabled = true;
    private boolean includeSensitiveData = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isIncludeSensitiveData() {
        return includeSensitiveData;
    }

    public void setIncludeSensitiveData(boolean includeSensitiveData) {
        this.includeSensitiveData = includeSensitiveData;
    }
}
