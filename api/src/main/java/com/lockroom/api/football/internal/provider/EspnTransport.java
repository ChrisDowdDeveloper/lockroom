package com.lockroom.api.football.internal.provider;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

final class EspnTransport {
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    private final URI base;

    EspnTransport(URI base) { this.base = base; }

    String get(String relative) {
        URI uri = base.resolve(relative);
        for (int attempt = 1; attempt <= 3; attempt++) {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) uri.toURL().openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(10000);
                connection.setInstanceFollowRedirects(false);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("User-Agent", "Lockroom-development/1.0");
                int status = connection.getResponseCode();
                if (status == 429) throw new ProviderFailure("ESPN rate limited the request; wait before retrying");
                if (status >= 500 && status <= 599) {
                    if (attempt == 3) throw new ProviderFailure("ESPN unavailable (HTTP " + status + ")");
                } else if (status != 200) {
                    throw new ProviderFailure("ESPN rejected request (HTTP " + status + ")");
                } else {
                    try (var in = connection.getInputStream()) {
                        byte[] data = in.readNBytes(MAX_BYTES + 1);
                        if (data.length == 0 || data.length > MAX_BYTES)
                            throw new ProviderFailure("ESPN empty or oversized response");
                        return new String(data, StandardCharsets.UTF_8);
                    }
                }
            } catch (IOException ex) {
                if (attempt == 3) throw new ProviderFailure("ESPN transport unavailable", ex);
            } finally {
                if (connection != null) connection.disconnect();
            }
            try { Thread.sleep(500L * attempt); }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new ProviderFailure("ESPN request interrupted", ex);
            }
        }
        throw new ProviderFailure("ESPN unavailable");
    }
}
