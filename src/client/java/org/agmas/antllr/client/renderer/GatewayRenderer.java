package org.agmas.antllr.client.renderer;

import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.antllr.client.config.AntllrVars;
import org.agmas.antllr.entities.GatewayEntity;
import org.agmas.holidaylib.client.HolidaylibClient;

public class GatewayRenderer extends EntityRenderer<GatewayEntity> {

    private static final Identifier TEXTURE = Identifier.of(Antllr.MOD_ID, "textures/entity/gateway.png");
    public static GatewayModel gatewayModel;

    public GatewayRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        gatewayModel = new GatewayModel(ctx.getPart(AntllrClient.GATEWAY_LAYER));
    }

    @Override
    public Identifier getTexture(GatewayEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(GatewayEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.translate(0.5f,0f,-0.5f);
        gatewayModel.renderCore(matrices, vertexConsumers.getBuffer(RenderLayer.getEntitySolid(TEXTURE)),light,0,-1);
        gatewayModel.render(matrices, vertexConsumers.getBuffer(HolidaylibClient.shaderFallbackLayer(VeilRenderType.get(Identifier.of(Antllr.MOD_ID, "gateway_entity"), TEXTURE), HolidaylibClient.solidEmissiveRenderLayer(TEXTURE))), light, 0, -1);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
