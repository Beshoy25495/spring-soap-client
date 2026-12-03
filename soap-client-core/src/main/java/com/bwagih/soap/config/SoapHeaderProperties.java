package com.bwagih.soap.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SoapHeaderProperties {
    private String name;
    private String namespace;
    private String prefix;
    private String value;
    private List<SoapHeaderProperties> children = new ArrayList<>();
    private Map<String, String> attributes = new LinkedHashMap<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public List<SoapHeaderProperties> getChildren() {
        return children;
    }

    public void setChildren(List<SoapHeaderProperties> children) {
        this.children = children == null ? new ArrayList<>() : children;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes == null ? new LinkedHashMap<>() : attributes;
    }
}
