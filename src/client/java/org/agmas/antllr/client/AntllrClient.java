package org.agmas.antllr.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.arguments.StringArgumentType;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.dynamicbuffer.DynamicBufferType;
import foundry.veil.api.client.render.post.uniform.FloatUniform;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import foundry.veil.api.client.render.shader.program.ShaderProgram;
import foundry.veil.api.client.render.shader.uniform.ShaderUniform;
import foundry.veil.api.event.VeilRenderLevelStageEvent;
import foundry.veil.api.quasar.emitters.shape.Cylinder;
import foundry.veil.api.quasar.emitters.shape.Sphere;
import foundry.veil.impl.client.render.dynamicbuffer.DynamicBufferManager;
import foundry.veil.platform.VeilEventPlatform;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.item.ItemGroups;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.AntllrEntities;
import org.agmas.antllr.AntllrItems;
import org.agmas.antllr.client.config.AntllrConfig;
import org.agmas.antllr.client.config.AntllrVars;
import org.agmas.antllr.client.renderer.*;
import org.agmas.antllr.client.shaders.ShaderUtils;
import org.agmas.antllr.components.AntllrPlayerComponent;
import org.agmas.antllr.components.EMPZoneWorldComponent;
import org.agmas.antllr.components.GlitchComponent;
import org.agmas.antllr.packet.SwitchAntllrStateC2SPacket;
import org.agmas.holidaylib.client.HolidaylibClient;
import org.agmas.holidaylib.client.events.ModifyPlayerRenderLayer;
import org.agmas.holidaylib.client.events.ModifyPlayerSkinTint;
import org.agmas.holo.state.HoloNbtManager;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.awt.*;
import java.util.ArrayList;
import java.util.UUID;

public class AntllrClient implements ClientModInitializer {

    public static WindowEvents windowEvents;
    public static final EntityModelLayer GATEWAY_LAYER = new EntityModelLayer(Identifier.of(Antllr.MOD_ID, "gateway"), "main");
    boolean lastSentAntllrState = false;
    public static ArrayList<UUID> forcedAntllrSkin = new ArrayList<>();
    int age = 0;
    public Sphere sphereRenderer = new Sphere();
    @Override
    public void onInitializeClient() {

        ModifyPlayerSkinTint.EVENT.register((player)->{
            if (AntllrPlayerComponent.KEY.get(player).enabled || AntllrClient.forcedAntllrSkin.contains(player.getUuid())) {
                return Antllr.skinColor.brighter();
            }
            return null;
        });
        ModifyPlayerRenderLayer.EVENT.register((player, texture)->{
            if (AntllrPlayerComponent.KEY.get(player).enabled || AntllrClient.forcedAntllrSkin.contains(player.getUuid())) {
                ModifyPlayerRenderLayer.Entry entry = new ModifyPlayerRenderLayer.Entry();
                entry.layer = HolidaylibClient.shaderFallbackLayer(VeilRenderType.get(Identifier.of(Antllr.MOD_ID, "scanline"),texture), HolidaylibClient.translucentMaskedEmissiveRenderLayer(texture));
                entry.shaderIdentifier = Identifier.of(Antllr.MOD_ID, "scanline");
                return entry;
            }
            return null;
        });

        AutoConfig.register(AntllrConfig.class, JanksonConfigSerializer::new);

        EntityRendererRegistry.register(AntllrEntities.GLITCH_GRENADE, FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(AntllrEntities.GATEWAY, GatewayRenderer::new);
        EntityRendererRegistry.register(AntllrEntities.EMP, EMPRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(GATEWAY_LAYER, GatewayModel::getTexturedModelData);

        HudRenderCallback.EVENT.register(((drawContext, renderTickCounter) -> {
            ShaderUtils.tickWavyShader();
        }));

        VeilEventPlatform.INSTANCE.onVeilRenderLevelStage(((stage, worldRenderer, immediate, matrixStack, matrix4fc, matrix4fc1, i, renderTickCounter, camera, frustum) -> {
            if (!EMPZoneWorldComponent.KEY.get(MinecraftClient.getInstance().world).emps.isEmpty()) {
                VeilRenderSystem.renderer().enableBuffers(Identifier.of(Antllr.MOD_ID, "emp_buffer"), DynamicBufferType.LIGHT_COLOR, DynamicBufferType.LIGHT_UV, DynamicBufferType.ALBEDO, DynamicBufferType.NORMAL);
            }
            if (stage.equals(VeilRenderLevelStageEvent.Stage.AFTER_WEATHER)) {
                for (EMPZoneWorldComponent.EMPData emp : EMPZoneWorldComponent.KEY.get(MinecraftClient.getInstance().world).emps) {

                    if (emp.lightHandle == null) {
                        emp.createLight();
                    }
                    emp.lightHandle.getLightData().setBrightness(Math.abs(((float) Math.sin(age/200f))*4.0f)+2.0f);

                    matrixStack.toPoseStack().push();
                    /*
                    double x =Math.max(Math.min(camera.getPos().x, 7000),-7000);
                    double y =Math.max(Math.min(camera.getPos().y, 7000),-7000);
                    double z =Math.max(Math.min(camera.getPos().z, 7000),-7000);

                    matrixStack.toPoseStack().multiply(camera.getRotation().invert(), (float)x,(float)y,(float)z);

                     */
                    matrixStack.toPoseStack().translate(-camera.getPos().x,-camera.getPos().y,-camera.getPos().z);
                    matrixStack.toPoseStack().translate(emp.pos.x,emp.pos.y,emp.pos.z);
                    matrixStack.toPoseStack().scale(40,40,40);
                    matrixStack.toPoseStack().translate(-0.5f,-0.5f,-0.5f);

                    Tessellator tessellator = Tessellator.getInstance();
                    BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL);
                    buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                    RenderSystem.setShaderColor(1,1,1,0.85f);
                    VeilRenderSystem.setShader(Identifier.of(Antllr.MOD_ID,"emp_outline"));
                    RenderSystem.enableBlend();
                    sphereRenderer.renderShape(matrixStack.toPoseStack(),buffer,new Vector3f(1,0,0),new Vector3f(0,0,0));
                    RenderSystem.depthMask(true);
                    RenderSystem.colorMask(true,true,true,true);
                    RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
                    RenderSystem.setShaderColor(1,1,1,1);
                    BufferRenderer.drawWithGlobalProgram(buffer.end());


                    matrixStack.toPoseStack().pop();
                }
            }
        }));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("forceAntllrSkin").then(ClientCommandManager.argument("player", StringArgumentType.string()).executes(commandContext -> {
                    String name = StringArgumentType.getString(commandContext, "player");

                    for (PlayerListEntry playerListEntry : commandContext.getSource().getPlayer().networkHandler.getPlayerList()) {
                        if (playerListEntry.getProfile().getName().equalsIgnoreCase(name)) {
                            if (!forcedAntllrSkin.contains(playerListEntry.getProfile().getId())) {
                                forcedAntllrSkin.add(playerListEntry.getProfile().getId());
                            } else {
                                forcedAntllrSkin.remove(playerListEntry.getProfile().getId());
                            }
                        }
                    }


                    return 1;
                })));
            });
        ClientTickEvents.START_CLIENT_TICK.register((client)->{
            age++;
            if (windowEvents != null && client.player != null) {
                AntllrClient.windowEvents.tick();
            }
        });
        ClientTickEvents.END_WORLD_TICK.register((client)->{
            if (AntllrVars.enabled() != lastSentAntllrState) {
                ClientPlayNetworking.send(new SwitchAntllrStateC2SPacket(AntllrVars.enabled()));
                lastSentAntllrState = AntllrVars.enabled();
            }

            if (MinecraftClient.getInstance().player != null) {
                GlitchComponent glitchComponent = GlitchComponent.KEY.get(MinecraftClient.getInstance().player);
                if (glitchComponent.c_previousType != glitchComponent.glitchType) {
                    glitchComponent.c_glitchTicks = glitchComponent.glitchTicks;
                    if (glitchComponent.glitchType == GlitchComponent.GlitchType.GLITCH_GRENADE.ordinal()) {
                        windowEvents.startGlitchGrenadeEvent();
                    }
                    if (glitchComponent.glitchType == GlitchComponent.GlitchType.GATEWAY_TRANSPORT.ordinal()) {
                        windowEvents.startGlitchGrenadeEvent();
                    }
                    if (glitchComponent.glitchType == GlitchComponent.GlitchType.TEST_GLITCH.ordinal()) {
                    }
                    if (glitchComponent.glitchType == -1) {
                        if (windowEvents.windowGlitchesEnabled) {
                            windowEvents.reset();
                        }
                    }
                    glitchComponent.c_previousType = glitchComponent.glitchType;
                }
            }

            ShaderUtils.tick();
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register((fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(AntllrItems.GATEWAY.getDefaultStack());
        }));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register((fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(AntllrItems.GLITCH_GRENADE.getDefaultStack());
        }));

        ClientLifecycleEvents.CLIENT_STARTED.register((minecraftClient -> {
            windowEvents = new WindowEvents();
        }));
        WorldRenderEvents.BEFORE_ENTITIES.register((t)->{

            ShaderUtils.time += MinecraftClient.getInstance().getRenderTickCounter().getLastFrameDuration()/20.0;
            if (ShaderUtils.time > 10000000) ShaderUtils.time = 0; // reset it at some point!
            ShaderUtils.ticks += MinecraftClient.getInstance().getRenderTickCounter().getLastFrameDuration();
            ShaderProgram shader = VeilRenderSystem.setShader(Identifier.of(Antllr.MOD_ID, "scanline"));

            if (shader == null) {
                return;
            }

            ShaderUniform floatUniform = shader.getUniform("STime");
            if (floatUniform != null) {
                floatUniform.setFloat(ShaderUtils.ticks);
                if (ShaderUtils.ticks >= 60) {
                    ShaderUtils.ticks = 0;
                }
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((clientPlayNetworkHandler,minecraftClient)->{
            lastSentAntllrState = false;
        });

    }


}
