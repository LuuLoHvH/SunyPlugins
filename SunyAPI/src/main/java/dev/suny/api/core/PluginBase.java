package dev.suny.api.core;

import dev.suny.api.SunyAPI;
import dev.suny.api.config.ConfigManager;
import dev.suny.api.config.LangManager;
import dev.suny.api.debug.DebugLogger;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Classe base que todos os plugins SunyPlugins devem estender (NUNCA {@link JavaPlugin}).
 * Provê automaticamente:
 * <ul>
 *   <li>Verificação da dependência {@code SunyAPI}</li>
 *   <li>{@link DebugLogger} configurado por plugin</li>
 *   <li>{@link ConfigManager} pra {@code config.yml}</li>
 *   <li>{@link LangManager} usando o idioma escolhido na SunyAPI</li>
 * </ul>
 *
 * Implemente {@link #onPluginEnable()} e {@link #onPluginDisable()} ao invés
 * de {@code onEnable}/{@code onDisable}.
 */
public abstract class PluginBase extends JavaPlugin {

    private DebugLogger debug;
    private ConfigManager configManager;
    private LangManager langManager;
    private boolean apiPresent;

    @Override
    public final void onEnable() {
        if (!ensureApiPresent()) {
            getLogger().severe("=================================================");
            getLogger().severe(" SunyAPI nao encontrada! Desabilitando " + getName());
            getLogger().severe(" Coloque SunyAPI.jar na pasta de plugins.");
            getLogger().severe("=================================================");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        apiPresent = true;

        // Cria pasta do plugin se necessário
        if (!getDataFolder().exists()) getDataFolder().mkdirs();

        // Inicializa config (apenas se o plugin tiver config.yml em resources)
        if (getResource("config.yml") != null) {
            this.configManager = new ConfigManager(this, "config.yml");
        }

        // DebugLogger usa nivel da SunyAPI
        this.debug = new DebugLogger(this, getName(), SunyAPI.getInstance().getDebug().getLevel());

        // Lang manager usa idioma da SunyAPI
        if (getResource("lang/pt_BR.yml") != null || getResource("lang/en_US.yml") != null) {
            this.langManager = new LangManager(this, SunyAPI.getInstance().getLanguage());
        }

        try {
            onPluginEnable();
            debug.info(getName() + " v" + getDescription().getVersion() + " habilitado.");
        } catch (Throwable t) {
            debug.error("Falha ao habilitar " + getName(), t);
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public final void onDisable() {
        if (!apiPresent) return;
        try {
            onPluginDisable();
            if (debug != null) debug.info(getName() + " desabilitado.");
        } catch (Throwable t) {
            if (debug != null) debug.error("Falha ao desabilitar " + getName(), t);
        }
    }

    private boolean ensureApiPresent() {
        return Bukkit.getPluginManager().getPlugin("SunyAPI") != null
                && Bukkit.getPluginManager().isPluginEnabled("SunyAPI");
    }

    /** Hook de enable. Substitua {@code onEnable()} por este. */
    public abstract void onPluginEnable();

    /** Hook de disable. Substitua {@code onDisable()} por este. */
    public abstract void onPluginDisable();

    public DebugLogger getDebug() {
        return debug;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LangManager getLang() {
        return langManager;
    }

    /** Recarrega config + lang. Chame em {@code /<plugin> reload}. */
    public void reloadAll() {
        if (configManager != null) configManager.reload();
        if (langManager != null) langManager.reload();
        if (debug != null && SunyAPI.getInstance() != null) {
            debug.setLevel(SunyAPI.getInstance().getDebug().getLevel());
        }
    }
}
