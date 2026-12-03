package com.bwagih.soap.config;

import java.time.Duration;

public class SoapRetryProperties {
    private boolean enabled = false;
    private int maxAttempts = 1;
    private Duration delay = Duration.ZERO;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public Duration getDelay() {
        return delay;
    }

    public void setDelay(Duration delay) {
        this.delay = delay == null ? Duration.ZERO : delay;
    }
}
