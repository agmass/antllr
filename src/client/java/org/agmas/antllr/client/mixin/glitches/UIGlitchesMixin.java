package org.agmas.antllr.client.mixin.glitches;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.agmas.antllr.client.config.AntllrVars;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class UIGlitchesMixin {

    @Inject(method = "renderCrosshair", at = @At("HEAD"))
    public void antllr$uiGlitches(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {

        if (!AntllrVars.enabled() ) return;

        context.getMatrices().push();

        if (Math.random() > 0.98/ AntllrVars.distortionMultiplier()) {
            float scaleDistortionAmount = (float) (Math.random()-0.5) * 0.1f;
            context.getMatrices().scale(1+scaleDistortionAmount, 1+scaleDistortionAmount,0);
        }
        if (Math.random() > 0.98/AntllrVars.distortionMultiplier()) {
            float positionDistortionAmount = (float) (Math.random()-0.5) * 3f;
            context.getMatrices().translate(1+positionDistortionAmount, 1+positionDistortionAmount,0);
        }
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"))
    public void antllr$stopUiGlitches(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (!AntllrVars.enabled()) return;

        context.getMatrices().pop();

    }
}
