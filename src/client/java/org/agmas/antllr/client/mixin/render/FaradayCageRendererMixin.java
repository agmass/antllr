package org.agmas.antllr.client.mixin.render;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.AntllrItems;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.holo.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LivingEntityRenderer.class)
public abstract class FaradayCageRendererMixin extends EntityRenderer<Entity> {
    @Shadow
    protected EntityModel<Entity> model;

    protected FaradayCageRendererMixin(EntityRendererFactory.Context ctx) {
        super(ctx);
    }
    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at=@At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;pop()V", shift = At.Shift.BEFORE))
    void faradayCageRenderer(LivingEntity livingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo ci) {
        if (livingEntity instanceof PlayerEntity player) {
            if (model instanceof PlayerEntityModel<?> playerModel) {
                if (player.getInventory().armor.getLast().isOf(AntllrItems.FARADAY_CAGE_SUIT)) {
                    matrixStack.push();
                    VertexConsumer faradayCageTexture = vertexConsumerProvider.getBuffer(RenderLayer.getEntityTranslucent(Identifier.of(Antllr.MOD_ID, "textures/misc/faradaycageskin.png")));

                    // turn all the parts back on
                    playerModel.body.visible = true;
                    playerModel.jacket.visible = true;

                    playerModel.rightSleeve.visible = true;
                    playerModel.leftSleeve.visible = true;
                    playerModel.rightPants.visible = true;
                    playerModel.leftPants.visible = true;

                    playerModel.rightArm.visible = true;
                    playerModel.leftArm.visible = true;
                    playerModel.rightLeg.visible = true;
                    playerModel.leftLeg.visible = true;

                    playerModel.head.xScale = 1f;
                    playerModel.head.yScale = 1f;
                    playerModel.head.zScale = 1f;
                    playerModel.hat.xScale = 1f;
                    playerModel.hat.yScale = 1f;
                    playerModel.hat.zScale = 1f;


                    // inner layer
                    playerModel.leftArm.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.rightArm.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.leftLeg.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.rightLeg.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.body.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    // outer layer
                    playerModel.jacket.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.leftSleeve.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.rightSleeve.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.leftPants.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.rightPants.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);

                    // head (shifted down)
                    playerModel.head.pivotY += 0.5f;
                    playerModel.hat.pivotY += 0.5f;
                    playerModel.head.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.hat.render(matrixStack, faradayCageTexture, i, OverlayTexture.DEFAULT_UV);
                    playerModel.head.pivotY -= 0.5f;
                    playerModel.hat.pivotY -= 0.5f;

                    matrixStack.pop();
                }
            }
        }
    }
    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at=@At(value = "HEAD"))
    void dontRenderLimbs(LivingEntity livingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo ci) {
        if (livingEntity instanceof PlayerEntity player) {
            if (model instanceof PlayerEntityModel<?> playerModel) {
                if (player.getInventory().armor.getLast().isOf(AntllrItems.FARADAY_CAGE_SUIT)) {
                    playerModel.body.visible = false;
                    playerModel.jacket.visible = false;

                    playerModel.rightSleeve.visible = false;
                    playerModel.leftSleeve.visible = false;
                    playerModel.rightPants.visible = false;
                    playerModel.leftPants.visible = false;

                    playerModel.rightArm.visible = false;
                    playerModel.leftArm.visible = false;
                    playerModel.rightLeg.visible = false;
                    playerModel.leftLeg.visible = false;

                    // smol head so it fits int he armor
                    playerModel.head.xScale = 0.75f;
                    playerModel.head.yScale = 0.75f;
                    playerModel.head.zScale = 0.75f;
                    playerModel.hat.xScale = 0.65f;
                    playerModel.hat.yScale = 0.65f;
                    playerModel.hat.zScale = 0.65f;
                }
            }
        }
    }
}
