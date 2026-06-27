package org.agmas.antllr;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.agmas.antllr.items.EMPItem;
import org.agmas.antllr.items.GatewayItem;
import org.agmas.antllr.items.GlitchGrenadeItem;

public class AntllrItems {
    public static void init() {}

    public static final Item GLITCH_GRENADE = register(
            new GlitchGrenadeItem(new Item.Settings().maxCount(4)),
            "glitch_grenade"
    );
    public static final Item EMP_ITEM = register(
            new EMPItem(new Item.Settings().maxCount(4)),
            "emp"
    );
    public static final Item GATEWAY = register(
            new GatewayItem(new Item.Settings().maxCount(2)),
            "gateway"
    );
    public static final Item FARADAY_CAGE_SUIT = register(new ArmorItem(ArmorMaterials.NETHERITE, ArmorItem.Type.HELMET, new Item.Settings().maxDamage(2000)), "faraday_cage_suit");

    public static Item register(Item item, String id) {
        // Create the identifier for the item.
        Identifier itemID = Identifier.of(Antllr.MOD_ID, id);

        // Register the item.
        Item registeredItem = Registry.register(Registries.ITEM, itemID, item);

        // Return the registered item!
        return registeredItem;
    }
}
