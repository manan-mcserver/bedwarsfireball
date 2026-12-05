package com.bedwarsfireball;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class ExampleMod implements ModInitializer {
    public static final String MOD_ID = "bedwarsfireball";
    public static Item BEDWARS_FIREBALL;

    @Override
    public void onInitialize() {
        FireballCommand.register();
        FireballCommand.register();
        ResourceKey<Item> key = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "bedwars_fireball")
        );

        BEDWARS_FIREBALL = Registry.register(
            BuiltInRegistries.ITEM,
            key,
            new BedwarsFireballItem(new Item.Properties().setId(key).stacksTo(16))
        );

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register(tab -> tab.accept(BEDWARS_FIREBALL));
    }
}
