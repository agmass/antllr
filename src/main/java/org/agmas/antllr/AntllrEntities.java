package org.agmas.antllr;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.agmas.antllr.entities.EMPEntity;
import org.agmas.antllr.entities.GatewayEntity;
import org.agmas.antllr.entities.GlitchGrenadeEntity;

public class AntllrEntities {

    public static final EntityType<GlitchGrenadeEntity> GLITCH_GRENADE = register(
            "glitch_grenade",
            EntityType.Builder.<GlitchGrenadeEntity>create(GlitchGrenadeEntity::new, SpawnGroup.MISC).dimensions(0.25F, 0.25F).maxTrackingRange(4).trackingTickInterval(10)
    );
    public static final EntityType<EMPEntity> EMP = register(
            "emp",
            EntityType.Builder.<EMPEntity>create(EMPEntity::new, SpawnGroup.MISC).dimensions(0.25F, 0.25F).maxTrackingRange(4).trackingTickInterval(10)
    );
    public static final EntityType<GatewayEntity> GATEWAY = register(
            "gateway",
            EntityType.Builder.<GatewayEntity>create(GatewayEntity::new, SpawnGroup.MISC).dimensions(2F, 4F).maxTrackingRange(4).trackingTickInterval(10)
    );

    private static <T extends Entity> EntityType<T> register(String id, EntityType.Builder<T> type) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of(Antllr.MOD_ID, id), type.build(id));
    }

    public static void init() {}
}
