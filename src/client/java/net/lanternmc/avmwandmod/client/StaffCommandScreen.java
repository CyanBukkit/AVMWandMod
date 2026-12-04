package net.lanternmc.avmwandmod.client;

import net.lanternmc.avmwandmod.item.CommandStaffItem;
import net.lanternmc.avmwandmod.network.SetStaffCommandPayload;
import net.lanternmc.avmwandmod.staff.CommandText;
import net.lanternmc.avmwandmod.staff.StaffComponents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

/**
 * Replaces the old LibGui command panel. B still opens it while a command staff is held.
 */
public class StaffCommandScreen extends Screen {
    private final Hand hand;
    private final boolean lapis;
    private TextFieldWidget field;

    public StaffCommandScreen(Hand hand, ItemStack stack) {
        super(Text.translatable(stack.getItem() instanceof CommandStaffItem command && command.lapis()
                ? "screen.avmwandmod.lapis"
                : "screen.avmwandmod.command"));
        this.hand = hand;
        this.lapis = stack.getItem() instanceof CommandStaffItem command && command.lapis();
        this.field = null;
    }

    public static StaffCommandScreen forHeld(net.minecraft.entity.player.PlayerEntity player) {
        ItemStack main = player.getMainHandStack();
        if (main.getItem() instanceof CommandStaffItem) {
            return new StaffCommandScreen(Hand.MAIN_HAND, main);
        }
        ItemStack off = player.getOffHandStack();
        if (off.getItem() instanceof CommandStaffItem) {
            return new StaffCommandScreen(Hand.OFF_HAND, off);
        }
        return null;
    }

    @Override
    protected void init() {
        int panelWidth = 280;
        int left = (this.width - panelWidth) / 2;
        ItemStack stack = held();
        this.field = new TextFieldWidget(this.textRenderer, left + 12, this.height / 2 - 8, panelWidth - 24, 20, Text.translatable("screen.avmwandmod.command_field"));
        this.field.setMaxLength(CommandText.MAX_LENGTH + 1);
        this.field.setText(CommandText.display(StaffComponents.command(stack)));
        this.addDrawableChild(this.field);
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("screen.avmwandmod.confirm"), button -> confirm())
                .dimensions(left + 12, this.height / 2 + 22, panelWidth - 24, 20)
                .build());
        this.setFocused(this.field);
        this.field.setFocused(true);
    }

    private void confirm() {
        if (this.client != null && this.client.getNetworkHandler() != null) {
            ClientPlayNetworking.send(new SetStaffCommandPayload(this.field.getText(), this.hand.ordinal()));
        }
        this.close();
    }

    private ItemStack held() {
        if (this.client == null || this.client.player == null) {
            return ItemStack.EMPTY;
        }
        return this.client.player.getStackInHand(this.hand);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xA0101014);
        int panelWidth = 280;
        int panelHeight = 118;
        int left = (this.width - panelWidth) / 2;
        int top = this.height / 2 - 52;
        int fill = this.lapis ? 0xF0101828 : 0xF0281014;
        int border = this.lapis ? 0xFF4C78FF : 0xFFE23A3A;
        context.fill(left, top, left + panelWidth, top + panelHeight, fill);
        context.fill(left, top, left + panelWidth, top + 2, border);
        context.fill(left, top + panelHeight - 2, left + panelWidth, top + panelHeight, border);
        context.fill(left, top, left + 2, top + panelHeight, border);
        context.fill(left + panelWidth - 2, top, left + panelWidth, top + panelHeight, border);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int top = this.height / 2 - 52;
        int border = this.lapis ? 0xFF4C78FF : 0xFFE23A3A;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, top + 10, border);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("screen.avmwandmod.warn"), this.width / 2, top + 24, 0xFFD0C4B0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
