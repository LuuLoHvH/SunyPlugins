package dev.suny.api.core;

import org.bukkit.Bukkit;

/**
 * Detecta e expõe a versão atual do servidor para uso multi-versão.
 * Detecção feita uma única vez na carga da classe (ou via {@link #init()}).
 *
 * <pre>
 * if (VersionHelper.isAtLeast(ServerVersion.V1_16)) {
 *     // hex color suportado
 * }
 * if (VersionHelper.isLegacy()) {
 *     // 1.8.x fallback
 * }
 * </pre>
 */
public final class VersionHelper {

    private static ServerVersion current = ServerVersion.UNKNOWN;
    private static String rawVersion = "unknown";
    private static String nmsPackage = null;

    private VersionHelper() { }

    /** Inicializa a detecção. Chamado pelo SunyAPI no enable. */
    public static void init() {
        try {
            String bukkitVersion = Bukkit.getBukkitVersion(); // ex: "1.20.1-R0.1-SNAPSHOT"
            rawVersion = bukkitVersion;
            String semVer = bukkitVersion.split("-")[0]; // "1.20.1"
            current = ServerVersion.fromString(semVer);
        } catch (Throwable t) {
            current = ServerVersion.UNKNOWN;
        }
        try {
            String pkg = Bukkit.getServer().getClass().getPackage().getName();
            // ex: org.bukkit.craftbukkit.v1_20_R1
            int idx = pkg.lastIndexOf('.');
            if (idx > 0) nmsPackage = pkg.substring(idx + 1);
        } catch (Throwable ignored) { }
    }

    public static ServerVersion getCurrent() {
        if (current == ServerVersion.UNKNOWN) init();
        return current;
    }

    public static String getRawVersion() {
        return rawVersion;
    }

    public static String getNmsPackage() {
        return nmsPackage;
    }

    public static boolean isAtLeast(ServerVersion target) {
        return getCurrent().isAtLeast(target);
    }

    public static boolean isLegacy() {
        return !isAtLeast(ServerVersion.V1_13);
    }

    /** True se a versão suporta hex color (#RRGGBB) — disponível a partir do 1.16. */
    public static boolean supportsHexColor() {
        return isAtLeast(ServerVersion.V1_16);
    }

    /** True se a versão suporta a Adventure API nativa (Paper 1.16.5+). */
    public static boolean supportsAdventure() {
        return isAtLeast(ServerVersion.V1_16);
    }

    /** True se {@code Player#getPing()} existe nativamente (Paper/Spigot 1.17+). */
    public static boolean hasNativePing() {
        return isAtLeast(ServerVersion.V1_17);
    }
}
