package org.agmas.antllr.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.agmas.antllr.Antllr;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class ConsiderIslandsInCollisionMixin {
    @Shadow
    private World world;

    @Shadow
    private Box boundingBox;

    @Shadow
    private Vec3d pos;

    @WrapMethod(method = "adjustMovementForCollisions(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;")
    public Vec3d a(Vec3d movement, Operation<Vec3d> original) {
        Vec3d og = original.call(movement);
        return Antllr.collideWithEMPPlatforms(og,((Entity) (Object)this));
    }
    @WrapOperation(method = "move",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setOnGround(ZLnet/minecraft/util/math/Vec3d;)V"))
    public void b(Entity instance, boolean onGround, Vec3d movement, Operation<Void> original) {
        if (Antllr.isCollidingWithEMPPlatforms(instance)) {
            original.call(instance,true,movement);
        } else {
            original.call(instance,onGround,movement);
        }
    }
}
