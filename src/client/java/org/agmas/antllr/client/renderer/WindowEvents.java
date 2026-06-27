package org.agmas.antllr.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import foundry.veil.api.client.util.Easing;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.WindowSettings;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.WindowProvider;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.math.MathHelper;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.antllr.client.config.AntllrVars;
import org.agmas.antllr.client.mixin.accessor.MinecraftClientAccessor;
import org.agmas.antllr.components.GlitchComponent;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;

import java.awt.*;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.OptionalInt;

public class WindowEvents {

    public boolean wasInFullscreen = false;
    public void minimizeWindowInCenter(Window window, boolean setHeight, boolean update) {
        if (!AntllrVars.canMoveWindow()) {
            return;
        }
        if (setHeight) {
            pos(window).height = monitorHeight / 3f;
            pos(window).width = monitorWidth / 3f;
        }
        pos(window).x = ((monitorWidth/2f) - (pos(window).width/2)) + monitorX;
        pos(window).y = ((monitorHeight/2f) - (pos(window).height/2)) + monitorY;
        if (update)
            updateWindow(window);
    }
    public void minimizeWindowInCenter(Window window, boolean setHeight, boolean update, float scale) {
        if (!AntllrVars.canMoveWindow()) {
            return;
        }
        if (setHeight) {
            pos(window).height = monitorHeight / scale;
            pos(window).width = monitorWidth / scale;
        }
        pos(window).x = ((monitorWidth/2f) - (pos(window).width/2)) + monitorX;
        pos(window).y = ((monitorHeight/2f) - (pos(window).height/2)) + monitorY;
        if (update)
            updateWindow(window);
    }

    public void reset() {
        MinecraftClient.getInstance().getWindow().setWindowedSize(monitorWidth / 3, monitorHeight /3);
        windowGlitchesEnabled = false;
        if (wasInFullscreen) {
            MinecraftClient.getInstance().getWindow().toggleFullscreen();
            MinecraftClient.getInstance().getWindow().applyFullscreenVideoMode();
        }
        GLFW.glfwFocusWindow(MinecraftClient.getInstance().getWindow().getHandle());
        //GLFW.glfwSetWindowAttrib(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_DECORATED,1);
    }

    public void updateWindow(Window window) {
        if (!windowGlitchesEnabled) return;
        GLFW.glfwSetWindowMonitor(window.getHandle(), 0L,(int)Math.floor(pos(window).x) , (int)Math.floor(pos(window).y), (int)Math.floor(pos(window).width), (int)Math.floor(pos(window).height), -1);

        GLFW.glfwSetWindowSize(window.getHandle(), (int)Math.floor(pos(window).width), (int)Math.floor(pos(window).height));
        GLFW.glfwSetWindowPos(window.getHandle(), (int)Math.floor(pos(window).x) , (int)Math.floor(pos(window).y));
        GLFW.glfwSwapBuffers(window.getHandle());

    }

    public void startGlitchGrenadeEvent() {
        if (!AntllrVars.canMoveWindow()) {
            return;
        }
        wasInFullscreen = MinecraftClient.getInstance().options.getFullscreen().getValue();
        windowGlitchesEnabled = true;
        //GLFW.glfwSetWindowAttrib(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_DECORATED,0);
        minimizeWindowInCenter(MinecraftClient.getInstance().getWindow(), true, true);
    }

    public int monitorWidth = 1920;
    public int monitorHeight = 1080;
    public int monitorX = 0;
    public int monitorY = 0;

    public int originalX = 0;
    public int originalY = 0;
    public int originalWidth = 0;
    public int originalHeight = 0;
    public float updateLimit = 0;

    public WindowProvider windowProvider;
    public HashMap<Window, AntlrrWindowPos> windowPositions = new HashMap<>();
    public ArrayList<Long> temporaryWindows = new ArrayList<>();

    public static float time = 0;
    public boolean windowGlitchesEnabled = false;
    public boolean fullscreenDirty = false;


    public WindowEvents() {
        int[] width = new int[1];
        int[] height = new int[1];
        int[] x = new int[1];
        int[] y = new int[1];
        GLFW.glfwGetMonitorWorkarea(GLFW.glfwGetPrimaryMonitor(), x, y, width, height);
        monitorX = x[0];
        monitorY = y[0];
        monitorHeight = height[0];
        monitorWidth = width[0];
        windowProvider = ((MinecraftClientAccessor) MinecraftClient.getInstance()).antllr$getWindowProvider();

        windowPositions.put(MinecraftClient.getInstance().getWindow(), new AntlrrWindowPos());
    }

    public void tick() {
        if (!AntllrVars.canMoveWindow()) {
            windowGlitchesEnabled = false;
            return;
        }
        time += MinecraftClient.getInstance().getRenderTickCounter().getLastFrameDuration();

        GlitchComponent component = GlitchComponent.KEY.get(MinecraftClient.getInstance().player);

        if (component.glitchType != -1 && windowGlitchesEnabled) {
            windowPositions.forEach(((window, antlrrWindowPos) -> {
                //GLFW.glfwSetWindowAttrib(window.getHandle(), GLFW.GLFW_DECORATED,0);
            }));
        }
        if (component.glitchType == GlitchComponent.GlitchType.GLITCH_GRENADE.ordinal()) {
            fullscreenDirty = true;
            windowPositions.forEach(((window, antlrrWindowPos) -> {
                if (window.equals(MinecraftClient.getInstance().getWindow())) {
                    minimizeWindowInCenter(window, true, false);
                    float time = (float)component.c_glitchTicks/(float)GlitchComponent.GlitchType.GLITCH_GRENADE.glitchTime;
                    time = Easing.EASE_IN_CUBIC.ease(time);
                    antlrrWindowPos.width = MathHelper.lerp(time, monitorWidth, antlrrWindowPos.width);
                    antlrrWindowPos.height = MathHelper.lerp(time, monitorHeight, antlrrWindowPos.height);
                    minimizeWindowInCenter(window, false, false);

                    antlrrWindowPos.y += (float)(Math.random()-0.5)*(150.0f*time);
                    antlrrWindowPos.x += (float)(Math.random()-0.5)*(150.0f*time);
                    GLFW.glfwFocusWindow(window.getHandle());
                }

                updateWindow(window);
            }));
        }
        if (component.glitchType == GlitchComponent.GlitchType.EMP_OPEN.ordinal()) {
            fullscreenDirty = true;
            windowPositions.forEach(((window, antlrrWindowPos) -> {
                if (window.equals(MinecraftClient.getInstance().getWindow())) {
                    minimizeWindowInCenter(window, true, false);

                    antlrrWindowPos.y += (float)(Math.random()-0.5)*(20.0f);
                    antlrrWindowPos.x += (float)(Math.random()-0.5)*(20.0f);
                    GLFW.glfwFocusWindow(window.getHandle());
                    GLFW.glfwSetWindowAttrib(window.getHandle(), GLFW.GLFW_DECORATED,0);
                }

                updateWindow(window);
            }));
        }
        if (component.glitchType == GlitchComponent.GlitchType.GATEWAY_TRANSPORT.ordinal()) {
            fullscreenDirty = true;
            windowPositions.forEach(((window, antlrrWindowPos) -> {
                if (window.equals(MinecraftClient.getInstance().getWindow())) {
                    minimizeWindowInCenter(window, true, false);
                    float time = ((float)component.c_glitchTicks + MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true))/(float)GlitchComponent.GlitchType.GATEWAY_TRANSPORT.glitchTime;
                    time = Easing.EASE_IN_CUBIC.ease(time);
                    antlrrWindowPos.width = monitorWidth;
                    antlrrWindowPos.height = MathHelper.lerp(time, monitorHeight, 2);
                    antlrrWindowPos.height = Math.max(antlrrWindowPos.height, 1);
                    minimizeWindowInCenter(window, false, false);
                    window.swapBuffers();
                    GLFW.glfwFocusWindow(window.getHandle());
                }

                updateWindow(window);
            }));
        }
    }

    AntlrrWindowPos pos(Window window) {
        return windowPositions.get(window);
    }

    public static void renderEMPStartupAnimation(DrawContext context, RenderTickCounter tickCounter) {

        GlitchComponent component = GlitchComponent.KEY.get(MinecraftClient.getInstance().player);
        if (component.glitchType == GlitchComponent.GlitchType.EMP_OPEN.ordinal()) {
            float time = 1-((float) component.c_glitchTicks / (float) (GlitchComponent.GlitchType.EMP_OPEN.glitchTime));

            context.getMatrices().push();
            context.getMatrices().scale(2,2,2);

            if (Math.random() > 0.98/ AntllrVars.distortionMultiplier()) {
                float scaleDistortionAmount = (float) (Math.random()-0.5) * 0.1f;
                context.getMatrices().scale(1+scaleDistortionAmount, 1+scaleDistortionAmount,0);
            }
            if (Math.random() > 0.98/AntllrVars.distortionMultiplier()) {
                float positionDistortionAmount = (float) (Math.random()-0.5) * 3f;
                context.getMatrices().translate(1+positionDistortionAmount, 1+positionDistortionAmount,0);
            }

            if (time > 0.9) {
                context.setShaderColor(1,1,1,(float)Math.clamp(1-((time-0.9)*10),0f,1f));
                context.fill(-10000,-10000,1000000,1000000,Color.BLACK.getRGB());
                context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("CONNECTION ESTABLISHED"), 4, 4, Color.RED.getRGB(), false);
            } else {
                context.fill(-10000,-10000,1000000,1000000,Color.WHITE.getRGB());
                if (time < 0.3) {
                    context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("ANT\\\\R ENT."), 4, 4, Antllr.skinColor.getRGB(), false);
                    if (time > 0.15) {
                        context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("VSL_FEED " + MinecraftClient.getInstance().player.getNameForScoreboard().toUpperCase() + " FOUND"), 4, 12, Antllr.skinColor.getRGB(), false);
                    }
                    if (time > 0.2) {
                        context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("CONNECTING"), 4, 20, Antllr.skinColor.getRGB(), false);
                    }
                } else if (time > 0.4 && time < 0.5) {
                    context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("ERROR: ConnectionAlreadyInUse"), 4, 4, Color.RED.getRGB(), false);
                    context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("PLEASE DISCONNECT ANY OTHER"), 4, 12, Antllr.skinColor.getRGB(), false);
                    context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("PARTIES FROM THE VESSEL."), 4, 20, Antllr.skinColor.getRGB(), false);
                    context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("CONTINUING IN " + ((int) Math.ceil((0.1 - (time - 0.4)) * 30))), 4, 36, Antllr.skinColor.getRGB(), false);
                } else if (time > 0.6) {
                    context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("INITIALIZING VIEW"), 4, 4, Antllr.skinColor.getRGB(), false);
                    int y = 4;
                    int startingRegistryValue = (int) ((time - 0.6) * 2000);
                    for (int i = 0; i < 35; i++) {
                        y += 8;
                        context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("LOADED: " + Registries.ITEM.get(startingRegistryValue + i)), 4, y, Color.DARK_GRAY.getRGB(), false);
                    }
                }
                if (time > 0.8) {
                    int y = -4;
                    for (int i = 0; i < (int) ((time - 0.8) * 500); i++) {
                        y += 8;
                        context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("GET OUT   GET OUT   GET OUT   GET OUT   GET OUT   GET OUT   GET OUT   GET OUT   GET OUT   GET OUT   GET OUT   GET OUT   "), 4, y, Color.RED.getRGB(), false);
                    }
                }
            }
            if (Math.random() > 0.99 / AntllrVars.distortionMultiplier()) {
                context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("CAN YOU HEAR ME"), (int) (Math.random() * 300), (int) (Math.random() * 300), Color.RED.getRGB(), false);
            }
            if (Math.random() > 0.99 / AntllrVars.distortionMultiplier()) {
                context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("CUT THE CONNECTION"), (int) (Math.random() * 300), (int) (Math.random() * 300), Color.RED.getRGB(), false);
            }
            if (Math.random() > 0.99 / AntllrVars.distortionMultiplier()) {
                context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("DON'T TRUST IT"), (int) (Math.random() * 300), (int) (Math.random() * 300), Color.RED.getRGB(), false);
            }
            if (Math.random() > 0.99 / AntllrVars.distortionMultiplier()) {
                context.drawText(MinecraftClient.getInstance().textRenderer, Text.of("GET OUT"), (int) (Math.random() * 300), (int) (Math.random() * 300), Color.RED.getRGB(), false);
            }
            context.getMatrices().pop();
        }
    }

    public class AntlrrWindowPos {
        public float x=0;
        public float y=0;
        public float width=1280;
        public float height=720;
        public Framebuffer framebuffer;

        public AntlrrWindowPos() {}
    }
}
