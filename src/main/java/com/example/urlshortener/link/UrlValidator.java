package com.example.urlshortener.link;

import java.net.IDN;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Checks that a string is an absolute HTTP(S) address. International domain names are accepted.
 */
@Component
public class UrlValidator {

    private static final int MAX_LENGTH = 2048;
    private static final Pattern AUTHORITY = Pattern.compile(
            "(?:[^@]*@)?(?<host>\\[[0-9A-Fa-f:.]+]|[^:\\[\\]@]+)(?::(?<port>\\d{1,5}))?");
    private static final Pattern HOST_NAME = Pattern.compile(
            "localhost|(?:\\d{1,3}\\.){3}\\d{1,3}"
                    + "|(?:[A-Za-z0-9_](?:[A-Za-z0-9_-]{0,61}[A-Za-z0-9_])?\\.)+"
                    + "[A-Za-z0-9-]{2,63}\\.?");
    private static final int MAX_PORT = 65_535;

    public boolean isValid(String url) {
        if (url == null || url.length() > MAX_LENGTH) {
            return false;
        }
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            boolean web = "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
            return web && uri.getAuthority() != null && isValidAuthority(uri.getAuthority());
        } catch (URISyntaxException exception) {
            return false;
        }
    }

    private boolean isValidAuthority(String authority) {
        var matcher = AUTHORITY.matcher(authority);
        if (!matcher.matches()) {
            return false;
        }
        String port = matcher.group("port");
        if (port != null && Integer.parseInt(port) > MAX_PORT) {
            return false;
        }
        String host = matcher.group("host");
        if (host.startsWith("[")) {
            return true;
        }
        try {
            return HOST_NAME.matcher(IDN.toASCII(host)).matches();
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
