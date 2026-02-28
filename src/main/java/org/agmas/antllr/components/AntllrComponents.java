package org.agmas.antllr.components;

import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;
import org.ladysnake.cca.api.v3.world.WorldComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.world.WorldComponentInitializer;

public class AntllrComponents implements EntityComponentInitializer, WorldComponentInitializer {
    public AntllrComponents() {
    }

    public void registerEntityComponentFactories(@NotNull EntityComponentFactoryRegistry registry) {
        registry.beginRegistration(PlayerEntity.class, AntllrPlayerComponent.KEY).respawnStrategy(RespawnCopyStrategy.ALWAYS_COPY).end(AntllrPlayerComponent::new);
        registry.beginRegistration(PlayerEntity.class, GlitchComponent.KEY).respawnStrategy(RespawnCopyStrategy.ALWAYS_COPY).end(GlitchComponent::new);
        registry.beginRegistration(PlayerEntity.class, GatewayPlayerComponent.KEY).respawnStrategy(RespawnCopyStrategy.ALWAYS_COPY).end(GatewayPlayerComponent::new);
    }


    @Override
    public void registerWorldComponentFactories(WorldComponentFactoryRegistry worldComponentFactoryRegistry) {
        worldComponentFactoryRegistry.register(EMPZoneWorldComponent.KEY, EMPZoneWorldComponent::new);
    }
}