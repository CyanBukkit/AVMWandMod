package net.lanternmc.avmwandmod.staff;

import com.mojang.serialization.Codec;
import net.lanternmc.avmwandmod.AVMWandMod;
import net.minecraft.component.ComponentType;
import net.minecraft.item.ItemStack;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class StaffComponents {
    public static final ComponentType<String> COMMAND = ComponentType.<String>builder()
            .codec(Codec.STRING)
            .packetCodec(PacketCodecs.STRING)
            .build();

    public static final ComponentType<String> MODE = ComponentType.<String>builder()
            .codec(Codec.STRING)
            .packetCodec(PacketCodecs.STRING)
            .build();

    private StaffComponents() {
    }

    public static void register() {
        Registry.register(Registries.DATA_COMPONENT_TYPE, AVMWandMod.id("staff_command"), COMMAND);
        Registry.register(Registries.DATA_COMPONENT_TYPE, AVMWandMod.id("staff_mode"), MODE);
    }

    public static String command(ItemStack stack) {
        String stored = stack.get(COMMAND);
        return stored == null ? "" : stored;
    }

    public static void setCommand(ItemStack stack, String command) {
        stack.set(COMMAND, command);
    }

    public static StaffMode mode(ItemStack stack) {
        return StaffMode.byId(stack.get(MODE));
    }

    public static void setMode(ItemStack stack, StaffMode mode) {
        stack.set(MODE, mode.id());
    }
}
