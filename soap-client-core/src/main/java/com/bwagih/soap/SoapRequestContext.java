package com.bwagih.soap;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SoapRequestContext {
    private final Map<String, String> soapHeaderOverrides;
    private final Map<String, String> httpHeaders;
    private final Map<String, String> cookies;
    private final Authentication authentication;

    private SoapRequestContext(Builder builder) {
        this.soapHeaderOverrides = Map.copyOf(builder.soapHeaderOverrides);
        this.httpHeaders = Map.copyOf(builder.httpHeaders);
        this.cookies = Map.copyOf(builder.cookies);
        this.authentication = builder.authentication;
    }

    public Map<String, String> getSoapHeaderOverrides() {
        return soapHeaderOverrides;
    }

    public Map<String, String> getHttpHeaders() {
        return httpHeaders;
    }

    public Map<String, String> getCookies() {
        return cookies;
    }

    public Authentication getAuthentication() {
        return authentication;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final Map<String, String> soapHeaderOverrides = new LinkedHashMap<>();
        private final Map<String, String> httpHeaders = new LinkedHashMap<>();
        private final Map<String, String> cookies = new LinkedHashMap<>();
        private Authentication authentication;

        public Builder soapHeader(String path, String value) {
            soapHeaderOverrides.put(require(path, "SOAP header path"), value);
            return this;
        }

        public Builder header(String name, String value) {
            httpHeaders.put(require(name, "HTTP header name"), value);
            return this;
        }

        public Builder cookie(String name, String value) {
            cookies.put(require(name, "Cookie name"), value);
            return this;
        }

        public Builder bearerToken(String token) {
            authentication = Authentication.bearer(token);
            return this;
        }

        public Builder basicAuth(String username, String password) {
            authentication = Authentication.basic(username, password);
            return this;
        }

        public Builder apiKey(String headerName, String token) {
            authentication = Authentication.apiKey(headerName, token);
            return this;
        }

        public SoapRequestContext build() {
            return new SoapRequestContext(this);
        }

        private static String require(String value, String name) {
            if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
            return value;
        }
    }

    public static final class Authentication {
        public enum Type {BASIC, BEARER, API_KEY}

        private final Type type;
        private final String username;
        private final String password;
        private final String headerName;
        private final String token;

        private Authentication(Type type, String username, String password, String headerName, String token) {
            this.type = type;
            this.username = username;
            this.password = password;
            this.headerName = headerName;
            this.token = token;
        }

        public static Authentication basic(String username, String password) {
            return new Authentication(Type.BASIC, username, password, null, null);
        }

        public static Authentication bearer(String token) {
            return new Authentication(Type.BEARER, null, null, "Authorization", token);
        }

        public static Authentication apiKey(String headerName, String token) {
            return new Authentication(Type.API_KEY, null, null, headerName, token);
        }

        public Type getType() {
            return type;
        }

        public String getUsername() {
            return username;
        }

        public String getPassword() {
            return password;
        }

        public String getHeaderName() {
            return headerName;
        }

        public String getToken() {
            return token;
        }
    }
}
