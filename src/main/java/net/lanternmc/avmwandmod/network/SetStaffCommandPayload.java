package net.lanternmc.avmwandmod.network;

import net.lanternmc.avmwandmod.AVMWandMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SetStaffCommandPayload(String command, int hand) implements CustomPayload {
    public static final Id<SetStaffCommandPayload> ID = new Id<>(AVMWandMod.id("set_command"));
    public static final PacketCodec<RegistryByteBuf, SetStaffCommandPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.string(256),
            SetStaffCommandPayload::command,
            PacketCodecs.VAR_INT,
            SetStaffCommandPayload::hand,
            SetStaffCommandPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
