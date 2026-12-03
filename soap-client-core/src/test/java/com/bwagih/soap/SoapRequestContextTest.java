package com.bwagih.soap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoapRequestContextTest {
    @Test
    void supportsNestedSoapHeaderOverridesAndTransportValues() {
        SoapRequestContext context = SoapRequestContext.builder()
                .soapHeader("MsgHdr.MsgRqHdr.ConsumerId", "DYNAMIC")
                .header("X-Correlation-Id", "123")
                .cookie("SESSIONID", "abc")
                .bearerToken("token")
                .build();

        assertEquals("DYNAMIC", context.getSoapHeaderOverrides().get("MsgHdr.MsgRqHdr.ConsumerId"));
        assertEquals("123", context.getHttpHeaders().get("X-Correlation-Id"));
        assertEquals("abc", context.getCookies().get("SESSIONID"));
        assertEquals(SoapRequestContext.Authentication.Type.BEARER, context.getAuthentication().getType());
    }
}
