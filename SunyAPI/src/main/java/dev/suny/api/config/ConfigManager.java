package dev.suny.api.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Gerencia carregamento, save e reload de arquivos YAML de configuração.
 * Os comentários do arquivo padrão são preservados pois o arquivo é copiado
 * direto do JAR caso ainda não exista no disco.
 */
public class ConfigManager {

    private final Plugin plugin;
    private final String fileName;
    private final File file;
    private FileConfiguration config;

    public ConfigManager(Plugin plugin, String fileName) {
        this.plugin = plugin;
        this.fileName = fileName;
        this.file = new File(plugin.getDataFolder(), fileName);
        load();
    }

    /** Carrega ou recarrega o arquivo do disco. Se não existir, copia do JAR. */
    public void load() {
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try (InputStream in = plugin.getResource(fileName)) {
                if (in != null) {
                    plugin.saveResource(fileName, false);
                } else {
                    file.createNewFile();
                }
            } catch (IOException e) {
                plugin.getLogger().severe("Erro ao criar " + fileName + ": " + e.getMessage());
            }
        }
        config = YamlConfiguration.loadConfiguration(file);

        // Aplica defaults do JAR para chaves novas (sem sobrescrever existentes)
        try (InputStream in = plugin.getResource(fileName)) {
            if (in != null) {
                Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
                FileConfiguration defaults = YamlConfiguration.loadConfiguration(reader);
                config.setDefaults(defaults);
                config.options().copyDefaults(false);
            }
        } catch (IOException ignored) { }
    }

    public FileConfiguration get() {
        if (config == null) load();
        return config;
    }

    public void save() {
        if (config == null) return;
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Erro ao salvar " + fileName + ": " + e.getMessage());
        }
    }

    public void reload() {
        load();
    }

    public File getFile() {
        return file;
    }

    public String getFileName() {
        return fileName;
    }
}
