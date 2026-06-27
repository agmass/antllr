package org.agmas.antllr.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.ActionResult;
import org.agmas.antllr.components.GlitchComponent;
import org.agmas.holo.Holo;
import org.agmas.holo.util.payloads.SwapC2SPacket;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;

@Mixin(Holo.class)
public class CannotRequestOutOfHoloMixin {
    @WrapMethod(method = "lambda$onInitialize$17")
    private static void stopItemUse(ArrayList bufferedKeys, SwapC2SPacket payload, ServerPlayNetworking.Context context, Operation<Void> original) {
        if (GlitchComponent.KEY.get(context.player()).empTicks > 0) {
            return;
        }
        original.call(bufferedKeys,payload,context);
    }
}
