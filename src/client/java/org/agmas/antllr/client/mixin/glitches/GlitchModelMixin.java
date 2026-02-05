package org.agmas.antllr.client.mixin.glitches;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.antllr.components.AntllrPlayerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class GlitchModelMixin {

    @Inject(method = "setModelPose", at = @At("TAIL"))
    public void antllr$uiGlitches(AbstractClientPlayerEntity player, CallbackInfo ci, @Local PlayerEntityModel<AbstractClientPlayerEntity> playerEntityModel) {
        if (!AntllrPlayerComponent.KEY.get(player).enabled && !AntllrClient.forcedAntllrSkin.contains(player.getUuid())) return;

        if (!player.isSpectator()) {
            playerEntityModel.setVisible(true);

            if (Math.random() > 0.98) {
                playerEntityModel.getRandomPart(MinecraftClient.getInstance().player.getRandom()).visible = false;
            }
        }

    }
}
