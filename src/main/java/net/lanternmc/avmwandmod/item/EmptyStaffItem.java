package net.lanternmc.avmwandmod.item;

import net.lanternmc.avmwandmod.staff.StaffBeat;
import net.lanternmc.avmwandmod.staff.StaffCaster;
import net.lanternmc.avmwandmod.staff.StaffFeedbackBus;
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

public class EmptyStaffItem extends Item {
    public EmptyStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user.isSpectator() || cooling(user, hand)) {
            return ActionResult.FAIL;
        }
        if (world.isClient()) {
            StaffFeedbackBus.play(StaffBeat.EMPTY);
            return ActionResult.SUCCESS;
        }
        if (user instanceof ServerPlayerEntity serverPlayer && world instanceof ServerWorld serverWorld) {
            StaffCaster.castEmpty(serverWorld, serverPlayer);
            serverPlayer.getItemCooldownManager().set(user.getStackInHand(hand), 8);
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
            StaffCaster.impact(serverWorld, target, 0xFF4D6A);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        textConsumer.accept(Text.translatable("item.avmwandmod.red.tooltip").formatted(Formatting.RED));
        textConsumer.accept(Text.translatable("item.avmwandmod.red.hint").formatted(Formatting.GRAY));
    }

    private static boolean cooling(PlayerEntity user, Hand hand) {
        return user.getItemCooldownManager().isCoolingDown(user.getStackInHand(hand));
    }
}
