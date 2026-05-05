package dev.suny.api.message;

import java.util.HashMap;
import java.util.Map;

/**
 * Sistema simples de placeholders internos no formato {@code {chave}}.
 * Não substitui o PlaceholderAPI — é um helper leve para mensagens de plugins.
 *
 * <pre>
 * String out = Placeholder.apply("Olá, {player}!", "player", "Suny");
 * </pre>
 */
public final class Placeholder {

    private final Map<String, String> values = new HashMap<>();

    public static Placeholder builder() {
        return new Placeholder();
    }

    public Placeholder set(String key, Object value) {
        if (key == null) return this;
        values.put(key, value == null ? "" : value.toString());
        return this;
    }

    public String apply(String input) {
        if (input == null || input.isEmpty()) return "";
        String out = input;
        for (Map.Entry<String, String> e : values.entrySet()) {
            out = out.replace("{" + e.getKey() + "}", e.getValue());
        }
        return out;
    }

    /**
     * Atalho para placeholders pares chave-valor.
     * @param input string com placeholders
     * @param pairs pares: key1, val1, key2, val2, ...
     */
    public static String apply(String input, Object... pairs) {
        if (input == null || input.isEmpty()) return "";
        if (pairs == null || pairs.length == 0) return input;
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("Placeholder pairs devem ser pares (key, value).");
        }
        String out = input;
        for (int i = 0; i < pairs.length; i += 2) {
            String key = String.valueOf(pairs[i]);
            String val = pairs[i + 1] == null ? "" : pairs[i + 1].toString();
            out = out.replace("{" + key + "}", val);
        }
        return out;
    }
}
