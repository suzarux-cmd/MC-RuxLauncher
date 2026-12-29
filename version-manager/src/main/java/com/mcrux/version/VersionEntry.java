package com.mcrux.version;

/** One entry of the Mojang version manifest. */
public record VersionEntry(String id, String type, String url, String releaseTime) {
}
