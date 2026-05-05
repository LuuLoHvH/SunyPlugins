package dev.suny.api;

import dev.suny.api.config.ConfigManager;
import dev.suny.api.config.LangManager;
import dev.suny.api.core.VersionHelper;
import dev.suny.api.debug.DebugLevel;
import dev.suny.api.debug.DebugLogger;
import dev.suny.api.integration.LuckPermsHook;
import dev.suny.api.integration.VaultHook;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Plugin principal da SunyAPI. Atua como container de serviços usados pelos
 * plugins filhos do ecossistema SunyPlugins.
 *
 * <p>Acesso típico via singleton estático:
 * <pre>
 * SunyAPI.getInstance();
 * SunyAPI.getDebug();
 * SunyAPI.getVault();
 * SunyAPI.getLuckPerms();
 * </pre>
 */
public class SunyAPI extends JavaPlugin {

    private static SunyAPI instance;

    private DebugLogger debug;
    private ConfigManager configManager;
    private LangManager langManager;
    private VaultHook vaultHook;
    private LuckPermsHook luckPermsHook;

    private String language;

    @Override
    public void onEnable() {
        instance = this;

        // Detecta versão antes de qualquer coisa
        VersionHelper.init();

        // Config principal
        if (getResource("config.yml") != null) {
            this.configManager = new ConfigManager(this, "config.yml");
        }

        DebugLevel level = DebugLevel.fromString(
                configManager != null ? configManager.get().getString("debug", "BASIC") : "BASIC");
        this.debug = new DebugLogger(this, "SunyAPI", level);

        this.language = configManager != null
                ? configManager.get().getString("idioma", "pt_BR")
                : "pt_BR";

        this.langManager = new LangManager(this, language);

        debug.info("SunyAPI v" + getDescription().getVersion() + " habilitando...");
        debug.info("Versao do servidor detectada: " + VersionHelper.getCurrent()
                + " (" + VersionHelper.getRawVersion() + ")");
        debug.info("Idioma: " + language + " | Debug: " + level);

        // Integrations
        boolean vaultEnabled = configManager == null || configManager.get().getBoolean("integracoes.vault", true);
        boolean lpEnabled = configManager == null || configManager.get().getBoolean("integracoes.luckperms", true);

        if (vaultEnabled) {
            this.vaultHook = new VaultHook();
            if (vaultHook.isAvailable()) {
                debug.info("Vault: integrado (Economy=" + vaultHook.hasEconomy()
                        + ", Permissions=" + vaultHook.hasPermissionService() + ")");
            } else {
                debug.warn("Vault nao encontrado ou sem providers ativos.");
            }
        }
        if (lpEnabled) {
            this.luckPermsHook = new LuckPermsHook();
            if (luckPermsHook.isAvailable()) {
                debug.info("LuckPerms: integrado.");
            } else {
                debug.warn("LuckPerms nao encontrado.");
            }
        }

        debug.info("SunyAPI pronta.");
    }

    @Override
    public void onDisable() {
        if (debug != null) debug.info("SunyAPI desabilitando...");
        instance = null;
    }

    public static SunyAPI getInstance() {
        return instance;
    }

    public DebugLogger getDebug() {
        return debug;
    }

    public static DebugLogger debug() {
        return instance != null ? instance.debug : null;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LangManager getLangManager() {
        return langManager;
    }

    public String getLanguage() {
        return language;
    }

    public VaultHook getVaultHook() {
        return vaultHook;
    }

    public static VaultHook getVault() {
        return instance != null ? instance.vaultHook : null;
    }

    public LuckPermsHook getLuckPermsHook() {
        return luckPermsHook;
    }

    public static LuckPermsHook getLuckPerms() {
        return instance != null ? instance.luckPermsHook : null;
    }
}
