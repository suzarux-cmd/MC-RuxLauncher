package com.mcrux.modrinthclient;

import com.mcrux.core.HttpClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Modrinth API client for fetching mod, modpack, resourcepack, datapack, shaderpack metadata.
 */
public class ModrinthClient {
    private static final String BASE_URL = "https://api.modrinth.com/v2";
    private final com.mcrux.core.HttpClient httpClient;

    public ModrinthClient(com.mcrux.core.HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public String searchProjects(String query, String facet) throws Exception {
        String url = BASE_URL + "/search?query=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + (facet != null ? "&facets=" + URLEncoder.encode(facet, StandardCharsets.UTF_8) : "");
        byte[] body = httpClient.get(url);
        return new String(body, StandardCharsets.UTF_8);
    }

    public String getProject(String projectId) throws Exception {
        byte[] body = httpClient.get(BASE_URL + "/project/" + projectId);
        return new String(body, StandardCharsets.UTF_8);
    }

    public String getVersion(String versionId) throws Exception {
        byte[] body = httpClient.get(BASE_URL + "/version/" + versionId);
        return new String(body, StandardCharsets.UTF_8);
    }
}
