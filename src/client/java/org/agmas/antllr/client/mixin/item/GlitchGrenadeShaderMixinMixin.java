package org.agmas.antllr.client.mixin.item;

import com.llamalad7.mixinextras.sugar.Local;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.AntllrItems;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.antllr.client.config.AntllrVars;
import org.agmas.antllr.components.AntllrPlayerComponent;
import org.agmas.antllr.components.GlitchComponent;
import org.agmas.holidaylib.client.HolidaylibClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderLayers.class)
public abstract class GlitchGrenadeShaderMixinMixin {


    @Inject(method = "getItemLayer", at = @At(value = "HEAD"), cancellable = true)
    private static void a(ItemStack stack, boolean direct, CallbackInfoReturnable<RenderLayer> cir) {
        if (stack.isOf(AntllrItems.GLITCH_GRENADE) || stack.isOf(AntllrItems.GATEWAY) || (MinecraftClient.getInstance().player != null && GlitchComponent.KEY.get(MinecraftClient.getInstance().player).empTicks >0)) {
            RenderLayer layer = VeilRenderType.get(Identifier.of(Antllr.MOD_ID, "glitch_grenade"), SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
            RenderLayer layer_entity = VeilRenderType.get(Identifier.of(Antllr.MOD_ID, "glitch_grenade_entity"), SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);

            cir.setReturnValue(HolidaylibClient.shaderFallbackLayer(direct ? layer_entity : layer, HolidaylibClient.translucentMaskedEmissiveRenderLayer(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)));
            cir.cancel();
        }
    }
}
