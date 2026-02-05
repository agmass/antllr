package org.agmas.antllr.client.mixin.glitches;

import net.minecraft.client.MinecraftClient;
import org.agmas.antllr.client.config.AntllrVars;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;

@Mixin(MinecraftClient.class)
public abstract class WindowTitleMixin {
    @Shadow public abstract void updateWindowTitle();

    @Inject(method = "tick", at = @At("HEAD"))
    public void antllrWindowTitle(CallbackInfo ci) {
        if (Math.random()* AntllrVars.distortionMultiplier() > 0.5) {
            updateWindowTitle();
        }
    }
    @Inject(method = "getWindowTitle", at = @At("HEAD"), cancellable = true)
    public void antllrWindowTitle(CallbackInfoReturnable<String> cir) {
        if (!AntllrVars.enabled()) return;
        ArrayList<String> crazyLetters = new ArrayList();
        crazyLetters.add("#");
        crazyLetters.add("@");
        crazyLetters.add("!");
        crazyLetters.add("?");
        crazyLetters.add("/");
        crazyLetters.add("\\");
        String windowText = "ANT\\\\R S_" + MinecraftClient.getInstance().getSession().getUsername().toUpperCase();
        for (int i = 0; i < windowText.length(); i++) {
            if (Math.random()*AntllrVars.distortionMultiplier() > 0.95) {
                windowText = windowText.substring(0, i) + crazyLetters.get((int) Math.floor(Math.random() * crazyLetters.size())) + windowText.substring(i + 1);
            }
        }
        cir.setReturnValue(windowText);
        cir.cancel();
    }
}
