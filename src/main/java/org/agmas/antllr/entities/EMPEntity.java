package org.agmas.antllr.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.explosion.ExplosionBehavior;
import org.agmas.antllr.Antllr;
import org.agmas.antllr.AntllrEntities;
import org.agmas.antllr.AntllrItems;

public class EMPEntity extends ThrownItemEntity {

    public EMPEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public EMPEntity(World world, double x, double y, double z) {
        super(AntllrEntities.EMP, x, y, z, world);
    }

    public EMPEntity(LivingEntity livingEntity, World world) {
        super(AntllrEntities.EMP, livingEntity, world);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.AIR;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!this.getWorld().isClient) {
            DamageSource damageSource = new DamageSource(
                    getWorld().getRegistryManager()
                            .get(RegistryKeys.DAMAGE_TYPE)
                            .entryOf(Antllr.EMP_DAMAGE));
            getWorld().createExplosion(this, damageSource, new ExplosionBehavior(), getX(), getY(), getZ(), 2, false, World.ExplosionSourceType.MOB);
            discard();
        }
        super.onCollision(hitResult);
    }
}
