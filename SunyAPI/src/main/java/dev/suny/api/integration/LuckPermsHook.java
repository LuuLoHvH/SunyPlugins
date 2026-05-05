package dev.suny.api.integration;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Hook com LuckPerms. Provê acesso a grupos, prefixos e gerenciamento de permissões.
 * Null-safe: retorna valores neutros se o LuckPerms não estiver disponível.
 */
public class LuckPermsHook {

    private LuckPerms api;
    private boolean available;

    public LuckPermsHook() {
        setup();
    }

    private void setup() {
        if (Bukkit.getPluginManager().getPlugin("LuckPerms") == null) {
            available = false;
            return;
        }
        try {
            api = LuckPermsProvider.get();
            available = true;
        } catch (IllegalStateException e) {
            available = false;
        }
    }

    public boolean isAvailable() {
        return available && api != null;
    }

    public LuckPerms getApi() {
        return api;
    }

    /** Retorna o grupo principal do jogador, ou {@code "default"} se não houver. */
    public String getGroup(Player player) {
        if (!isAvailable() || player == null) return "default";
        User user = api.getUserManager().getUser(player.getUniqueId());
        if (user == null) return "default";
        return user.getPrimaryGroup();
    }

    public String getPrefix(Player player) {
        if (!isAvailable() || player == null) return "";
        User user = api.getUserManager().getUser(player.getUniqueId());
        if (user == null) return "";
        CachedMetaData meta = user.getCachedData().getMetaData();
        String prefix = meta.getPrefix();
        return prefix == null ? "" : prefix;
    }

    public String getSuffix(Player player) {
        if (!isAvailable() || player == null) return "";
        User user = api.getUserManager().getUser(player.getUniqueId());
        if (user == null) return "";
        CachedMetaData meta = user.getCachedData().getMetaData();
        String suffix = meta.getSuffix();
        return suffix == null ? "" : suffix;
    }

    public void addPermission(Player player, String node) {
        addPermission(player.getUniqueId(), node);
    }

    public void addPermission(UUID uuid, String node) {
        if (!isAvailable() || uuid == null || node == null) return;
        api.getUserManager().modifyUser(uuid, user ->
                user.data().add(Node.builder(node).build())
        );
    }

    public void removePermission(Player player, String node) {
        removePermission(player.getUniqueId(), node);
    }

    public void removePermission(UUID uuid, String node) {
        if (!isAvailable() || uuid == null || node == null) return;
        api.getUserManager().modifyUser(uuid, user ->
                user.data().remove(Node.builder(node).build())
        );
    }
}
