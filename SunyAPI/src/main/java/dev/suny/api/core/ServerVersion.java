package dev.suny.api.core;

/**
 * Enum de versões suportadas pelo SunyPlugins.
 * Usado pelo {@link VersionHelper} para comparar e abstrair diferenças entre versões.
 */
public enum ServerVersion {
    V1_8(1, 8),
    V1_9(1, 9),
    V1_10(1, 10),
    V1_11(1, 11),
    V1_12(1, 12),
    V1_13(1, 13),
    V1_14(1, 14),
    V1_15(1, 15),
    V1_16(1, 16),
    V1_17(1, 17),
    V1_18(1, 18),
    V1_19(1, 19),
    V1_20(1, 20),
    V1_21(1, 21),
    UNKNOWN(0, 0);

    private final int major;
    private final int minor;

    ServerVersion(int major, int minor) {
        this.major = major;
        this.minor = minor;
    }

    public int getMajor() {
        return major;
    }

    public int getMinor() {
        return minor;
    }

    /** True se essa versão é >= que a versão fornecida. */
    public boolean isAtLeast(ServerVersion other) {
        if (this == UNKNOWN || other == UNKNOWN) return false;
        if (this.major != other.major) return this.major > other.major;
        return this.minor >= other.minor;
    }

    /**
     * Resolve uma {@link ServerVersion} a partir de uma string como "1.20.1" ou "1.8.8".
     * @param raw version string
     * @return o enum correspondente ou {@link #UNKNOWN}
     */
    public static ServerVersion fromString(String raw) {
        if (raw == null || raw.isEmpty()) return UNKNOWN;
        String[] parts = raw.split("\\.");
        if (parts.length < 2) return UNKNOWN;
        try {
            int maj = Integer.parseInt(parts[0]);
            int min = Integer.parseInt(parts[1]);
            for (ServerVersion v : values()) {
                if (v.major == maj && v.minor == min) return v;
            }
            // Versão futura desconhecida: tentar mapear pra mais alta
            ServerVersion highest = UNKNOWN;
            for (ServerVersion v : values()) {
                if (v == UNKNOWN) continue;
                if (v.major == maj && v.minor < min && v.isAtLeast(highest)) {
                    highest = v;
                }
            }
            return highest == UNKNOWN ? V1_20 : highest;
        } catch (NumberFormatException e) {
            return UNKNOWN;
        }
    }
}
