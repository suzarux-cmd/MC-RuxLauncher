package src.security.mods;

import java.util.Set;

/** Simple Minecraft version compatibility check for v0.1. */
public final class VersionChecker {
    private static final Set<String> SUPPORTED_MC_VERSIONS = Set.of(
            "1.19.4", "1.20", "1.20.1", "1.20.2", "1.20.4", "1.21", "1.21.1", "1.21.4");

    private VersionChecker() {}

    public static boolean isSupportedMcVersion(String version) {
        return version != null && SUPPORTED_MC_VERSIONS.contains(version.trim());
    }

    public static boolean isCompatible(String mcVersion, String modDeclaredVersion) {
        if (!isSupportedMcVersion(mcVersion)) return false;
        if (modDeclaredVersion == null || modDeclaredVersion.isBlank()) return true;
        return isSupportedMcVersion(modDeclaredVersion);
    }
}
