package ru.drillmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class DrillMod implements ModInitializer {
    // алмаз (8) + Эффективность II (5) = 13
    public static final Item DRILL = new DrillItem(ToolMaterials.DIAMOND, 2, 13f, false);
    // золото (12) + Эффективность V (26) = 38
    public static final Item DIAMOND_DRILL = new DrillItem(ToolMaterials.DIAMOND, 5, 38f, false);
    // моментальное копание
    public static final Item NETHERITE_DRILL = new DrillItem(ToolMaterials.NETHERITE, 10, 100000f, true);
    public static final Item JETPACK = new ArmorItem(ArmorMaterials.IRON, ArmorItem.Type.CHESTPLATE,
            new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(15)));

    @Override
    public void onInitialize() {
        register("drill", DRILL);
        register("diamond_drill", DIAMOND_DRILL);
        register("netherite_drill", NETHERITE_DRILL);
        register("jetpack", JETPACK);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> {
            e.add(DRILL);
            e.add(DIAMOND_DRILL);
            e.add(NETHERITE_DRILL);
            e.add(JETPACK);
        });
        AreaMining.register();
        Jetpack.register();
    }

    private static void register(String name, Item item) {
        Registry.register(Registries.ITEM, Identifier.of("drillmod", name), item);
    }
}
