package com.payloadqrforge;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Set;

public class PayloadBuilder {

    private static final Set<String> ALLOWED_WIFI_AUTH = Set.of("WPA", "WEP", "nopass");

    public String buildWifiPayload(String ssid, String password, String authType, boolean hidden) {
        if (ssid == null || ssid.isBlank()) {
            throw new IllegalArgumentException("Wi-Fi ag adi (SSID) bos olamaz.");
        }
        String normalizedAuth = (authType == null || authType.isBlank()) ? "WPA" : authType.trim();
        if (!ALLOWED_WIFI_AUTH.contains(normalizedAuth)) {
            throw new IllegalArgumentException("Gecersiz guvenlik turu: " + authType + " (WPA, WEP veya nopass kullanin)");
        }
        if ("nopass".equals(normalizedAuth) && password != null && !password.isEmpty()) {
            throw new IllegalArgumentException("nopass secildiginde sifre girilmemelidir.");
        }
        String safeSsid = escapeWifi(ssid.trim());
        String safePassword = password == null ? "" : escapeWifi(password);

        return "WIFI:T:" + normalizedAuth
                + ";S:" + safeSsid
                + ";P:" + safePassword
                + ";H:" + hidden + ";;";
    }

    public String buildVCardPayload(String firstName, String lastName, String phone, String email, String organization) {
        if ((firstName == null || firstName.isBlank()) && (lastName == null || lastName.isBlank())) {
            throw new IllegalArgumentException("Kartvizit icin en az ad veya soyad girilmelidir.");
        }
        String fName = firstName == null ? "" : firstName.trim();
        String lName = lastName == null ? "" : lastName.trim();
        String fullName = (fName + " " + lName).trim();

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCARD\n");
        sb.append("VERSION:3.0\n");
        sb.append("N:").append(lName).append(";").append(fName).append(";;;\n");
        sb.append("FN:").append(fullName).append("\n");

        if (organization != null && !organization.isBlank()) {
            sb.append("ORG:").append(organization.trim()).append("\n");
        }
        if (phone != null && !phone.isBlank()) {
            String cleanPhone = phone.trim().replaceAll("[^0-9+]", "");
            if (cleanPhone.length() < 6) {
                throw new IllegalArgumentException("Telefon numarasi gecersiz gorunuyor.");
            }
            sb.append("TEL;TYPE=CELL:").append(cleanPhone).append("\n");
        }
        if (email != null && !email.isBlank()) {
            String cleanEmail = email.trim();
            if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                throw new IllegalArgumentException("E-posta adresi gecersiz gorunuyor.");
            }
            sb.append("EMAIL:").append(cleanEmail).append("\n");
        }
        sb.append("END:VCARD");
        return sb.toString();
    }

    public String buildUrlPayload(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalArgumentException("URL bos olamaz.");
        }
        String trimmed = rawUrl.trim();
        if (trimmed.matches(".*\\s+.*")) {
            throw new IllegalArgumentException("URL icinde bosluk bulunamaz.");
        }
        try {
            URI uri = new URI(trimmed);
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new IllegalArgumentException("URL http:// veya https:// ile baslamalidir.");
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException("Gecerli bir alan adi (host) bulunamadi.");
            }
            return trimmed;
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Gecersiz URL bicimi: " + e.getMessage(), e);
        }
    }

    private String escapeWifi(String input) {
        return input
                .replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace(":", "\\:")
                .replace("\"", "\\\"");
    }
}
