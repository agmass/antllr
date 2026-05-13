package org.agmas.antllr.client.renderer;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class SphereRender {

    public static void renderShape(MatrixStack stack, VertexConsumer consumer, Vector3fc dimensions) {
        float radius = dimensions.x();
        Matrix4f matrix4f = stack.peek().getPositionMatrix();

        for(int i = 0; i < 32; ++i) {
            for(int j = 0; j < 32; ++j) {
                Vector3f v1 = parametricSphere((float)Math.toRadians((double)((float)i * 11.25F)), (float)Math.toRadians((double)((float)j * 11.25F)), radius);
                Vector3f v2 = parametricSphere((float)Math.toRadians((double)((float)(i + 1) * 11.25F)), (float)Math.toRadians((double)((float)j * 11.25F)), radius);
                Vector3f v3 = parametricSphere((float)Math.toRadians((double)((float)i * 11.25F)), (float)Math.toRadians((double)((float)(j + 1) * 11.25F)), radius);
                Vector3f v4 = parametricSphere((float)Math.toRadians((double)((float)(i + 1) * 11.25F)), (float)Math.toRadians((double)((float)(j + 1) * 11.25F)), radius);
                consumer.vertex(matrix4f, v1.x(), v1.y(), v1.z()).color(0.15F, 0.15F, 1.0F, 1.0F).normal(0.0F, 1.0F, 0.0F).texture(0,0).light(LightmapTextureManager.MAX_LIGHT_COORDINATE);
                consumer.vertex(matrix4f, v2.x(), v2.y(), v2.z()).color(0.15F, 0.15F, 1.0F, 1.0F).normal(0.0F, 1.0F, 0.0F).texture(0,1).light(LightmapTextureManager.MAX_LIGHT_COORDINATE);
                consumer.vertex(matrix4f, v3.x(), v3.y(), v3.z()).color(0.15F, 0.15F, 1.0F, 1.0F).normal(0.0F, 1.0F, 0.0F).texture(1,0).light(LightmapTextureManager.MAX_LIGHT_COORDINATE);
                consumer.vertex(matrix4f, v4.x(), v4.y(), v4.z()).color(0.15F, 0.15F, 1.0F, 1.0F).normal(0.0F, 1.0F, 0.0F).texture(1,1).light(LightmapTextureManager.MAX_LIGHT_COORDINATE);
            }
        }

    }

    public static Vector3f parametricSphere(float u, float v, float r) {
        return new Vector3f(MathHelper.cos(u) * MathHelper.sin(v) * r, MathHelper.cos(v) * r, MathHelper.sin(u) * MathHelper.sin(v) * r);
    }
}
