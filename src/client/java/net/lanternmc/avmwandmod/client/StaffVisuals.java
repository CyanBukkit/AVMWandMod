package net.lanternmc.avmwandmod.client;

import net.lanternmc.avmwandmod.staff.StaffBeat;
import net.lanternmc.avmwandmod.staff.StaffFeedback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

/**
 * Original camera punch, field-of-view beat, and screen flash. Time is sampled from
 * the moment a staff cast starts, so the shake does not depend on a mixin running twice.
 */
public final class StaffVisuals implements StaffFeedback {
    private static final StaffVisuals INSTANCE = new StaffVisuals();
    private static final long NANOS_PER_TICK = 50_000_000L;

    private StaffBeat beat = StaffBeat.CYCLE;
    private long startedAt = Long.MIN_VALUE;

    private StaffVisuals() {
    }

    public static StaffVisuals get() {
        return INSTANCE;
    }

    @Override
    public void play(StaffBeat beat) {
        this.beat = beat;
        this.startedAt = System.nanoTime();
    }

    public void applyShake(MatrixStack matrices) {
        float envelope = envelope();
        if (envelope <= 0.001f) {
            return;
        }
        float seconds = ageSeconds();
        float mag = beat.shake() * envelope;
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.sin(seconds * 28.0) * mag));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) Math.cos(seconds * 21.0) * mag * 0.65f));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.sin(seconds * 15.0) * mag * 0.35f));
        matrices.translate(0.0, 0.0, mag * 0.015);
    }

    public float fovOffset() {
        if (startedAt == Long.MIN_VALUE) {
            return 0f;
        }
        float ageTicks = (System.nanoTime() - startedAt) / (float) NANOS_PER_TICK;
        float[] keys = beat.fovKeys();
        if (keys.length == 0 || ageTicks >= keys.length - 1) {
            return 0f;
        }
        int index = (int) ageTicks;
        float partial = ageTicks - index;
        return keys[index] * (1.0f - partial) + keys[index + 1] * partial;
    }

    public void renderFlash(DrawContext context) {
        float alpha = beat.flash() * envelope();
        if (alpha <= 0.01f) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int a = Math.min(120, (int) (alpha * 150));
        int color = (a << 24) | (beat.color() & 0xFFFFFF);
        context.fill(0, 0, width, height, color);
    }

    private float envelope() {
        if (startedAt == Long.MIN_VALUE) {
            return 0f;
        }
        float age = ageSeconds();
        float span = Math.max(0.25f, beat.fovKeys().length * 0.05f);
        if (age >= span) {
            return 0f;
        }
        float t = age / span;
        return (float) Math.sin(t * Math.PI);
    }

    private float ageSeconds() {
        return (System.nanoTime() - startedAt) / 1_000_000_000f;
    }
}
