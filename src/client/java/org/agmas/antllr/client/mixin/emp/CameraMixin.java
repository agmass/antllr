
package org.agmas.antllr.client.mixin.emp;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.agmas.antllr.client.AntllrClient;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Shadow public abstract float getYaw();

    @Shadow public abstract float getPitch();

    @Shadow @Final private Quaternionf rotation;

    @Shadow public abstract Entity getFocusedEntity();

    @Shadow private Vec3d pos;

    @Shadow protected abstract void moveBy(float f, float g, float h);

    @Inject(method = "update", at = @At("TAIL"))
    void b(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        rotation.add(new Quaternionf(MathHelper.lerp(tickDelta, AntllrClient.previousCameraShake.x, AntllrClient.cameraShake.x), MathHelper.lerp(tickDelta, AntllrClient.previousCameraShake.y, AntllrClient.cameraShake.y), MathHelper.lerp(tickDelta, AntllrClient.previousCameraShake.z, AntllrClient.cameraShake.z), MathHelper.lerp(tickDelta, AntllrClient.previousCameraShake.w, AntllrClient.cameraShake.w)));
    }

}
