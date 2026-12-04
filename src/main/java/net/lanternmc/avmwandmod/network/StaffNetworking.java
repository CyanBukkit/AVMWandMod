package net.lanternmc.avmwandmod.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.lanternmc.avmwandmod.item.KingStaffItem;
import net.lanternmc.avmwandmod.staff.StaffCaster;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;

public final class StaffNetworking {
    private StaffNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(SetStaffCommandPayload.ID, SetStaffCommandPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CycleStaffModePayload.ID, CycleStaffModePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SetStaffCommandPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            Hand hand = payload.hand() == Hand.OFF_HAND.ordinal() ? Hand.OFF_HAND : Hand.MAIN_HAND;
            StaffCaster.storeCommand(player, hand, payload.command());
        });

        ServerPlayNetworking.registerGlobalReceiver(CycleStaffModePayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            ItemStack main = player.getMainHandStack();
            ItemStack off = player.getOffHandStack();
            if (main.getItem() instanceof KingStaffItem) {
                StaffCaster.cycleKingMode(player, main);
            } else if (off.getItem() instanceof KingStaffItem) {
                StaffCaster.cycleKingMode(player, off);
            }
        });
    }
}
