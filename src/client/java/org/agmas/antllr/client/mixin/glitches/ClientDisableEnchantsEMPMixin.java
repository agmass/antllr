package org.agmas.antllr.client.mixin.glitches;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.agmas.antllr.components.GlitchComponent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EnchantmentHelper.class)
public class ClientDisableEnchantsEMPMixin {
    @WrapMethod(method = "forEachEnchantment(Lnet/minecraft/item/ItemStack;Lnet/minecraft/enchantment/EnchantmentHelper$Consumer;)V")
    private static void stopItemUse(ItemStack stack, EnchantmentHelper.Consumer consumer, Operation<Void> original) {
        if ((MinecraftClient.getInstance().player != null && GlitchComponent.KEY.get(MinecraftClient.getInstance().player).empTicks >0)) {
            return;
        }
        original.call(stack,consumer);
    }
}
