package org.agmas.antllr.client.mixin.glitches;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import org.agmas.antllr.components.AntllrPlayerComponent;
import org.agmas.antllr.components.GlitchComponent;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightmapTextureManager.class)
public abstract class GlitchyLightmapMixin {

    @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lorg/joml/Vector3f;lerp(Lorg/joml/Vector3fc;F)Lorg/joml/Vector3f;", ordinal = 6))
    Vector3f b(Vector3f instance, Vector3fc other, float t, Operation<Vector3f> original) {
        if (GlitchComponent.KEY.get(MinecraftClient.getInstance().player).empTicks > 0) {
            return original.call(instance,new Vector3f(0.5f,0f,1f),0.5f);
        }
        return original.call(instance,other,t);
    }

}
