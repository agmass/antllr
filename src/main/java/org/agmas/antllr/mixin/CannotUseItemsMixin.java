package org.agmas.antllr.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.agmas.antllr.components.GlitchComponent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public class CannotUseItemsMixin {
    @WrapMethod(method = "use")
    TypedActionResult<ItemStack> stopItemUse(World world, PlayerEntity user, Hand hand, Operation<TypedActionResult<ItemStack>> original) {
        if (GlitchComponent.KEY.get(user).empTicks > 0) {
            return TypedActionResult.fail(((ItemStack) (Object)this));
        }
        return original.call(world,user,hand);
    }
    @WrapMethod(method = "useOnBlock")
    ActionResult stopItemUse(ItemUsageContext context, Operation<ActionResult> original) {
        if (context.getPlayer() != null && GlitchComponent.KEY.get(context.getPlayer()).empTicks > 0) {
            return ActionResult.FAIL;
        }
        return original.call(context);
    }
    @WrapMethod(method = "useOnEntity")
    ActionResult stopItemUse(PlayerEntity user, LivingEntity entity, Hand hand, Operation<ActionResult> original) {
        if (GlitchComponent.KEY.get(user).empTicks > 0) {
            return ActionResult.FAIL;
        }
        return original.call(user, entity, hand);
    }
}
