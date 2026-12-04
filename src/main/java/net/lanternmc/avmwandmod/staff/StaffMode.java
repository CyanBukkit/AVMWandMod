package net.lanternmc.avmwandmod.staff;

import net.minecraft.util.Formatting;

public enum StaffMode {
    CREATE("create", "item.avmwandmod.mode.create", Formatting.GOLD),
    ERASE("erase", "item.avmwandmod.mode.erase", Formatting.RED),
    SURGE("surge", "item.avmwandmod.mode.surge", Formatting.YELLOW);

    private final String id;
    private final String translationKey;
    private final Formatting color;

    StaffMode(String id, String translationKey, Formatting color) {
        this.id = id;
        this.translationKey = translationKey;
        this.color = color;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public Formatting color() {
        return color;
    }

    public StaffMode next() {
        StaffMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public static StaffMode byId(String raw) {
        if (raw == null || raw.isEmpty()) {
            return CREATE;
        }
        for (StaffMode mode : values()) {
            if (mode.id.equalsIgnoreCase(raw)) {
                return mode;
            }
        }
        return CREATE;
    }
}
