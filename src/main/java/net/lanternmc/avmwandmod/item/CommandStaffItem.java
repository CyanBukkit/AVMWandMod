package net.lanternmc.avmwandmod.item;

import net.lanternmc.avmwandmod.staff.CommandText;
import net.lanternmc.avmwandmod.staff.StaffBeat;
import net.lanternmc.avmwandmod.staff.StaffCaster;
import net.lanternmc.avmwandmod.staff.StaffComponents;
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

public class CommandStaffItem extends Item {
    private final boolean lapis;

    public CommandStaffItem(Settings settings, boolean lapis) {
        super(settings.component(StaffComponents.COMMAND, ""));
        this.lapis = lapis;
    }

    public boolean lapis() {
        return lapis;
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return !StaffComponents.command(stack).isBlank();
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user.isSpectator()) {
            return ActionResult.FAIL;
        }
        ItemStack stack = user.getStackInHand(hand);
        if (user.getItemCooldownManager().isCoolingDown(stack)) {
            return ActionResult.FAIL;
        }
        if (world.isClient()) {
            boolean empty = StaffComponents.command(stack).isBlank();
            StaffFeedbackBus.play(empty ? StaffBeat.CYCLE : (lapis ? StaffBeat.LAPIS : StaffBeat.COMMAND));
            return ActionResult.SUCCESS;
        }
        if (user instanceof ServerPlayerEntity serverPlayer && world instanceof ServerWorld serverWorld) {
            StaffCaster.castCommand(serverWorld, serverPlayer, stack, lapis);
            int cooldown = StaffComponents.command(stack).isBlank() ? 8 : (lapis ? 20 : 14);
            serverPlayer.getItemCooldownManager().set(stack, cooldown);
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
            StaffCaster.impact(serverWorld, target, lapis ? 0x3D6BFF : 0xE0233A);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        String key = lapis ? "item.avmwandmod.lapiswand.tooltip" : "item.avmwandmod.commandblock.tooltip";
        textConsumer.accept(Text.translatable(key).formatted(lapis ? Formatting.BLUE : Formatting.RED));
        String command = StaffComponents.command(stack);
        if (command.isBlank()) {
            textConsumer.accept(Text.translatable("item.avmwandmod.command.empty").formatted(Formatting.GRAY));
        } else {
            textConsumer.accept(Text.literal(CommandText.display(command)).formatted(Formatting.AQUA));
        }
        textConsumer.accept(Text.translatable("item.avmwandmod.command.hint").formatted(Formatting.DARK_GRAY));
    }
}
