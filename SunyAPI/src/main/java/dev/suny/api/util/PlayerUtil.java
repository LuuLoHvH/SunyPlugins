package dev.suny.api.util;

import dev.suny.api.core.VersionHelper;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Helpers para jogadores: cache UUID, lookup multi-versão, ping cross-version.
 */
public final class PlayerUtil {

    private static final ConcurrentHashMap<String, UUID> NAME_UUID_CACHE = new ConcurrentHashMap<>();

    private PlayerUtil() { }

    public static boolean isOnline(String name) {
        if (name == null) return false;
        Player p = Bukkit.getPlayerExact(name);
        return p != null && p.isOnline();
    }

    public static boolean isOnline(UUID uuid) {
        if (uuid == null) return false;
        Player p = Bukkit.getPlayer(uuid);
        return p != null && p.isOnline();
    }

    public static Player getPlayer(String name) {
        if (name == null) return null;
        return Bukkit.getPlayerExact(name);
    }

    public static UUID resolveUuid(String name) {
        if (name == null) return null;
        UUID cached = NAME_UUID_CACHE.get(name.toLowerCase());
        if (cached != null) return cached;
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            NAME_UUID_CACHE.put(name.toLowerCase(), online.getUniqueId());
            return online.getUniqueId();
        }
        @SuppressWarnings("deprecation")
        OfflinePlayer off = Bukkit.getOfflinePlayer(name);
        if (off != null && off.getUniqueId() != null) {
            NAME_UUID_CACHE.put(name.toLowerCase(), off.getUniqueId());
            return off.getUniqueId();
        }
        return null;
    }

    /**
     * Retorna o ping do jogador, abstraindo a diferença entre versões.
     * Em 1.17+ usa o método nativo. Em versões anteriores cai pra reflection no NMS.
     */
    public static int getPing(Player player) {
        if (player == null) return -1;
        if (VersionHelper.hasNativePing()) {
            try {
                Method m = Player.class.getMethod("getPing");
                Object res = m.invoke(player);
                if (res instanceof Integer) return (Integer) res;
            } catch (Throwable ignored) { }
        }
        // Fallback NMS via reflection
        try {
            Object handle = player.getClass().getMethod("getHandle").invoke(player);
            try {
                java.lang.reflect.Field f = handle.getClass().getField("ping");
                return f.getInt(handle);
            } catch (NoSuchFieldException e) {
                // 1.17+ pode ter um nome diferente
                java.lang.reflect.Field f = handle.getClass().getDeclaredField("latency");
                f.setAccessible(true);
                return f.getInt(handle);
            }
        } catch (Throwable t) {
            return -1;
        }
    }
}
