package org.agmas.antllr.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.block.Blocks;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
import net.minecraft.world.explosion.ExplosionBehavior;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.AntllrBlocks;
import org.agmas.antllr.AntllrItems;
import org.agmas.antllr.components.EMPZoneWorldComponent;
import org.agmas.antllr.components.GlitchComponent;
import org.agmas.harpysmp.components.HarpyLivesComponent;
import org.agmas.holo.Holo;
import org.agmas.holo.ModBlocks;
import org.agmas.holo.state.HoloPlayerComponent;
import org.agmas.holo.util.HologramType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TridentEntity.class)
public abstract class EMPTriggerMixin {


    @WrapMethod(method = "onBlockHitEnchantmentEffects")
    private void antllr$noEscape(ServerWorld world, BlockHitResult blockHitResult, ItemStack weaponStack, Operation<Void> original) {
        if (world.getBlockState(blockHitResult.getBlockPos()).isOf(AntllrBlocks.ANTLLR_ROD)) {
            EMPZoneWorldComponent.EMPData data = new EMPZoneWorldComponent.EMPData();
            data.pos = ((TridentEntity)(Object)this).getPos().add(0,-5,0);
            EMPZoneWorldComponent.KEY.get(world).emps.add(data);
            EMPZoneWorldComponent.KEY.get(world).sync();
            for (PlayerEntity player : world.getEntitiesByClass(PlayerEntity.class, ((TridentEntity)(Object)this).getBoundingBox().expand(100), (playerEntity)->{return true;})) {

                if (!player.getInventory().armor.getLast().isOf(AntllrItems.FARADAY_CAGE_SUIT)) {
                    player.playSoundToPlayer(Antllr.EMP_OPEN_SOUND, SoundCategory.BLOCKS, 1F, 1F);
                    GlitchComponent.KEY.get(player).start(GlitchComponent.GlitchType.EMP_OPEN);
                }
            }
            world.setTimeOfDay(18000);
            world.setBlockState(blockHitResult.getBlockPos(), Blocks.AIR.getDefaultState());
        }
        original.call(world,blockHitResult,weaponStack);
    }
}
