package org.agmas.antllr.client.mixin.glitches;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.antllr.components.EMPZoneWorldComponent;
import org.agmas.antllr.components.GlitchComponent;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WorldRenderer.class)
public class NoCloudRenderMixin {
    @WrapMethod(method = "renderClouds")
    void stopItemUse(MatrixStack matrices, Matrix4f matrix4f, Matrix4f matrix4f2, float tickDelta, double cameraX, double cameraY, double cameraZ, Operation<Void> original) {
        matrices.push();
        if (EMPZoneWorldComponent.KEY.get(MinecraftClient.getInstance().world).emps.size() > 0) {
            matrices.scale(0,0,0);
            matrices.translate(-9999,-999,-999);
        }
        original.call(matrices,matrix4f,matrix4f2,tickDelta,cameraX,cameraY,cameraZ);
        matrices.pop();
    }
}
