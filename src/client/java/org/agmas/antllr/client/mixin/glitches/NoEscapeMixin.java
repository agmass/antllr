package org.agmas.antllr.client.mixin.glitches;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderTickCounter;
import org.agmas.antllr.client.config.AntllrVars;
import org.agmas.antllr.client.renderer.WindowEvents;
import org.agmas.antllr.components.GlitchComponent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GameMenuScreen.class)
public abstract class NoEscapeMixin {

    @Shadow
    private @Nullable ButtonWidget exitButton;

    @WrapMethod(method = "initWidgets")
    public void antllr$noEscape(Operation<Void> original) {
        original.call();
        if (GlitchComponent.KEY.get(MinecraftClient.getInstance().player).empTicks > 0) {
            exitButton.visible = false;
        }
    }
}
