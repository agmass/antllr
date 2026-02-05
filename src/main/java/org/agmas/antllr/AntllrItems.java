package org.agmas.antllr;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.agmas.antllr.items.EMPItem;
import org.agmas.antllr.items.GatewayItem;
import org.agmas.antllr.items.GlitchGrenadeItem;

import java.util.List;
import java.util.Optional;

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
    public static Item register(Item item, String id) {
        // Create the identifier for the item.
        Identifier itemID = Identifier.of(Antllr.MOD_ID, id);

        // Register the item.
        Item registeredItem = Registry.register(Registries.ITEM, itemID, item);

        // Return the registered item!
        return registeredItem;
    }
}
