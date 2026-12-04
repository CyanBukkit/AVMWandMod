package net.lanternmc.avmwandmod.mixin;

import net.lanternmc.avmwandmod.client.StaffVisuals;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("TAIL"))
    private void avmwandmod$shake(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        StaffVisuals.get().applyShake(matrices);
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void avmwandmod$fov(Camera camera, float tickProgress, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        float offset = StaffVisuals.get().fovOffset();
        if (offset != 0.0f && changingFov) {
            cir.setReturnValue(cir.getReturnValue() + offset);
        }
    }
}
