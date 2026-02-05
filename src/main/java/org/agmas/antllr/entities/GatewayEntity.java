package org.agmas.antllr.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.explosion.ExplosionBehavior;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.AntllrEntities;
import org.agmas.antllr.AntllrItems;
import org.agmas.antllr.components.GatewayPlayerComponent;
import org.agmas.antllr.components.GlitchComponent;

import java.util.UUID;

public class GatewayEntity extends Entity {

    public UUID otherGateway = null;
    public GatewayEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public void tick() {
        if (otherGateway != null) {
            getWorld().getEntitiesByClass(PlayerEntity.class, getBoundingBox(), (player) -> {
                return !player.isSpectator() && player.getVelocity().y > 0 && !player.getItemCooldownManager().isCoolingDown(AntllrItems.GATEWAY);
            }).forEach((player -> {
                boolean found = false;
                for (ServerWorld serverWorld : getWorld().getServer().getWorlds()) {
                    if (serverWorld.getEntity(otherGateway) != null) {
                        if (serverWorld.getEntity(otherGateway) instanceof GatewayEntity gateway) {
                            found = true;
                            player.getItemCooldownManager().set(AntllrItems.GATEWAY, 20);
                            player.teleport(serverWorld, gateway.getX(), gateway.getY(), gateway.getZ(), PositionFlag.VALUES, player.getYaw(), player.getPitch());
                            player.setVelocity(0,0,0);
                            player.velocityDirty = true;
                            player.playSoundToPlayer(Antllr.GATEWAY_TRAVEL_SOUND, SoundCategory.BLOCKS, 1F, random.nextFloat() * 0.2F + 1F);
                            GlitchComponent.KEY.get(player).start(GlitchComponent.GlitchType.GATEWAY_TRANSPORT);
                            if (random.nextBetween(0, 20) == 0) {
                                damage(getDamageSources().lava(), 1);
                            }
                            break;
                        }
                    }
                }
                if (!found) {
                    player.sendMessage(Text.literal("Could not find exit gateway. It may be unloaded.").formatted(Formatting.RED), true);
                }
            }));
        }

        if (random.nextInt(150) == 0) {
            getWorld().playSound(getX(), getY(),getZ(), Antllr.GATEWAY_AMBIENCE_SOUND, SoundCategory.BLOCKS, 0.5F, random.nextFloat() * 0.2F + 1F, true);
        }
        super.tick();
    }



    @Override
    public boolean damage(DamageSource source, float amount) {
        if (otherGateway != null) {
            for (ServerWorld serverWorld : getWorld().getServer().getWorlds()) {
                if (serverWorld.getEntity(otherGateway) != null) {
                    if (serverWorld.getEntity(otherGateway) instanceof GatewayEntity gateway) {
                        gateway.discard();
                        playSound(SoundEvents.BLOCK_GLASS_BREAK, 3, 2);
                        break;
                    }
                }
            }
        }
        playSound(SoundEvents.BLOCK_GLASS_BREAK, 3, 2);
        discard();
        return super.damage(source, amount);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {

    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.otherGateway = nbt.contains("othergateway") ? nbt.getUuid("othergateway") : null;
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (otherGateway != null)
            nbt.putUuid("othergateway", otherGateway);
    }
}
