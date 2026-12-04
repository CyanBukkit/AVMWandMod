package net.lanternmc.avmwandmod.staff;

/**
 * A short camera and screen beat played on the local client when a staff is cast.
 * Keyframes are field-of-view offsets in degrees, one per game tick.
 */
public enum StaffBeat {
    EMPTY(0.45f, new float[]{0f, 2.0f, 0.4f, 0f}, 0xFFFF4D6A, 0.45f),
    CREATE(0.7f, new float[]{0f, -2.5f, -5.0f, -2.0f, 0f}, 0xFFFF9A2A, 0.35f),
    ERASE(2.8f, new float[]{0f, 7.0f, 12.0f, 7.0f, 3.0f, 0f}, 0xFFFF3A14, 0.72f),
    SURGE(1.45f, new float[]{0f, 6.0f, -2.5f, 2.0f, 0f}, 0xFFFFB020, 0.5f),
    COMMAND(0.85f, new float[]{0f, -3.5f, -7.0f, -3.0f, 0f}, 0xFFE23A3A, 0.42f),
    LAPIS(0.65f, new float[]{0f, -2.0f, -8.0f, -8.0f, -3.0f, 0f}, 0xFF4C78FF, 0.4f),
    CYCLE(0.3f, new float[]{0f, -1.6f, 0f}, 0xFFFFE08A, 0.22f);

    private final float shake;
    private final float[] fovKeys;
    private final int color;
    private final float flash;

    StaffBeat(float shake, float[] fovKeys, int color, float flash) {
        this.shake = shake;
        this.fovKeys = fovKeys;
        this.color = color;
        this.flash = flash;
    }

    public float shake() {
        return shake;
    }

    public float[] fovKeys() {
        return fovKeys;
    }

    public int color() {
        return color;
    }

    public float flash() {
        return flash;
    }
}
