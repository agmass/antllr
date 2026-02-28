package org.agmas.antllr.client.renderer;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.minecraft.client.model.*;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.antllr.entities.EMPEntity;
import org.agmas.antllr.entities.GatewayEntity;
import org.agmas.holidaylib.client.HolidaylibClient;

import java.awt.*;

public class EMPRenderer extends EntityRenderer<EMPEntity> {


    public EMPRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(EMPEntity entity) {
        return null;
    }

    @Override
    public void render(EMPEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        float rpm = 360f/20f;
        matrices.translate(-0.5,-0.5,-0.5);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((entity.age + tickDelta)*rpm), 0.375f,0.375f,0.375f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((entity.age + tickDelta)*rpm), 0.375f,0.375f,0.375f);
        matrices.scale(0.75f,0.75f,0.75f);
        RenderHelper.buildCuboid(vertexConsumers.getBuffer(HolidaylibClient.translucentMaskedEmissiveRenderLayer(Identifier.of(Antllr.MOD_ID, "textures/misc/cubeo.png"))),matrices,false, new Color(-1));
        matrices.pop();
        if (entity.getRandom().nextBetween(0,2) == 0) {
            float dispersion = 1.25f;
            float xRandom = (entity.getRandom().nextFloat()*dispersion) - (dispersion/2);
            float yRandom = (entity.getRandom().nextFloat()*dispersion) - (dispersion/2);
            float zRandom = (entity.getRandom().nextFloat()*dispersion) - (dispersion/2);
            entity.getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, entity.getX()+xRandom,entity.getY()+yRandom,entity.getZ()+zRandom,0,0,0);
        }
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
