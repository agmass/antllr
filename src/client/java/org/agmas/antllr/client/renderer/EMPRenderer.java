package org.agmas.antllr.client.renderer;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.minecraft.client.model.*;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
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
        RenderHelper.buildCuboid(vertexConsumers.getBuffer(RenderLayer.getSolid()),matrices,false, new Color(-1));
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
