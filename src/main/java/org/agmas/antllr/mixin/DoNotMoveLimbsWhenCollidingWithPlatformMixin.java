package org.agmas.antllr.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.agmas.antllr.Antllr;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class DoNotMoveLimbsWhenCollidingWithPlatformMixin {

    @WrapMethod(method = "updateLimbs(F)V")
    void a(float posDelta, Operation<Void> original) {
        if (Antllr.isCollidingWithEMPPlatforms(((Entity) (Object)this))) {
            original.call(0f);
        } else {
            original.call(posDelta);
        }
    }

}
