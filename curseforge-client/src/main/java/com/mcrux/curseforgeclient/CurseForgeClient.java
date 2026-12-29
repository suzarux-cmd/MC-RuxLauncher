package com.mcrux.curseforgeclient;

import com.mcrux.core.HttpClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * CurseForge API client for fetching mod and modpack metadata.
 * Requires an API key stored securely (system keychain).
 */
public class CurseForgeClient {
    private static final String BASE_URL = "https://api.curseforge.com";
    private final com.mcrux.core.HttpClient httpClient;
    private final String apiKey;

    public CurseForgeClient(com.mcrux.core.HttpClient httpClient, String apiKey) {
        this.httpClient = httpClient;
        this.apiKey = apiKey;
    }

    public String searchMods(String query, int gameId, int categoryId) throws Exception {
        String url = BASE_URL + "/mods/search?gameId=" + gameId
                + "&categoryId=" + categoryId
                + "&searchFilter=" + URLEncoder.encode(query, StandardCharsets.UTF_8);
        byte[] body = httpClient.get(url);
        return new String(body, StandardCharsets.UTF_8);
    }

    public String getMod(int modId) throws Exception {
        byte[] body = httpClient.get(BASE_URL + "/mods/" + modId);
        return new String(body, StandardCharsets.UTF_8);
    }

    public String getFiles(int modId) throws Exception {
        byte[] body = httpClient.get(BASE_URL + "/mods/" + modId + "/files");
        return new String(body, StandardCharsets.UTF_8);
    }
}
