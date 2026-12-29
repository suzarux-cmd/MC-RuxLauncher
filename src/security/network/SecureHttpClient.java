package src.security.network;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/** HTTPS-only HTTP client with host allowlist, redirect policy, timeouts and response size limit. */
public final class SecureHttpClient {
    private static final int MAX_REDIRECTS = 5;
    private static final long MAX_RESPONSE_BYTES = 64L * 1024 * 1024;

    private final HttpClient client;

    public SecureHttpClient(Duration connectTimeout, Duration readTimeout) {
        this.client = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public byte[] get(String urlStr) throws Exception {
        return getFollowingRedirects(urlStr, 0);
    }

    private byte[] getFollowingRedirects(String urlStr, int redirects) throws Exception {
        URI uri = new URI(urlStr);
        if (!HostPolicy.isAllowedUrl(uri)) {
            throw new SecurityException("URL not allowed by host policy: " + urlStr);
        }
        HttpRequest req = HttpRequest.newBuilder(uri)
                .GET()
                .timeout(Duration.ofSeconds(30))
                .build();
        HttpResponse<byte[]> resp = client.send(req, HttpResponse.BodyHandlers.ofByteArray());
        int status = resp.statusCode();
        if (status >= 300 && status < 400) {
            if (redirects >= MAX_REDIRECTS) {
                throw new SecurityException("too many redirects for " + urlStr);
            }
            String location = resp.headers().firstValue("Location").orElse(null);
            if (location == null) throw new SecurityException("redirect without Location: " + urlStr);
            URI next = uri.resolve(location);
            if (!HostPolicy.isAllowedUrl(next)) {
                throw new SecurityException("redirect to disallowed host: " + next);
            }
            return getFollowingRedirects(next.toString(), redirects + 1);
        }
        checkStatus(status, urlStr);
        byte[] body = resp.body();
        if (body.length > MAX_RESPONSE_BYTES) {
            throw new SecurityException("response too large for " + urlStr);
        }
        return body;
    }

    private void checkStatus(int status, String url) {
        if (status < 200 || status >= 300) {
            throw new SecurityException("HTTP error " + status + " for " + url);
        }
    }
}
