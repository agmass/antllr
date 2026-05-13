package org.agmas.antllr.client.shaders;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.post.PostPipeline;
import foundry.veil.api.client.render.shader.program.ShaderProgram;
import foundry.veil.api.client.render.shader.uniform.ShaderUniform;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.client.config.AntllrVars;
import org.agmas.antllr.components.GlitchComponent;

public class ShaderUtils {

    public static final Identifier UI_SHADER = Identifier.of(Antllr.MOD_ID, "uidistortion");
    public static final Identifier STATIC_SHADER = Identifier.of(Antllr.MOD_ID, "static");
    public static final Identifier WAVY_SHADER = Identifier.of(Antllr.MOD_ID, "wavy");
    public static final Identifier GLITCH_GRENADE_SHADER = Identifier.of(Antllr.MOD_ID, "glitch_grenade");
    public static final Identifier GLITCH_GRENADE_NOSCAN_SHADER = Identifier.of(Antllr.MOD_ID, "glitch_grenade_noscan");
    public static final Identifier EMP_OUTLINE_SHADER = Identifier.of(Antllr.MOD_ID, "emp_outline");
    public static final Identifier GATEWAY_SHADER = Identifier.of(Antllr.MOD_ID, "gateway");
    public static float time = 0;
    public static float ticks = 0;

    public static void tick() {

        if (!AntllrVars.renderShaders()) {
            tickShaderless();
            return;
        }
        tickUIShader();
        tickGlitchGrenadeShader();
        tickStaticShader();
        tickEmpOutlineShader();

    }
    public static void tickEmpOutlineShader() {

        ShaderProgram shader = VeilRenderSystem.setShader(EMP_OUTLINE_SHADER);
        if (shader == null) return;

        ShaderUniform timeUniform = shader.getUniform("TIME");
        if (timeUniform != null) {
            timeUniform.setFloat(time * AntllrVars.distortionMultiplier());
        }
    }
    public static void tickGatewayShader() {

        ShaderProgram shader = VeilRenderSystem.setShader(GATEWAY_SHADER);
        if (shader == null) return;

        ShaderUniform timeUniform = shader.getUniform("STime");
        if (timeUniform != null) {
            timeUniform.setFloat(time * AntllrVars.distortionMultiplier());
        }
    }
    public static void tickGlitchGrenadeShader() {

        ShaderProgram shader = VeilRenderSystem.setShader(GLITCH_GRENADE_SHADER);
        if (shader == null) return;

        ShaderUniform timeUniform = shader.getUniform("STime");
        if (timeUniform != null) {
            timeUniform.setFloat(time * AntllrVars.distortionMultiplier());
        }

        shader = VeilRenderSystem.setShader(GLITCH_GRENADE_NOSCAN_SHADER);
        if (shader == null) return;

        timeUniform = shader.getUniform("STime");
        if (timeUniform != null) {
            timeUniform.setFloat(time * AntllrVars.distortionMultiplier());
        }
    }
    public static void tickShaderless() {
        if (MinecraftClient.getInstance().player != null) {
            GlitchComponent glitchComponent = GlitchComponent.KEY.get(MinecraftClient.getInstance().player);
            if (glitchComponent.glitchType == GlitchComponent.GlitchType.GLITCH_GRENADE.ordinal() || glitchComponent.glitchType == GlitchComponent.GlitchType.GATEWAY_TRANSPORT.ordinal()) {

            }
        }
    }
    public static void tickStaticShader() {
        if (VeilRenderSystem.renderer() != null && MinecraftClient.getInstance().player != null) {
            GlitchComponent glitchComponent = GlitchComponent.KEY.get(MinecraftClient.getInstance().player);
            if (glitchComponent.glitchType == GlitchComponent.GlitchType.GLITCH_GRENADE.ordinal()) {
                if (!VeilRenderSystem.renderer().getPostProcessingManager().isActive(STATIC_SHADER))
                    VeilRenderSystem.renderer().getPostProcessingManager().add(STATIC_SHADER);
            } else {
                if (VeilRenderSystem.renderer().getPostProcessingManager().isActive(STATIC_SHADER))
                    VeilRenderSystem.renderer().getPostProcessingManager().remove(STATIC_SHADER);
            }
            if (glitchComponent.glitchType == GlitchComponent.GlitchType.TEST_GLITCH.ordinal()) {
                if (!VeilRenderSystem.renderer().getPostProcessingManager().isActive(STATIC_SHADER))
                    VeilRenderSystem.renderer().getPostProcessingManager().add(STATIC_SHADER);
            } else {
                if (VeilRenderSystem.renderer().getPostProcessingManager().isActive(STATIC_SHADER))
                    VeilRenderSystem.renderer().getPostProcessingManager().remove(STATIC_SHADER);
            }

            ShaderProgram shader = VeilRenderSystem.setShader(STATIC_SHADER);
            if (shader == null) return;

            ShaderUniform timeUniform = shader.getUniform("TIME");
            if (timeUniform != null) {
                timeUniform.setFloat(time);
            }
            ShaderUniform opacityUniform = shader.getUniform("Opacity");
            if (opacityUniform != null) {
                opacityUniform.setFloat((float) glitchComponent.glitchTicks / GlitchComponent.GlitchType.GLITCH_GRENADE.glitchTime);
            }
        }



    }
    public static void tickWavyShader() {
        PostPipeline pipeline = VeilRenderSystem.renderer().getPostProcessingManager().getPipeline(WAVY_SHADER);
        if (MinecraftClient.getInstance().player != null && GlitchComponent.KEY.get(MinecraftClient.getInstance().player).empTicks > 0)
            VeilRenderSystem.renderer().getPostProcessingManager().runPipeline(pipeline);
        ShaderProgram shader = VeilRenderSystem.setShader(WAVY_SHADER);
        if (shader == null) return;

        ShaderUniform timeUniform = shader.getUniform("TIME");
        if (timeUniform != null) {
            if (AntllrVars.distortionMultiplierAffectsPostProcessing()) {
                timeUniform.setFloat(time * AntllrVars.distortionMultiplier());
            } else {
                timeUniform.setFloat(time);
            }
        }
    }
    public static void tickUIShader() {
        if (VeilRenderSystem.renderer() != null) {
            if (AntllrVars.enabled()) {
                if (!VeilRenderSystem.renderer().getPostProcessingManager().isActive(UI_SHADER))
                    VeilRenderSystem.renderer().getPostProcessingManager().add(UI_SHADER);
            } else {
                if (VeilRenderSystem.renderer().getPostProcessingManager().isActive(UI_SHADER))
                    VeilRenderSystem.renderer().getPostProcessingManager().remove(UI_SHADER);
            }
        }

        ShaderProgram shader = VeilRenderSystem.setShader(UI_SHADER);
        if (shader == null) return;

        ShaderUniform timeUniform = shader.getUniform("TIME");
        if (timeUniform != null) {
            if (AntllrVars.distortionMultiplierAffectsPostProcessing()) {
                timeUniform.setFloat(time * AntllrVars.distortionMultiplier());
            } else {
                timeUniform.setFloat(time);
            }
        }

        ShaderUniform healthRemainingUniform = shader.getUniform("healthRemaining");
        if (healthRemainingUniform != null && MinecraftClient.getInstance().player != null) {
            healthRemainingUniform.setFloat(Math.max(MinecraftClient.getInstance().player.getHealth(), 1) / MinecraftClient.getInstance().player.getMaxHealth());
            if (AntllrVars.distortionMultiplierAffectsPostProcessing())
                healthRemainingUniform.setFloat(healthRemainingUniform.getFloat() / AntllrVars.distortionMultiplier());
        }
    }
}
