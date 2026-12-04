package net.lanternmc.avmwandmod.item;

import net.lanternmc.avmwandmod.staff.StaffBeat;
import net.lanternmc.avmwandmod.staff.StaffCaster;
import net.lanternmc.avmwandmod.staff.StaffComponents;
import net.lanternmc.avmwandmod.staff.StaffFeedbackBus;
import net.lanternmc.avmwandmod.staff.StaffMode;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class KingStaffItem extends Item {
    public KingStaffItem(Settings settings) {
        super(settings.component(StaffComponents.MODE, StaffMode.CREATE.id()));
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return true;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user.isSpectator()) {
            return ActionResult.FAIL;
        }
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSneaking()) {
            if (world.isClient()) {
                StaffFeedbackBus.play(StaffBeat.CYCLE);
                return ActionResult.SUCCESS;
            }
            if (user instanceof ServerPlayerEntity serverPlayer) {
                StaffCaster.cycleKingMode(serverPlayer, stack);
            }
            return ActionResult.SUCCESS;
        }
        if (user.getItemCooldownManager().isCoolingDown(stack)) {
            return ActionResult.FAIL;
        }
        StaffMode mode = StaffComponents.mode(stack);
        if (world.isClient()) {
            StaffFeedbackBus.play(beat(mode));
            return ActionResult.SUCCESS;
        }
        if (user instanceof ServerPlayerEntity serverPlayer && world instanceof ServerWorld serverWorld) {
            StaffCaster.castKing(serverWorld, serverPlayer, stack);
            serverPlayer.getItemCooldownManager().set(stack, cooldown(mode));
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (player == null) {
            return ActionResult.PASS;
        }
        return use(context.getWorld(), player, context.getHand());
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.getEntityWorld() instanceof ServerWorld serverWorld) {
            StaffCaster.impact(serverWorld, target, 0xFF7A18);
            target.takeKnockback(0.35, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        StaffMode mode = StaffComponents.mode(stack);
        textConsumer.accept(Text.translatable("item.avmwandmod.creative.tooltip").formatted(Formatting.GOLD));
        textConsumer.accept(Text.translatable("item.avmwandmod.creative.mode", Text.translatable(mode.translationKey())).formatted(mode.color()));
        textConsumer.accept(Text.translatable("item.avmwandmod.creative.controls").formatted(Formatting.GRAY));
        textConsumer.accept(Text.translatable("item.avmwandmod.creative.warn").formatted(Formatting.DARK_RED));
    }

    private static StaffBeat beat(StaffMode mode) {
        return switch (mode) {
            case CREATE -> StaffBeat.CREATE;
            case ERASE -> StaffBeat.ERASE;
            case SURGE -> StaffBeat.SURGE;
        };
    }

    private static int cooldown(StaffMode mode) {
        return switch (mode) {
            case CREATE -> 8;
            case ERASE -> 36;
            case SURGE -> 12;
        };
    }
}
