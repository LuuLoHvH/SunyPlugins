package dev.suny.api.message;

import dev.suny.api.core.VersionHelper;
import org.bukkit.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utilitário para tradução de códigos de cor.
 * Suporta o padrão Bukkit {@code &x} e cores hex {@code <#RRGGBB>} ou {@code &#RRGGBB} (1.16+).
 */
public final class ColorUtil {

    private static final Pattern HEX_PATTERN_LT = Pattern.compile("<#([A-Fa-f0-9]{6})>");
    private static final Pattern HEX_PATTERN_AMP = Pattern.compile("&#([A-Fa-f0-9]{6})");

    private ColorUtil() { }

    /**
     * Traduz códigos {@code &} e cores hex se a versão suportar.
     * @param text texto cru
     * @return texto colorido pronto para envio
     */
    public static String translate(String text) {
        if (text == null || text.isEmpty()) return "";
        if (VersionHelper.supportsHexColor()) {
            text = translateHex(text);
        } else {
            // Em versões legacy, remove tags hex pra não poluir
            text = HEX_PATTERN_LT.matcher(text).replaceAll("");
            text = HEX_PATTERN_AMP.matcher(text).replaceAll("");
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    /**
     * Traduz apenas hex colors. Não trata códigos {@code &}.
     * Funciona apenas em 1.16+.
     */
    public static String translateHex(String text) {
        if (text == null || text.isEmpty()) return "";
        if (!VersionHelper.supportsHexColor()) return text;
        text = applyHex(text, HEX_PATTERN_LT);
        text = applyHex(text, HEX_PATTERN_AMP);
        return text;
    }

    private static String applyHex(String text, Pattern pattern) {
        Matcher m = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String hex = m.group(1);
            try {
                String replacement = net.md_5.bungee.api.ChatColor.of("#" + hex).toString();
                m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            } catch (Throwable t) {
                m.appendReplacement(sb, "");
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /** Remove todos os códigos de cor de uma string. */
    public static String strip(String text) {
        if (text == null) return "";
        return ChatColor.stripColor(translate(text));
    }
}
