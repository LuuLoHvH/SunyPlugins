package dev.suny.api.message;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Utilitário central para envio de mensagens (chat, action bar, title, broadcast).
 * Aceita placeholders no formato {@code key, value, key, value...}.
 */
public final class MessageUtil {

    private MessageUtil() { }

    /** Envia mensagem no chat para o destinatário, traduzindo cores e placeholders. */
    public static void sendChat(CommandSender to, String message, Object... placeholders) {
        if (to == null || message == null) return;
        to.sendMessage(ColorUtil.translate(Placeholder.apply(message, placeholders)));
    }

    /** Envia mensagem multiline (uma por linha). */
    public static void sendChat(CommandSender to, java.util.List<String> lines, Object... placeholders) {
        if (to == null || lines == null) return;
        for (String line : lines) sendChat(to, line, placeholders);
    }

    /** Envia uma action bar para o jogador (1.8+). */
    public static void sendActionBar(Player player, String message, Object... placeholders) {
        if (player == null || message == null) return;
        String text = ColorUtil.translate(Placeholder.apply(message, placeholders));
        try {
            player.spigot().sendMessage(
                    net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                    net.md_5.bungee.api.chat.TextComponent.fromLegacyText(text)
            );
        } catch (Throwable t) {
            // fallback para chat
            player.sendMessage(text);
        }
    }

    /**
     * Envia title + subtitle ao jogador.
     * @param fadeIn ticks de fade in
     * @param stay ticks de duração
     * @param fadeOut ticks de fade out
     */
    public static void sendTitle(Player player, String title, String subtitle,
                                 int fadeIn, int stay, int fadeOut, Object... placeholders) {
        if (player == null) return;
        String t = title == null ? "" : ColorUtil.translate(Placeholder.apply(title, placeholders));
        String s = subtitle == null ? "" : ColorUtil.translate(Placeholder.apply(subtitle, placeholders));
        try {
            player.sendTitle(t, s, fadeIn, stay, fadeOut);
        } catch (NoSuchMethodError legacy) {
            // Spigot 1.8 não tem essa assinatura
            try {
                player.sendTitle(t, s);
            } catch (Throwable ignored) { }
        }
    }

    /** Broadcast no servidor com cores e placeholders. */
    public static void broadcast(String message, Object... placeholders) {
        if (message == null) return;
        Bukkit.broadcastMessage(ColorUtil.translate(Placeholder.apply(message, placeholders)));
    }
}
