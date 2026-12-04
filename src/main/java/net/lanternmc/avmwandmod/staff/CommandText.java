package net.lanternmc.avmwandmod.staff;

/**
 * Normalizes a command the way the old staff screen did: optional leading slash,
 * then the text the player would have typed in chat.
 */
public final class CommandText {
    public static final int MAX_LENGTH = 256;

    private CommandText() {
    }

    public static String sanitize(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim().replace("\r", "").replace("\n", "").replace("\u0000", "");
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1).trim();
        }
        if (trimmed.length() > MAX_LENGTH) {
            trimmed = trimmed.substring(0, MAX_LENGTH);
        }
        return trimmed;
    }

    public static String display(String stored) {
        if (stored == null || stored.isEmpty()) {
            return "";
        }
        return "/" + stored;
    }
}
