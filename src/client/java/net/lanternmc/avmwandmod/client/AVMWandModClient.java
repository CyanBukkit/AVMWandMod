package net.lanternmc.avmwandmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.lanternmc.avmwandmod.AVMWandMod;
import net.lanternmc.avmwandmod.item.KingStaffItem;
import net.lanternmc.avmwandmod.network.CycleStaffModePayload;
import net.lanternmc.avmwandmod.staff.StaffBeat;
import net.lanternmc.avmwandmod.staff.StaffFeedbackBus;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class AVMWandModClient implements ClientModInitializer {
    public static KeyBinding openCommand;
    public static KeyBinding cycleMode;

    @Override
    public void onInitializeClient() {
        StaffFeedbackBus.setClient(StaffVisuals.get());
        KeyBinding.Category category = KeyBinding.Category.create(AVMWandMod.id("staffs"));
        openCommand = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.avmwandmod.open_command",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                category
        ));
        cycleMode = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.avmwandmod.cycle_mode",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                category
        ));

        HudElementRegistry.addLast(AVMWandMod.id("staff_flash"), (context, tickCounter) -> StaffVisuals.get().renderFlash(context));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openCommand.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    StaffCommandScreen screen = StaffCommandScreen.forHeld(client.player);
                    if (screen != null) {
                        client.setScreen(screen);
                    }
                }
            }
            while (cycleMode.wasPressed()) {
                if (client.player != null && client.getNetworkHandler() != null) {
                    boolean holding = client.player.getMainHandStack().getItem() instanceof KingStaffItem
                            || client.player.getOffHandStack().getItem() instanceof KingStaffItem;
                    if (holding) {
                        StaffVisuals.get().play(StaffBeat.CYCLE);
                        ClientPlayNetworking.send(CycleStaffModePayload.INSTANCE);
                    }
                }
            }
            StaffAimPreview.tick(client);
        });
    }
}
