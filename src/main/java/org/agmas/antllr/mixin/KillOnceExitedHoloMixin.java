package org.agmas.antllr.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.agmas.antllr.components.GlitchComponent;
import org.agmas.harpysmp.components.HarpyLivesComponent;
import org.agmas.holo.Holo;
import org.agmas.holo.state.HoloPlayerComponent;
import org.agmas.holo.util.HologramType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Holo.class)
public abstract class KillOnceExitedHoloMixin {


    @WrapMethod(method = "lambda$onInitialize$19")
    private static boolean antllr$noEscape(ServerPlayerEntity livingEntity, DamageSource damageSource, float v, Operation<Boolean> original) {
        if (livingEntity instanceof ServerPlayerEntity && ((HoloPlayerComponent)HoloPlayerComponent.KEY.get(livingEntity)).hologramType.equals(HologramType.BATTLE_DUEL) && GlitchComponent.KEY.get(livingEntity).empTicks > 0) {
            Text text = livingEntity.getDamageTracker().getDeathMessage();
            livingEntity.server.getPlayerManager().broadcast(text.copy().withColor(-16776961), false);
            Holo.resetFromFight(livingEntity, false);
            HarpyLivesComponent.KEY.get(livingEntity).lives--;
            GlitchComponent.KEY.get(livingEntity).empTicks = 0;
            HarpyLivesComponent.KEY.get(livingEntity).sync();
            for (PlayerEntity player : livingEntity.getWorld().getPlayers()) {
                player.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1,1);
            }
            return true;
        }
        return original.call(livingEntity,damageSource,v);
    }
}
