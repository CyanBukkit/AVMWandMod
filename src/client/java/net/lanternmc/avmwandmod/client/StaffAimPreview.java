package net.lanternmc.avmwandmod.client;

import net.lanternmc.avmwandmod.item.CommandStaffItem;
import net.lanternmc.avmwandmod.item.EmptyStaffItem;
import net.lanternmc.avmwandmod.item.KingStaffItem;
import net.lanternmc.avmwandmod.staff.StaffCaster;
import net.lanternmc.avmwandmod.staff.StaffComponents;
import net.lanternmc.avmwandmod.staff.StaffMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

/**
 * Local aim markers so the create, erase, and surge modes read before the click lands.
 */
public final class StaffAimPreview {
    private StaffAimPreview() {
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        ClientWorld world = client.world;
        if (player == null || world == null || client.currentScreen != null) {
            return;
        }
        ItemStack stack = player.getMainHandStack();
        if (!(stack.getItem() instanceof KingStaffItem) && !(stack.getItem() instanceof CommandStaffItem) && !(stack.getItem() instanceof EmptyStaffItem)) {
            stack = player.getOffHandStack();
        }
        if (player.age % 2 != 0) {
            idleMote(world, player, stack);
        }
        if (!(stack.getItem() instanceof KingStaffItem) || player.age % 3 != 0) {
            return;
        }
        StaffMode mode = StaffComponents.mode(stack);
        switch (mode) {
            case ERASE -> eraseRing(world, player);
            case CREATE -> createMark(world, player);
            case SURGE -> surgeLine(world, player);
        }
    }

    private static void idleMote(ClientWorld world, ClientPlayerEntity player, ItemStack stack) {
        int color = switch (stack.getItem()) {
            case KingStaffItem ignored -> 0xFF7A18;
            case CommandStaffItem command when command.lapis() -> 0x3D6BFF;
            case CommandStaffItem ignored -> 0xE0233A;
            case EmptyStaffItem ignored -> 0xFF4D6A;
            default -> 0;
        };
        if (color == 0) {
            return;
        }
        Vec3d tip = player.getEyePos().add(player.getRotationVec(1.0f).multiply(0.55)).add(0.0, -0.25, 0.0);
        world.addParticleClient(new DustParticleEffect(color, 0.65f), tip.x, tip.y, tip.z, 0.0, 0.012, 0.0);
    }

    private static void eraseRing(ClientWorld world, ClientPlayerEntity player) {
        Vec3d center = aim(player, 16);
        DustParticleEffect dust = new DustParticleEffect(0xFF3A14, 1.05f);
        int points = 20;
        double radius = StaffCaster.ERASE_RADIUS + 0.2;
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0 * i) / points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            world.addParticleClient(dust, x, center.y + 0.08, z, 0.0, 0.01, 0.0);
        }
    }

    private static void createMark(ClientWorld world, ClientPlayerEntity player) {
        Vec3d center = aim(player, 8);
        world.addParticleClient(new DustParticleEffect(0xFFD36A, 0.9f), center.x, center.y, center.z, 0.0, 0.02, 0.0);
        world.addParticleClient(ParticleTypes.END_ROD, center.x, center.y + 0.2, center.z, 0.0, 0.01, 0.0);
    }

    private static void surgeLine(ClientWorld world, ClientPlayerEntity player) {
        Vec3d start = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0f);
        DustParticleEffect dust = new DustParticleEffect(0xFFB020, 0.7f);
        for (int i = 2; i <= 10; i++) {
            Vec3d point = start.add(look.multiply(i * 1.6));
            world.addParticleClient(dust, point.x, point.y, point.z, 0.0, 0.0, 0.0);
        }
    }

    private static Vec3d aim(ClientPlayerEntity player, int range) {
        HitResult hit = player.raycast(range, 1.0f, false);
        if (hit.getType() != HitResult.Type.MISS) {
            if (hit instanceof BlockHitResult blockHit) {
                return Vec3d.ofCenter(blockHit.getBlockPos());
            }
            return hit.getPos();
        }
        return player.getEyePos().add(player.getRotationVec(1.0f).multiply(range));
    }
}
