package dev.suny.api.debug;

/**
 * Níveis de debug do {@link DebugLogger}.
 * <ul>
 *   <li>{@link #OFF} — Nenhum log de debug.</li>
 *   <li>{@link #BASIC} — Logs essenciais (erros, hooks, inicialização).</li>
 *   <li>{@link #VERBOSE} — Todos os logs, útil para desenvolvimento.</li>
 * </ul>
 */
public enum DebugLevel {
    OFF(0),
    BASIC(1),
    VERBOSE(2);

    private final int weight;

    DebugLevel(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    public boolean shouldLog(DebugLevel current) {
        return current.weight >= this.weight && current != OFF;
    }

    public static DebugLevel fromString(String value) {
        if (value == null) return BASIC;
        try {
            return DebugLevel.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return BASIC;
        }
    }
}
