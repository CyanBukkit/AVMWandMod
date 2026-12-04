package net.lanternmc.avmwandmod.staff;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Original staff actions for this mod. The create-block staff builds a small plate,
 * erases a sphere of blocks, or fires an orange beam. Command staffs run one stored
 * command as the player who is holding them.
 */
public final class StaffCaster {
    public static final int ERASE_RADIUS = 4;
    private static final int CREATE_RANGE = 8;
    private static final int ERASE_RANGE = 16;
    private static final int SURGE_RANGE = 22;
    private static final int EMPTY_RANGE = 9;

    private static final int COLOR_ORANGE = 0xFF7A18;
    private static final int COLOR_GOLD = 0xFFD36A;
    private static final int COLOR_RED = 0xE0233A;
    private static final int COLOR_LAPIS = 0x3D6BFF;

    private StaffCaster() {
    }

    public static void cycleKingMode(ServerPlayerEntity player, ItemStack stack) {
        StaffMode next = StaffComponents.mode(stack).next();
        StaffComponents.setMode(stack, next);
        player.sendMessage(Text.translatable("message.avmwandmod.mode", Text.translatable(next.translationKey()))
                .formatted(next.color()), true);
        play(player.getEntityWorld(), player.getX(), player.getEyeY(), player.getZ(),
                SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.45f, 1.4f);
    }

    public static void castEmpty(ServerWorld world, ServerPlayerEntity player) {
        beam(world, player, EMPTY_RANGE, 3.0f, COLOR_RED, false);
        dustBurst(world, player.getEyePos().add(player.getRotationVec(1.0f).multiply(1.2)), COLOR_RED, 10, 0.15);
        play(world, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.ITEM_FIRECHARGE_USE, 0.45f, 1.6f);
    }

    public static void castKing(ServerWorld world, ServerPlayerEntity player, ItemStack stack) {
        switch (StaffComponents.mode(stack)) {
            case CREATE -> create(world, player);
            case ERASE -> erase(world, player);
            case SURGE -> surge(world, player);
        }
    }

    public static void castCommand(ServerWorld world, ServerPlayerEntity player, ItemStack stack, boolean lapis) {
        String command = CommandText.sanitize(StaffComponents.command(stack));
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d origin = player.getEyePos().add(look.multiply(0.8));
        if (command.isEmpty()) {
            player.sendMessage(Text.translatable("message.avmwandmod.no_command").formatted(Formatting.RED), true);
            dustBurst(world, origin, lapis ? COLOR_LAPIS : COLOR_RED, 8, 0.2);
            play(world, origin.x, origin.y, origin.z, SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), 0.5f, 0.6f);
            return;
        }

        if (lapis) {
            ring(world, origin, COLOR_LAPIS, 1.6, 18);
            column(world, origin, COLOR_LAPIS, 6);
            play(world, origin.x, origin.y, origin.z, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, 0.8f, 1.25f);
        } else {
            dustBurst(world, origin, COLOR_RED, 16, 0.35);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, origin.x, origin.y, origin.z, 8, 0.2, 0.2, 0.2, 0.05);
            play(world, origin.x, origin.y, origin.z, SoundEvents.BLOCK_BEACON_POWER_SELECT, 0.7f, 1.5f);
        }

        MinecraftServer server = player.getEntityWorld().getServer();
        if (server != null) {
            server.getCommandManager().parseAndExecute(player.getCommandSource(), command);
        }
    }

    public static void storeCommand(ServerPlayerEntity player, Hand hand, String raw) {
        ItemStack stack = player.getStackInHand(hand);
        if (!(stack.getItem() instanceof net.lanternmc.avmwandmod.item.CommandStaffItem)) {
            player.sendMessage(Text.translatable("message.avmwandmod.need_command_staff").formatted(Formatting.RED), true);
            return;
        }
        String command = CommandText.sanitize(raw);
        StaffComponents.setCommand(stack, command);
        if (command.isEmpty()) {
            player.sendMessage(Text.translatable("message.avmwandmod.command_cleared").formatted(Formatting.GRAY), false);
        } else {
            player.sendMessage(Text.translatable("message.avmwandmod.command_set", CommandText.display(command))
                    .formatted(Formatting.AQUA), false);
        }
    }

    private static void create(ServerWorld world, ServerPlayerEntity player) {
        HitResult hit = player.raycast(CREATE_RANGE, 1.0f, false);
        BlockPos origin;
        Direction axisFace;
        if (hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult blockHit) {
            BlockPos clicked = blockHit.getBlockPos();
            BlockState clickedState = world.getBlockState(clicked);
            origin = clickedState.isReplaceable() ? clicked : clicked.offset(blockHit.getSide());
            axisFace = blockHit.getSide();
        } else {
            Vec3d end = player.getEyePos().add(player.getRotationVec(1.0f).multiply(CREATE_RANGE));
            origin = BlockPos.ofFloored(end);
            axisFace = Direction.UP;
        }

        Direction.Axis axis = axisFace.getAxis();
        int placed = 0;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos pos = switch (axis) {
                    case X -> origin.add(0, a, b);
                    case Y -> origin.add(a, 0, b);
                    case Z -> origin.add(a, b, 0);
                };
                if (!world.isInBuildLimit(pos) || !player.canModifyAt(world, pos)) {
                    continue;
                }
                BlockState state = world.getBlockState(pos);
                if (!state.isAir() && !state.isReplaceable()) {
                    continue;
                }
                BlockState place = (a == 0 && b == 0)
                        ? Blocks.GOLD_BLOCK.getDefaultState()
                        : Blocks.ORANGE_CONCRETE.getDefaultState();
                world.setBlockState(pos, place);
                placed++;
            }
        }
        Vec3d at = Vec3d.ofCenter(origin);
        dustBurst(world, at, COLOR_ORANGE, 18, 0.45);
        dustBurst(world, at, COLOR_GOLD, 8, 0.2);
        world.spawnParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 6, 0.3, 0.3, 0.3, 0.02);
        play(world, at.x, at.y, at.z, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.9f, 0.8f);
        play(world, at.x, at.y, at.z, SoundEvents.BLOCK_STONE_PLACE, 0.7f, 1.1f);
        if (placed == 0) {
            player.sendMessage(Text.translatable("message.avmwandmod.no_room").formatted(Formatting.GRAY), true);
        }
    }

    private static void erase(ServerWorld world, ServerPlayerEntity player) {
        BlockPos center = aimedBlock(player, ERASE_RANGE);
        int broken = 0;
        int radius = ERASE_RADIUS;
        int radiusSq = radius * radius;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z > radiusSq) {
                        continue;
                    }
                    BlockPos pos = center.add(x, y, z);
                    if (!world.isInBuildLimit(pos) || !player.canModifyAt(world, pos)) {
                        continue;
                    }
                    BlockState state = world.getBlockState(pos);
                    if (!canErase(world, pos, state)) {
                        continue;
                    }
                    world.breakBlock(pos, true, player, 512);
                    broken++;
                }
            }
        }
        Vec3d at = Vec3d.ofCenter(center);
        world.spawnParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 3, 0.4, 0.4, 0.4, 0.0);
        world.spawnParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 24, 1.2, 1.2, 1.2, 0.04);
        dustBurst(world, at, COLOR_ORANGE, 30, 1.1);
        play(world, at.x, at.y, at.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.55f, 1.35f);
        play(world, at.x, at.y, at.z, SoundEvents.BLOCK_BEACON_DEACTIVATE, 0.8f, 0.7f);
        if (broken == 0) {
            player.sendMessage(Text.translatable("message.avmwandmod.erase_nothing").formatted(Formatting.GRAY), true);
        }
    }

    private static void surge(ServerWorld world, ServerPlayerEntity player) {
        beam(world, player, SURGE_RANGE, 8.0f, COLOR_ORANGE, true);
        Vec3d end = player.getEyePos().add(player.getRotationVec(1.0f).multiply(SURGE_RANGE));
        HitResult hit = player.raycast(SURGE_RANGE, 1.0f, false);
        if (hit.getType() != HitResult.Type.MISS) {
            end = hit.getPos();
        }
        dustBurst(world, end, COLOR_ORANGE, 20, 0.35);
        world.spawnParticles(ParticleTypes.SWEEP_ATTACK, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        world.spawnParticles(ParticleTypes.FLAME, end.x, end.y, end.z, 12, 0.2, 0.2, 0.2, 0.03);
        play(world, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.ENTITY_BLAZE_SHOOT, 0.7f, 0.85f);
        play(world, end.x, end.y, end.z, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.8f, 0.7f);
    }

    private static void beam(ServerWorld world, ServerPlayerEntity player, int range, float damage, int color, boolean ignite) {
        Vec3d start = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d end = start.add(look.multiply(range));
        DustParticleEffect dust = new DustParticleEffect(color, 1.15f);
        int steps = range * 2;
        for (int i = 1; i <= steps; i++) {
            Vec3d point = start.add(look.multiply(i * (range / (double) steps)));
            world.spawnParticles(dust, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.0);
            if (i % 3 == 0) {
                world.spawnParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 1, 0.01, 0.01, 0.01, 0.0);
            }
        }
        Box box = new Box(start, end).expand(1.15);
        for (Entity entity : world.getOtherEntities(player, box, candidate -> candidate instanceof LivingEntity && candidate.isAlive() && !candidate.isSpectator())) {
            Vec3d body = entity.getEntityPos().add(0, entity.getHeight() * 0.5, 0);
            if (distanceToSegment(body, start, end) > 1.2) {
                continue;
            }
            entity.damage(world, world.getDamageSources().playerAttack(player), damage);
            if (entity instanceof LivingEntity living) {
                living.takeKnockback(0.65, -look.x, -look.z);
                if (ignite && !(entity instanceof PlayerEntity)) {
                    living.setOnFireFor(1.5f);
                }
            }
        }
    }

    private static BlockPos aimedBlock(PlayerEntity player, int range) {
        HitResult hit = player.raycast(range, 1.0f, false);
        if (hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult blockHit) {
            return blockHit.getBlockPos();
        }
        return BlockPos.ofFloored(player.getEyePos().add(player.getRotationVec(1.0f).multiply(range)));
    }

    private static boolean canErase(World world, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return false;
        }
        if (state.getHardness(world, pos) < 0.0f) {
            return false;
        }
        return state.getFluidState().isEmpty() || state.isSolidBlock(world, pos);
    }

    private static void dustBurst(ServerWorld world, Vec3d at, int color, int count, double spread) {
        world.spawnParticles(new DustParticleEffect(color, 1.35f), at.x, at.y, at.z, count, spread, spread, spread, 0.02);
    }

    private static void ring(ServerWorld world, Vec3d center, int color, double radius, int points) {
        DustParticleEffect dust = new DustParticleEffect(color, 1.2f);
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0 * i) / points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            world.spawnParticles(dust, x, center.y, z, 1, 0.02, 0.05, 0.02, 0.0);
            world.spawnParticles(ParticleTypes.END_ROD, x, center.y + 0.15, z, 1, 0.0, 0.01, 0.0, 0.0);
        }
    }

    private static void column(ServerWorld world, Vec3d origin, int color, int height) {
        DustParticleEffect dust = new DustParticleEffect(color, 1.0f);
        for (int i = 0; i < height; i++) {
            world.spawnParticles(dust, origin.x, origin.y + i * 0.35, origin.z, 2, 0.08, 0.05, 0.08, 0.01);
        }
    }

    private static void play(ServerWorld world, double x, double y, double z, net.minecraft.sound.SoundEvent sound, float volume, float pitch) {
        world.playSound(null, x, y, z, sound, SoundCategory.PLAYERS, volume, pitch);
    }

    private static double distanceToSegment(Vec3d point, Vec3d start, Vec3d end) {
        Vec3d span = end.subtract(start);
        double lengthSquared = span.lengthSquared();
        if (lengthSquared < 1.0e-6) {
            return point.distanceTo(start);
        }
        double t = point.subtract(start).dotProduct(span) / lengthSquared;
        t = Math.max(0.0, Math.min(1.0, t));
        return point.distanceTo(start.add(span.multiply(t)));
    }

    public static void impact(ServerWorld world, LivingEntity target, int color) {
        Vec3d at = target.getEntityPos().add(0, target.getHeight() * 0.6, 0);
        world.spawnParticles(new DustParticleEffect(color, 1.1f), at.x, at.y, at.z, 8, 0.2, 0.25, 0.2, 0.02);
        world.spawnParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 4, 0.15, 0.15, 0.15, 0.1);
    }
}
