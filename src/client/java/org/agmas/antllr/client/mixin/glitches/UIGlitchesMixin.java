package org.agmas.antllr.client.mixin.glitches;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.agmas.antllr.client.config.AntllrVars;
import org.agmas.antllr.client.renderer.WindowEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class UIGlitchesMixin {

    @WrapMethod(method = "render")
    public void antllr$uiGlitches(DrawContext context, RenderTickCounter tickCounter, Operation<Void> original) {
        if (!AntllrVars.enabled()) {
            original.call(context,tickCounter);
            WindowEvents.renderEMPStartupAnimation(context,tickCounter);
            return;
        }

        context.getMatrices().push();

        if (Math.random() > 0.98/ AntllrVars.distortionMultiplier()) {
            float scaleDistortionAmount = (float) (Math.random()-0.5) * 0.1f;
            context.getMatrices().scale(1+scaleDistortionAmount, 1+scaleDistortionAmount,0);
        }
        if (Math.random() > 0.98/AntllrVars.distortionMultiplier()) {
            float positionDistortionAmount = (float) (Math.random()-0.5) * 3f;
            context.getMatrices().translate(1+positionDistortionAmount, 1+positionDistortionAmount,0);
        }

        original.call(context,tickCounter);
        context.getMatrices().pop();

        WindowEvents.renderEMPStartupAnimation(context,tickCounter);
    }
}
