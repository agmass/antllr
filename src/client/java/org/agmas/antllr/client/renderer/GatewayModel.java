package org.agmas.antllr.client.renderer;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.agmas.antllr.client.shaders.ShaderUtils;
import org.agmas.antllr.entities.GatewayEntity;
import org.joml.Quaternionf;

import java.awt.*;
import java.util.Random;

// Made with Blockbench 5.0.4
// Exported for Minecraft version 1.17+ for Yarn
// Paste this class into your mod and generate all required imports
public class GatewayModel extends EntityModel<GatewayEntity> {
	private final ModelPart blueCubes;
	private final ModelPart bb_main;
	public GatewayModel(ModelPart root) {
		this.blueCubes = root.getChild("blueCubes");
		this.bb_main = root.getChild("bb_main");
	}
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData blueCubes = modelPartData.addChild("blueCubes", ModelPartBuilder.create().uv(0, 24).cuboid(-9.0F, 14.0F, 3.0F, 6.0F, 6.0F, 6.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 1.0F, 0.0F));

		ModelPartData bb_main = modelPartData.addChild("bb_main", ModelPartBuilder.create().uv(0, 0).cuboid(-12.0F, -12.0F, 0.0F, 12.0F, 12.0F, 12.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
		return TexturedModelData.of(modelData, 64, 64);
	}
	@Override
	public void setAngles(GatewayEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
	}

	public void renderCore(MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, int color) {
		matrices.push();
		float scale = (float) Math.sin(ShaderUtils.time/10f)+1;
		scale *= 0.25f;
		matrices.scale(1+scale,1+scale,1+scale);
		Random random = new Random((long) Math.floor(ShaderUtils.time/2.0));
		matrices.translate(Math.sin(ShaderUtils.time+random.nextFloat(-200,200))*0.1f,Math.sin(ShaderUtils.time+random.nextFloat(-200,200))*0.1f,Math.sin(ShaderUtils.time+random.nextFloat(-200,200))*0.1f);
		bb_main.render(matrices, vertexConsumer, 0, 0, new Color(0, 0, 0, 255).getRGB());
		matrices.pop();
	}
	public void render(MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, int color) {

		float newTime = ShaderUtils.time;
		Random random = new Random((long) Math.floor(newTime/4.0));
		for (int i = 0; i < 32 + random.nextInt(0,8); i++) {
			float timeOffset = random.nextFloat(-100f,100f);
			float scaleRandom = (float) (random.nextFloat(-0.5f,0.5f) + (Math.sin(ShaderUtils.time+timeOffset)*0.1f));
			matrices.push();
			matrices.scale(1+scaleRandom ,1+scaleRandom,1+scaleRandom);
			matrices.translate(random.nextInt(-1,2) + (Math.sin(ShaderUtils.time+timeOffset)*0.05f),random.nextFloat(-2f,2f) + (Math.sin(ShaderUtils.time+timeOffset)*0.05f),random.nextInt(-1,2) + (Math.sin(ShaderUtils.time+timeOffset)*0.05f));
			blueCubes.render(matrices, vertexConsumer, light, overlay);
			matrices.pop();
		}


	}

}