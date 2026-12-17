package com.payloadqrforge;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PayloadBuilderTest {

    private final PayloadBuilder builder = new PayloadBuilder();

    @Test
    void shouldBuildValidWifiPayloadWithEscaping() {
        String result = builder.buildWifiPayload("Ev;Ag", "Pass:123", "WPA", false);
        assertEquals("WIFI:T:WPA;S:Ev\\;Ag;P:Pass\\:123;H:false;;", result);
    }

    @Test
    void shouldRejectPasswordWhenAuthIsNoPass() {
        assertThrows(IllegalArgumentException.class,
                () -> builder.buildWifiPayload("Misafir", "123456", "nopass", false));
    }

    @Test
    void shouldBuildValidVCardPayload() {
        String vcard = builder.buildVCardPayload("Deniz", "Kaya", "+905551112233", "deniz@example.com", "Lab");
        assertTrue(vcard.contains("BEGIN:VCARD"));
        assertTrue(vcard.contains("FN:Deniz Kaya"));
        assertTrue(vcard.contains("TEL;TYPE=CELL:+905551112233"));
        assertTrue(vcard.contains("END:VCARD"));
    }

    @Test
    void shouldValidateHttpsUrl() {
        assertEquals("https://github.com", builder.buildUrlPayload("https://github.com"));
        assertThrows(IllegalArgumentException.class, () -> builder.buildUrlPayload("ftp://example.com"));
        assertThrows(IllegalArgumentException.class, () -> builder.buildUrlPayload("https://example.com/bad space"));
    }
}
