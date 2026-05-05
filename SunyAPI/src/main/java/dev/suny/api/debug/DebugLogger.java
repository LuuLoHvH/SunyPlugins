package dev.suny.api.debug;

import org.bukkit.plugin.Plugin;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Logger central para o ecossistema SunyPlugins.
 * Substitui o uso de {@code System.out.println} e centraliza o controle de verbosidade
 * via {@link DebugLevel} configurável em {@code config.yml}.
 */
public class DebugLogger {

    private final Logger logger;
    private final String prefix;
    private DebugLevel currentLevel;

    public DebugLogger(Plugin plugin, DebugLevel initialLevel) {
        this.logger = plugin.getLogger();
        this.prefix = "";
        this.currentLevel = initialLevel == null ? DebugLevel.BASIC : initialLevel;
    }

    public DebugLogger(Plugin plugin, String prefix, DebugLevel initialLevel) {
        this.logger = plugin.getLogger();
        this.prefix = prefix == null ? "" : "[" + prefix + "] ";
        this.currentLevel = initialLevel == null ? DebugLevel.BASIC : initialLevel;
    }

    public void setLevel(DebugLevel level) {
        if (level != null) this.currentLevel = level;
    }

    public DebugLevel getLevel() {
        return currentLevel;
    }

    /** Log informativo (sempre exibido independente do nível, exceto OFF). */
    public void info(String message) {
        if (currentLevel == DebugLevel.OFF) return;
        logger.info(prefix + message);
    }

    /** Log de aviso (sempre exibido). */
    public void warn(String message) {
        logger.warning(prefix + message);
    }

    /** Log de erro (sempre exibido). */
    public void error(String message) {
        logger.severe(prefix + message);
    }

    /** Log de erro com stack trace (sempre exibido). */
    public void error(String message, Throwable t) {
        logger.log(Level.SEVERE, prefix + message, t);
    }

    /**
     * Log condicional baseado no nível mínimo exigido.
     * Exemplo: {@code log(DebugLevel.VERBOSE, "Tag equipada para " + p.getName())}.
     */
    public void log(DebugLevel required, String message) {
        if (required == null || currentLevel == DebugLevel.OFF) return;
        if (required.getWeight() <= currentLevel.getWeight()) {
            logger.info(prefix + "[" + required.name() + "] " + message);
        }
    }
}
