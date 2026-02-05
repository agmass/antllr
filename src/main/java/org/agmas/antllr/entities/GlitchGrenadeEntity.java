package org.agmas.antllr.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.explosion.ExplosionBehavior;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.AntllrEntities;
import org.agmas.antllr.AntllrItems;

public class GlitchGrenadeEntity extends ThrownItemEntity {

    public GlitchGrenadeEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public GlitchGrenadeEntity(World world, double x, double y, double z) {
        super(AntllrEntities.GLITCH_GRENADE, x, y, z, world);
    }

    public GlitchGrenadeEntity(LivingEntity livingEntity, World world) {
        super(AntllrEntities.GLITCH_GRENADE, livingEntity, world);
    }

    @Override
    protected Item getDefaultItem() {
        return AntllrItems.GLITCH_GRENADE;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!this.getWorld().isClient) {
            DamageSource damageSource = new DamageSource(
                    getWorld().getRegistryManager()
                            .get(RegistryKeys.DAMAGE_TYPE)
                            .entryOf(Antllr.WINDOW_GLITCH_DAMAGE));
            getWorld().createExplosion(this, damageSource, new ExplosionBehavior(), getX(), getY(), getZ(), 2, false, World.ExplosionSourceType.MOB);
            discard();
        }
        super.onCollision(hitResult);
    }
}
