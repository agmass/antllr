package org.agmas.antllr.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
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
import org.agmas.antllr.components.EMPZoneWorldComponent;

public class EMPEntity extends ExplosiveProjectileEntity {
    public EMPEntity(World world, double x, double y, double z) {
        super(AntllrEntities.EMP, x, y, z, world);
    }

    public EMPEntity(World world) {
        super(AntllrEntities.EMP, world);
    }

    public EMPEntity(EntityType<EMPEntity> empEntityEntityType, World world) {
        super(AntllrEntities.EMP, world);
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!this.getWorld().isClient) {
            DamageSource damageSource = new DamageSource(
                    getWorld().getRegistryManager()
                            .get(RegistryKeys.DAMAGE_TYPE)
                            .entryOf(Antllr.EMP_DAMAGE));
            getWorld().createExplosion(this, damageSource, new ExplosionBehavior(), getX(), getY(), getZ(), 2, false, World.ExplosionSourceType.MOB);
            EMPZoneWorldComponent.EMPData data = new EMPZoneWorldComponent.EMPData();
            data.pos = getPos().add(0,20,0);
            EMPZoneWorldComponent.KEY.get(getWorld()).emps.add(data);
            EMPZoneWorldComponent.KEY.get(getWorld()).sync();
            discard();
        }
        super.onCollision(hitResult);
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    protected float getDrag() {
        return 1.0f;
    }
}
