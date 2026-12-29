package com.mcrux.core;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Simple HTTPS client wrapper with timeouts.
 */
public class HttpClient {
    private final java.net.http.HttpClient client;
    private final Duration readTimeout;

    public HttpClient(Duration connectTimeout, Duration readTimeout) {
        this.client = java.net.http.HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(java.net.http.HttpClient.Redirect.NORMAL)
                .build();
        this.readTimeout = readTimeout;
    }

    public byte[] get(String url) throws Exception {
        URI uri = URI.create(url);
        HttpRequest request = HttpRequest.newBuilder(uri)
                .GET()
                .timeout(readTimeout)
                .build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + " for " + url);
        }
        return response.body();
    }

    public void download(String url, Path destination) throws Exception {
        byte[] data = get(url);
        Files.createDirectories(destination.getParent());
        Files.write(destination, data);
    }
}
