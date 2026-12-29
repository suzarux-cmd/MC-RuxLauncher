package src.security.network;

import java.net.URI;
import java.util.Set;

/** Allowlist of hosts that may be contacted (HTTPS only). */
public final class HostPolicy {
    private static final Set<String> ALLOWED_HOSTS = Set.of(
            "api.modrinth.com",
            "cdn.modrinth.com",
            "api.curseforge.com",
            "media.forgecdn.net",
            // Minecraft (Mojang) hosts
            "launchermeta.mojang.com",
            "piston-meta.mojang.com",
            "piston-data.mojang.com",
            "libraries.minecraft.net",
            "resources.download.minecraft.net",
            "api.mojang.com",
            // Loader meta hosts
            "meta.fabricmc.net",
            "meta.quiltmc.org",
            "maven.minecraftforge.net",
            "maven.neoforged.net");

    private HostPolicy() {}

    public static boolean isAllowedHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String h = host.toLowerCase();
        int colon = h.lastIndexOf(':');
        if (colon > 0 && !h.contains("]")) h = h.substring(0, colon);
        return ALLOWED_HOSTS.contains(h);
    }

    public static boolean isAllowedUrl(URI uri) {
        if (uri == null) return false;
        if (!"https".equalsIgnoreCase(uri.getScheme())) return false;
        return isAllowedHost(uri.getHost());
    }
}
