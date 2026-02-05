package org.agmas.antllr.client.mixin.glitches;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.random.Random;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.antllr.client.shaders.ShaderUtils;
import org.agmas.antllr.components.AntllrPlayerComponent;
import org.agmas.antllr.components.GlitchComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class GlitchHeartsMixin {

    @Shadow @Final private Random random;

    @WrapMethod(method = "renderHealthBar")
    public void antllr$uiGlitches(DrawContext context, PlayerEntity player, int x, int y, int lines, int regeneratingHeartIndex, float maxHealth, int lastHealth, int health, int absorption, boolean blinking, Operation<Void> original) {

        if ((MinecraftClient.getInstance().player != null && GlitchComponent.KEY.get(MinecraftClient.getInstance().player).empTicks >0)) {
            Random random = Random.create(Math.round(ShaderUtils.time * 4.0));
            original.call(context, player, x, y, lines, regeneratingHeartIndex, maxHealth, random.nextBetween(0, 20), random.nextBetween(0, 20), 0, false);
            return;
        }
        original.call(context,player,x,y,lines,regeneratingHeartIndex,maxHealth,lastHealth,health,absorption,blinking);
    }
    @WrapMethod(method = "drawHeart")
    public void antllr$uiGlitches(DrawContext context, InGameHud.HeartType type, int x, int y, boolean hardcore, boolean blinking, boolean half, Operation<Void> original) {


        if ((MinecraftClient.getInstance().player != null && GlitchComponent.KEY.get(MinecraftClient.getInstance().player).empTicks >0)) {
            Random random = Random.create(Math.round(ShaderUtils.time * 5.0) + x);
            original.call(context, InGameHud.HeartType.values()[random.nextBetween(0, 5)], x + random.nextBetween(-12, 12), y + random.nextBetween(-12, 12), random.nextBoolean(), random.nextBoolean(), random.nextBoolean());
        }
        original.call(context,type,x,y,hardcore,blinking,half);
    }
}
