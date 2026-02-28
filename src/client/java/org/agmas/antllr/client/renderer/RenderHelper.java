package org.agmas.antllr.client.renderer;

import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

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
    public static void buildCuboid(VertexConsumer buffer, foundry.veil.api.client.render.MatrixStack matrixStack, boolean flipFaces, Color color) {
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
    public static void buildFace(VertexConsumer buffer, foundry.veil.api.client.render.MatrixStack stack, Direction direction, boolean flipFaces, Color color, float width) {

        float min = 0;
        float max = 1;
        float minW = 0;
        float maxW = width;
        stack.toPoseStack().push();
        if (!direction.equals(Direction.DOWN) && !direction.equals(Direction.UP))
            stack.toPoseStack().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction.asRotation()), width/2, 0.5f, 0.5f);
        if (flipFaces) {
            min = 1;
            minW = width;
            maxW = 0;
            max = 0;
        }
        Matrix4f matrix4f = stack.toPoseStack().peek().getPositionMatrix();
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
        stack.toPoseStack().pop();
    }
}
