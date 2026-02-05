package org.agmas.antllr.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.TypedActionResult;
import org.agmas.antllr.components.GlitchComponent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EnchantmentHelper.class)
public class DisableEnchantsEMPMixin {
    @WrapMethod(method = "getEquipmentLevel")
    private static int stopItemUse(RegistryEntry<Enchantment> enchantment, LivingEntity entity, Operation<Integer> original) {
        if (entity instanceof PlayerEntity player) {
            if (GlitchComponent.KEY.get(player).empTicks > 0) {
                return 0;
            }
        }
        return original.call(enchantment,entity);
    }
}
