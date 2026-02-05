package org.agmas.antllr.client.mixin.glitches;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.Window;
import org.agmas.antllr.client.AntllrClient;
import org.agmas.antllr.client.config.AntllrVars;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class UseGlitchedWindowsMixin {

    @Shadow private boolean fullscreen;

    @Shadow private boolean fullscreenVideoModeDirty;

    @Inject(method = "updateFullscreen", at = @At("HEAD"), cancellable = true)
    public void antllr$antiWindowFullscreen(CallbackInfo ci) {
        if (AntllrClient.windowEvents != null && AntllrClient.windowEvents.windowGlitchesEnabled) ci.cancel();
    }


    @Inject(method = "applyFullscreenVideoMode", at = @At("HEAD"))
    public void antllr$dirtyFullscreen(CallbackInfo ci) {
        if (AntllrClient.windowEvents != null && !AntllrClient.windowEvents.windowGlitchesEnabled) {
            if (AntllrClient.windowEvents.fullscreenDirty) {
                AntllrClient.windowEvents.fullscreenDirty = false;
                fullscreenVideoModeDirty = true;
            }
        }
    }


    @Inject(method = "updateWindowRegion", at = @At("HEAD"), cancellable = true)
    public void antllr$antiWindowUpdate(CallbackInfo ci) {
        if (AntllrClient.windowEvents != null && AntllrClient.windowEvents.windowGlitchesEnabled) ci.cancel();
    }
}
