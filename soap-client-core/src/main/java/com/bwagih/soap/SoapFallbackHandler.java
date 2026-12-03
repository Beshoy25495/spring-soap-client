package com.bwagih.soap;

@FunctionalInterface
public interface SoapFallbackHandler<RES> {
    RES fallback(String clientName, String operationName, int attempts, Exception lastException);
}
