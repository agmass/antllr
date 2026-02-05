package org.agmas.antllr.items;

import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;
import org.agmas.antllr.AntllrEntities;
import org.agmas.antllr.components.GatewayPlayerComponent;
import org.agmas.antllr.entities.GatewayEntity;
import org.agmas.antllr.entities.GlitchGrenadeEntity;

import java.util.UUID;

public class GatewayItem extends Item {
    public GatewayItem(Settings settings) {
        super(settings);
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            if (GatewayPlayerComponent.KEY.get(user).gateway == null) {
                GatewayEntity gateway = AntllrEntities.GATEWAY.spawn((ServerWorld) world, user.getBlockPos(), SpawnReason.SPAWN_EGG);
                GatewayPlayerComponent.KEY.get(user).gateway = gateway.getUuid();
                user.getMainHandStack().decrementUnlessCreative(1,user);
            } else {

                GatewayEntity newGateway = AntllrEntities.GATEWAY.spawn((ServerWorld) world, user.getBlockPos(), SpawnReason.SPAWN_EGG);
                newGateway.otherGateway = GatewayPlayerComponent.KEY.get(user).gateway;

                boolean found = false;
                for (ServerWorld serverWorld : world.getServer().getWorlds()) {
                    if (serverWorld.getEntity(GatewayPlayerComponent.KEY.get(user).gateway) != null) {
                        if (serverWorld.getEntity(GatewayPlayerComponent.KEY.get(user).gateway) instanceof GatewayEntity gateway) {
                            if (gateway.distanceTo(newGateway) > 200 || !gateway.getWorld().equals(newGateway.getWorld())) {
                                user.sendMessage(Text.literal("Gateway is too far or not in the same dimension.").formatted(Formatting.RED), true);
                                found = false;
                                break;
                            } else {
                                gateway.otherGateway = newGateway.getUuid();
                                found = true;
                                break;
                            }
                        }
                    }
                }
                if (!found) {
                    newGateway.discard();
                } else {
                    user.getMainHandStack().decrementUnlessCreative(1,user);
                }
                GatewayPlayerComponent.KEY.get(user).gateway = null;
            }
        }
        return TypedActionResult.success(user.getMainHandStack());
    }



}
