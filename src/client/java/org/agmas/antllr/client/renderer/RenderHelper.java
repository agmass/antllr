package org.agmas.antllr.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import foundry.veil.api.client.render.VeilRenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.components.EMPZoneWorldComponent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Random;
import org.joml.Vector3f;

import java.awt.*;
import java.util.List;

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

    static List<ItemStack> items = List.of(
            Items.GOLDEN_APPLE.getDefaultStack(),
            Items.NETHERITE_AXE.getDefaultStack(),
            Items.DIAMOND_HELMET.getDefaultStack(),
            Items.DIAMOND_CHESTPLATE.getDefaultStack(),
            Items.DIAMOND_LEGGINGS.getDefaultStack(),
            Items.DIAMOND_BOOTS.getDefaultStack(),
            Items.BOW.getDefaultStack(),
            Items.END_CRYSTAL.getDefaultStack(),
            Items.ENDER_EYE.getDefaultStack(),
            Items.ECHO_SHARD.getDefaultStack(),
            Items.CHEST.getDefaultStack(),
            Items.GOLD_BLOCK.getDefaultStack(),
            Items.GRASS_BLOCK.getDefaultStack(),
            Items.OAK_WOOD.getDefaultStack(),
            Items.STONE.getDefaultStack(),
            Items.MAGMA_BLOCK.getDefaultStack(),
            Items.TORCH.getDefaultStack()
    );

    public static void renderEMPMinecraft(MatrixStack matrixStack, Camera camera, EMPZoneWorldComponent.EMPData emp, VertexConsumerProvider consumerProvider, float tickDelta) {

        matrixStack.push();
        matrixStack.translate(-camera.getPos().x,-camera.getPos().y,-camera.getPos().z);
        matrixStack.translate(emp.pos.x,emp.pos.y,emp.pos.z);
        float tickTime = MinecraftClient.getInstance().player.age+tickDelta;
        for (int i = 0; i < 100; i++) {
            float rtTickTime = tickTime + new Random(i).nextFloat()*400;
            Random longRandom = new Random(i+(int)(rtTickTime/100));

            float xDiff = (longRandom.nextFloat()-0.5f)*150f;
            float yDiff = (longRandom.nextFloat()*-10)+((rtTickTime%100)*0.4f);
            float zDiff = (longRandom.nextFloat()-0.5f)*150f;
            matrixStack.push();
            float angle = (longRandom.nextFloat()*360) + rtTickTime;
            float xFromAngle = (float) (2f * Math.cos(angle));
            float yFromAngle = (float) (2f * Math.sin(angle));
            matrixStack.translate(MathHelper.lerp((rtTickTime%100)/100, xDiff, xFromAngle),-20+yDiff,MathHelper.lerp((rtTickTime%100)/100, zDiff, yFromAngle));
            float scale = longRandom.nextFloat()*3f;
            matrixStack.scale(scale,scale,scale);

            Random rotationLast = new Random(i+(int)((rtTickTime/5)-1));
            Random rotationCurrent = new Random(i+(int)((rtTickTime/5)));

            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(rtTickTime%5, rotationLast.nextFloat()*360, rotationCurrent.nextFloat()*360)));
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerp(rtTickTime%5, rotationLast.nextFloat()*360, rotationCurrent.nextFloat()*360)));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.lerp(rtTickTime%5, rotationLast.nextFloat()*360, rotationCurrent.nextFloat()*360)));


            MinecraftClient.getInstance().getItemRenderer().renderItem(items.get(longRandom.nextInt(items.size()-1)), ModelTransformationMode.NONE,LightmapTextureManager.MAX_LIGHT_COORDINATE,OverlayTexture.DEFAULT_UV,matrixStack, consumerProvider,MinecraftClient.getInstance().world, -1);
            matrixStack.pop();
        }

        matrixStack.pop();

        matrixStack.push();
        float rdBlocks = MinecraftClient.getInstance().options.getClampedViewDistance()*15;
        matrixStack.translate(-rdBlocks/2,-rdBlocks/2,-rdBlocks/2);
        matrixStack.scale(rdBlocks,rdBlocks,rdBlocks);
        VertexConsumer consumer = consumerProvider.getBuffer(RenderLayer.getEntitySolid(Identifier.of(Antllr.MOD_ID, "textures/enviornment/panorama_0.png")));
        buildFace(consumer,matrixStack,Direction.NORTH,true,Color.WHITE,1);

        consumer = consumerProvider.getBuffer(RenderLayer.getEntitySolid(Identifier.of(Antllr.MOD_ID, "textures/enviornment/panorama_1.png")));
        buildFace(consumer,matrixStack,Direction.EAST,true,Color.WHITE,1);
        consumer = consumerProvider.getBuffer(RenderLayer.getEntitySolid(Identifier.of(Antllr.MOD_ID, "textures/enviornment/panorama_2.png")));
        buildFace(consumer,matrixStack,Direction.SOUTH,true,Color.WHITE,1);
        consumer = consumerProvider.getBuffer(RenderLayer.getEntitySolid(Identifier.of(Antllr.MOD_ID, "textures/enviornment/panorama_3.png")));
        buildFace(consumer,matrixStack,Direction.WEST,true,Color.WHITE,1);
        consumer = consumerProvider.getBuffer(RenderLayer.getEntitySolid(Identifier.of(Antllr.MOD_ID, "textures/enviornment/panorama_4.png")));
        buildFace(consumer,matrixStack,Direction.UP,true,Color.WHITE,1);
        consumer = consumerProvider.getBuffer(RenderLayer.getEntitySolid(Identifier.of(Antllr.MOD_ID, "textures/enviornment/panorama_5.png")));
        buildFace(consumer,matrixStack,Direction.DOWN,true,Color.WHITE,1);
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
