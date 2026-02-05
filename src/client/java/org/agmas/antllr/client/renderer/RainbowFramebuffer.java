package org.agmas.antllr.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.WindowFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Colors;

import java.util.Objects;

public class RainbowFramebuffer extends SimpleFramebuffer {

    public RainbowFramebuffer(int width, int height) {
        super(width, height,false,false);
    }

    @Override
    public void draw(int width, int height, boolean disableBlend) {
        GlStateManager._viewport(0,0,width,height);

        BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        bufferBuilder.color(Colors.RED);
        bufferBuilder.vertex(0.0F, 0.0F, 0.0F);
        bufferBuilder.color(Colors.RED);
        bufferBuilder.vertex(1.0F, 0.0F, 0.0F);
        bufferBuilder.color(Colors.RED);
        bufferBuilder.vertex(1.0F, 1.0F, 0.0F);
        bufferBuilder.color(Colors.RED);
        bufferBuilder.vertex(0.0F, 1.0F, 0.0F);
        bufferBuilder.color(Colors.RED);

        BufferRenderer.draw(bufferBuilder.end());
    }
}
