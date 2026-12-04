package net.lanternmc.avmwandmod.network;

import net.lanternmc.avmwandmod.AVMWandMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record CycleStaffModePayload() implements CustomPayload {
    public static final CycleStaffModePayload INSTANCE = new CycleStaffModePayload();
    public static final Id<CycleStaffModePayload> ID = new Id<>(AVMWandMod.id("cycle_mode"));
    public static final PacketCodec<RegistryByteBuf, CycleStaffModePayload> CODEC = PacketCodec.unit(INSTANCE);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
