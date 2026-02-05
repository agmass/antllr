package org.agmas.antllr.items;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;
import org.agmas.antllr.entities.GlitchGrenadeEntity;

public class GlitchGrenadeItem extends Item {
    public GlitchGrenadeItem(Settings settings) {
        super(settings);
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        world.playSound((PlayerEntity)null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_EGG_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!world.isClient) {
            GlitchGrenadeEntity glitchGrenadeEntity = new GlitchGrenadeEntity(user,world);
            glitchGrenadeEntity.setItem(itemStack);
            glitchGrenadeEntity.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 0.75F, 1.0F);
            world.spawnEntity(glitchGrenadeEntity);
        }

        user.getItemCooldownManager().set(this, 20*10);
        user.incrementStat(Stats.USED.getOrCreateStat(this));
        itemStack.decrementUnlessCreative(1, user);
        return TypedActionResult.success(itemStack, world.isClient());
    }

    public ProjectileEntity createEntity(World world, Position pos, ItemStack stack, Direction direction) {
        GlitchGrenadeEntity glitchGrenadeEntity = new GlitchGrenadeEntity(world, pos.getX(), pos.getY(), pos.getZ());
        glitchGrenadeEntity.setItem(stack);
        return glitchGrenadeEntity;
    }
}
