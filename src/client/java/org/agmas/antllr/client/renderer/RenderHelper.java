package org.agmas.antllr.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import foundry.veil.api.client.render.VeilRenderSystem;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.minecraft.block.Blocks;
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
import net.minecraft.util.math.*;
import net.minecraft.util.math.noise.PerlinNoiseSampler;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.World;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.client.mixin.accessor.WorldRendererAccessor;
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

    public static PerlinNoiseSampler perlinNoiseSampler = new PerlinNoiseSampler(net.minecraft.util.math.random.Random.create(1));
    public static void renderEMPMinecraft(MatrixStack matrixStack, Camera camera, EMPZoneWorldComponent.EMPData emp, VertexConsumerProvider consumerProvider, float tickDelta) {

        matrixStack.push();
        matrixStack.translate(-camera.getPos().x,-camera.getPos().y,-camera.getPos().z);
        matrixStack.translate(emp.pos.x,emp.pos.y,emp.pos.z);
        float tickTime = MinecraftClient.getInstance().world.getTime()+tickDelta;
        int frameDependantAmount = 100;
        if (MinecraftClient.getInstance().getCurrentFps() < 140) {
            frameDependantAmount = 50;
        } else if (MinecraftClient.getInstance().getCurrentFps() < 100) {
            frameDependantAmount = 30;
        } else if (MinecraftClient.getInstance().getCurrentFps() < 60) {
            frameDependantAmount = 10;
        }
        for (int i = 0; i < frameDependantAmount; i++) {
            float rtTickTime = tickTime + new Random(i).nextFloat()*400;
            Random longRandom = new Random(i+(int)(rtTickTime/100));

            float xDiff = (longRandom.nextFloat()-0.5f)*150f;
            float yDiff = (longRandom.nextFloat()*-10)+((rtTickTime%100)*0.4f);
            float zDiff = (longRandom.nextFloat()-0.5f)*150f;
            matrixStack.push();
            float angle = (longRandom.nextFloat()*360) + rtTickTime;
            float xFromAngle =  (float) (1f * Math.cos(angle));
            float yFromAngle = (float) (1f * Math.sin(angle));
            matrixStack.translate(MathHelper.lerp((rtTickTime%100)/100, xDiff, xFromAngle),-20+yDiff,MathHelper.lerp((rtTickTime%100)/100, zDiff, yFromAngle));
            float scale = longRandom.nextFloat()*3f;
            matrixStack.scale(scale,scale,scale);


            Vec3d start = emp.pos;
            start = start.add(MathHelper.lerp((rtTickTime%100)/100, xDiff, xFromAngle),-20+yDiff,MathHelper.lerp((rtTickTime%100)/100, zDiff, yFromAngle));
            if (((WorldRendererAccessor)MinecraftClient.getInstance().worldRenderer).antllr$frustum().isVisible(new Box(start, start.add(1,1,1)).expand(2))) {
                if (MinecraftClient.getInstance().world.getBlockState(new BlockPos((int)start.x,(int)start.y,(int)start.z)).isAir()) {
                    Random rotationLast = new Random(i + (int) ((rtTickTime / 5) - 1));
                    Random rotationCurrent = new Random(i + (int) ((rtTickTime / 5)));
                    matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(rtTickTime % 5, rotationLast.nextFloat() * 360, rotationCurrent.nextFloat() * 360)));
                    matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerp(rtTickTime % 5, rotationLast.nextFloat() * 360, rotationCurrent.nextFloat() * 360)));
                    matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.lerp(rtTickTime % 5, rotationLast.nextFloat() * 360, rotationCurrent.nextFloat() * 360)));


                    MinecraftClient.getInstance().getItemRenderer().renderItem(items.get(longRandom.nextInt(items.size() - 1)), ModelTransformationMode.NONE, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, matrixStack, consumerProvider, MinecraftClient.getInstance().world, -1);
                }
            }
            matrixStack.pop();
        }


        for (int i = 0; i < 16; i++) {
            matrixStack.push();
            tickTime = emp.age+tickDelta;
            float rtTickTime = tickTime + new Random(i).nextFloat()*400;
            Random longRandom = new Random(i+(int)(rtTickTime/100));

            float angle = ((i*15)*360) + (tickTime*0.01f);
            float xFromAngle = (float) (45f * Math.cos(angle));
            float yFromAngle = (float) (45f * Math.sin(angle));
            float height = (float) Math.sin(rtTickTime/100)*10;

            Vec3d start = emp.pos;
            Vec3d pos = emp.pos;
            start = start.add(xFromAngle,height+40,yFromAngle);
            if (((WorldRendererAccessor)MinecraftClient.getInstance().worldRenderer).antllr$frustum().isVisible(new Box(start, start.add(5,5,5)).expand(5))) {
                matrixStack.translate(xFromAngle, height + 40, yFromAngle);
                pos = pos.add(xFromAngle,height+40,yFromAngle);


                int widthInBlocks = longRandom.nextInt(2) + 4;
                int lengthInBlocks = longRandom.nextInt(2) + 4;
                for (int w = 0; w < widthInBlocks; w++) {
                    for (int l = 0; l < lengthInBlocks; l++) {
                        if (MinecraftClient.getInstance().player.getPos().distanceTo(start) > 45) {
                            if ((w > 0 && w < widthInBlocks - 1) && (l > 0 && l < lengthInBlocks - 1)) {
                                continue;
                            }
                        }
                        int heightInBlocks = Math.abs(longRandom.nextInt(2));
                        heightInBlocks += 3;
                        matrixStack.push();
                        matrixStack.translate(-(widthInBlocks / 2f), 0, -(lengthInBlocks / 2f));
                        Vec3d posStack1 = pos.add(-(widthInBlocks / 2f), 0, -(lengthInBlocks / 2f));

                        for (int j = 0; j < heightInBlocks; j++) {
                            if ((w > 0 && w < widthInBlocks - 1) && (l > 0 && l < lengthInBlocks - 1) && (j > 0 && j < heightInBlocks - 1)) {
                                continue;
                            }
                            matrixStack.push();
                            matrixStack.translate(w, -j, l);
                            Vec3d posStack2 = posStack1.add(w,-j,l);
                            BlockPos blockPos = new BlockPos((int) posStack2.x, (int) posStack2.y, (int) posStack2.z);

                            if (j == 0) {
                                MinecraftClient.getInstance().getBlockRenderManager().renderBlock(Blocks.GRASS_BLOCK.getDefaultState(), blockPos, MinecraftClient.getInstance().world, matrixStack, consumerProvider.getBuffer(RenderLayer.getCutout()), true, MinecraftClient.getInstance().world.random);

                                if (longRandom.nextFloat() > 0.8) {
                                    matrixStack.translate(0, 1, 0);
                                    MinecraftClient.getInstance().getBlockRenderManager().renderBlock(Blocks.SHORT_GRASS.getDefaultState(), blockPos, MinecraftClient.getInstance().world, matrixStack, consumerProvider.getBuffer(RenderLayer.getCutout()), true, MinecraftClient.getInstance().world.random);
                                }
                            } else if (j < 3) {
                                MinecraftClient.getInstance().getBlockRenderManager().renderBlock((j == 2 && longRandom.nextFloat() > 0.5) ? Blocks.STONE.getDefaultState() : Blocks.DIRT.getDefaultState(), blockPos, MinecraftClient.getInstance().world, matrixStack, consumerProvider.getBuffer(RenderLayer.getSolid()), true, MinecraftClient.getInstance().world.random);
                            } else {
                                MinecraftClient.getInstance().getBlockRenderManager().renderBlock(Blocks.STONE.getDefaultState(), blockPos, MinecraftClient.getInstance().world, matrixStack, consumerProvider.getBuffer(RenderLayer.getSolid()), true, MinecraftClient.getInstance().world.random);
                            }
                            matrixStack.pop();
                        }
                        matrixStack.pop();

                    }
                }
            }
            matrixStack.pop();

        }

        matrixStack.pop();

    }
    //static BlockPos somewhereReallyReallyFarAway = new BlockPos(999999,999999,99999999);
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
