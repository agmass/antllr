package org.agmas.antllr.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import foundry.veil.api.client.render.VeilRenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.components.EMPZoneWorldComponent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.awt.*;

public class RenderHelper {


    public static void buildCuboid(VertexConsumer buffer, MatrixStack matrixStack, boolean flipFaces, Color color) {
        // North
        buildFace(buffer,matrixStack,Direction.NORTH,flipFaces,color,1);

        // South
        buildFace(buffer,matrixStack,Direction.SOUTH,flipFaces,color,1);

        // Bottom
        buildFace(buffer,matrixStack,Direction.DOWN,flipFaces,color,1);

        // Top
        buildFace(buffer,matrixStack,Direction.UP,flipFaces,color,1);

        // East
        buildFace(buffer,matrixStack,Direction.EAST,flipFaces,color,1);

        // West
        buildFace(buffer,matrixStack,Direction.WEST,flipFaces,color,1);
    }
    public static void buildFace(VertexConsumer buffer, MatrixStack stack, Direction direction, boolean flipFaces, Color color, float width) {

        float min = 0;
        float max = 1;
        float minW = 0;
        float maxW = width;
        stack.push();
        if (!direction.equals(Direction.DOWN) && !direction.equals(Direction.UP))
            stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction.asRotation()), width/2, 0.5f, 0.5f);
        if (flipFaces) {
            min = 1;
            minW = width;
            maxW = 0;
            max = 0;
        }
        Matrix4f matrix4f = stack.peek().getPositionMatrix();
        if (direction.equals(Direction.DOWN)) {
            buffer.vertex(matrix4f, minW, min, min).color(color.getRGB()).texture(0, 0).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, maxW, min, min).color(color.getRGB()).texture(1f, 0).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, maxW, min, max).color(color.getRGB()).texture(1f, 1).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, minW, min, max).color(color.getRGB()).texture(0, 1).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
        } else if (direction.equals(Direction.UP)) {
            buffer.vertex(matrix4f, minW, max, min).color(color.getRGB()).texture(1f, 1).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, minW, max, max).color(color.getRGB()).texture(1f, 0).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, maxW, max, max).color(color.getRGB()).texture(0, 0).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, maxW, max, min).color(color.getRGB()).texture(0, 1).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
        } else {
            buffer.vertex(matrix4f, maxW, max, min).color(color.getRGB()).texture(1f, 1).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, maxW, min, min).color(color.getRGB()).texture(1f, 0).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, minW, min, min).color(color.getRGB()).texture(0, 0).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
            buffer.vertex(matrix4f, minW, max, min).color(color.getRGB()).texture(0, 1).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 0, 0).overlay(OverlayTexture.DEFAULT_UV);
        }
        stack.pop();
    }


    public static void renderEMPMinecraft(MatrixStack matrixStack, Camera camera, EMPZoneWorldComponent.EMPData emp, VertexConsumerProvider consumerProvider, float tickDelta) {

        matrixStack.push();
        matrixStack.translate(-camera.getPos().x,-camera.getPos().y,-camera.getPos().z);
        matrixStack.translate(emp.pos.x,emp.pos.y,emp.pos.z);
        matrixStack.scale(100,100,100);
        MinecraftClient.getInstance().getItemRenderer().renderItem(Items.GOLDEN_APPLE.getDefaultStack(), ModelTransformationMode.GUI,LightmapTextureManager.MAX_LIGHT_COORDINATE,-1,matrixStack, consumerProvider,MinecraftClient.getInstance().world, -1);
        matrixStack.pop();
    }
    public static void renderEMP(foundry.veil.api.client.render.MatrixStack matrixStack, Camera camera, EMPZoneWorldComponent.EMPData emp, float tickDelta) {
        World world = MinecraftClient.getInstance().world;
        matrixStack.toPoseStack().push();

        matrixStack.toPoseStack().pop();

        matrixStack.toPoseStack().push();

        matrixStack.toPoseStack().translate(-camera.getPos().x,-camera.getPos().y,-camera.getPos().z);
        matrixStack.toPoseStack().translate(emp.pos.x,emp.pos.y,emp.pos.z);
        matrixStack.toPoseStack().scale(40,40,40);
        matrixStack.toPoseStack().translate(0,-0.5,0);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer;
        buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT);

        empRenderLayer();
        SphereRender.renderShape(matrixStack.toPoseStack(),buffer,new Vector3f(1,0,0));
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.setShaderColor(1,1,1,1);

        matrixStack.toPoseStack().pop();
    }

    public static void empRenderLayer() {
        RenderSystem.setShaderColor(1,1,1,0.85f);
        VeilRenderSystem.setShader(Identifier.of(Antllr.MOD_ID,"emp_outline"));
        RenderSystem.enableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.colorMask(true,true,true,true);
        RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
    }
}
