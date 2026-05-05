package dev.suny.api.integration;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Hook com Vault. Provê acesso a Economy e Permissions de forma null-safe.
 * Se o Vault ou um dos providers não estiver disponível, os métodos retornam
 * valores neutros (0.0 para balance, false para hasPermission).
 */
public class VaultHook {

    private Economy economy;
    private Permission permission;
    private boolean available;

    public VaultHook() {
        setup();
    }

    private void setup() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            available = false;
            return;
        }
        RegisteredServiceProvider<Economy> econRsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (econRsp != null) economy = econRsp.getProvider();
        RegisteredServiceProvider<Permission> permRsp = Bukkit.getServicesManager().getRegistration(Permission.class);
        if (permRsp != null) permission = permRsp.getProvider();
        available = (economy != null || permission != null);
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean hasEconomy() {
        return economy != null;
    }

    public boolean hasPermissionService() {
        return permission != null;
    }

    public double getBalance(OfflinePlayer player) {
        if (economy == null || player == null) return 0.0;
        return economy.getBalance(player);
    }

    public boolean deposit(OfflinePlayer player, double amount) {
        if (economy == null || player == null) return false;
        return economy.depositPlayer(player, amount).transactionSuccess();
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        if (economy == null || player == null) return false;
        return economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    public String format(double amount) {
        if (economy == null) return String.valueOf(amount);
        return economy.format(amount);
    }

    public boolean hasPermission(Player player, String node) {
        if (player == null || node == null) return false;
        if (permission != null) return permission.has(player, node);
        return player.hasPermission(node);
    }
}
