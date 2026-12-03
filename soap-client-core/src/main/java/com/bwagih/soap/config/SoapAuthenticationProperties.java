package com.bwagih.soap.config;

public class SoapAuthenticationProperties {
    public enum Type {NONE, BASIC, BEARER, API_KEY}

    private Type type = Type.NONE;
    private String username;
    private String password;
    private String token;
    private String headerName = "Authorization";

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type == null ? Type.NONE : type;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getHeaderName() {
        return headerName;
    }

    public void setHeaderName(String headerName) {
        this.headerName = headerName;
    }
}
