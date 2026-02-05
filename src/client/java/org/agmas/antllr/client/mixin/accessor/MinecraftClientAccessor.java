package org.agmas.antllr.client.mixin.accessor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.WindowProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {
    @Accessor("windowProvider")
    WindowProvider antllr$getWindowProvider();
}
