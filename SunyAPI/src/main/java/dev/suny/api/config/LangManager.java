package dev.suny.api.config;

import dev.suny.api.message.ColorUtil;
import dev.suny.api.message.Placeholder;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Gerencia o arquivo de idioma do plugin (pt_BR / en_US ou outro definido na SunyAPI).
 * Carrega de {@code lang/<idioma>.yml}, com fallback para {@code lang/pt_BR.yml}.
 */
public class LangManager {

    private final Plugin plugin;
    private final String currentLang;
    private FileConfiguration langConfig;

    public LangManager(Plugin plugin, String language) {
        this.plugin = plugin;
        this.currentLang = (language == null || language.isEmpty()) ? "pt_BR" : language;
        load();
    }

    public void load() {
        File langDir = new File(plugin.getDataFolder(), "lang");
        if (!langDir.exists()) langDir.mkdirs();

        // Garante que ambos os arquivos padrões estejam no disco
        saveDefaultLang("pt_BR.yml");
        saveDefaultLang("en_US.yml");

        File target = new File(langDir, currentLang + ".yml");
        if (!target.exists()) {
            // fallback para pt_BR se o idioma escolhido não existir
            target = new File(langDir, "pt_BR.yml");
        }

        langConfig = YamlConfiguration.loadConfiguration(target);

        // Defaults do JAR
        try (InputStream in = plugin.getResource("lang/" + currentLang + ".yml")) {
            if (in != null) {
                FileConfiguration defaults = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(in, StandardCharsets.UTF_8));
                langConfig.setDefaults(defaults);
            }
        } catch (IOException ignored) { }
    }

    private void saveDefaultLang(String fileName) {
        File out = new File(plugin.getDataFolder(), "lang/" + fileName);
        if (out.exists()) return;
        try (InputStream in = plugin.getResource("lang/" + fileName)) {
            if (in == null) return;
            out.getParentFile().mkdirs();
            java.nio.file.Files.copy(in, out.toPath());
        } catch (IOException e) {
            plugin.getLogger().warning("Erro ao salvar lang/" + fileName + ": " + e.getMessage());
        }
    }

    public void reload() {
        load();
    }

    public String getCurrentLang() {
        return currentLang;
    }

    /** Retorna a string crua (sem traduzir cores). */
    public String getRaw(String key) {
        if (langConfig == null) return key;
        return langConfig.getString(key, key);
    }

    /** Retorna a string já com cores traduzidas e placeholders aplicados. */
    public String get(String key, Object... placeholders) {
        return ColorUtil.translate(Placeholder.apply(getRaw(key), placeholders));
    }

    public List<String> getList(String key, Object... placeholders) {
        if (langConfig == null) return new ArrayList<>();
        List<String> raw = langConfig.getStringList(key);
        List<String> out = new ArrayList<>(raw.size());
        for (String s : raw) out.add(ColorUtil.translate(Placeholder.apply(s, placeholders)));
        return out;
    }
}
