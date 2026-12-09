package com.gunmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class GunMod implements ModInitializer {
	public static final String MOD_ID = "gunmod";

	// damage, range (blocks), cooldown (ticks) -> change these to make other guns
	public static final Item PISTOL = Registry.register(BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "pistol"),
			new GunItem(new Item.Properties().stacksTo(1), 8f, 60, 10));

	@Override
	public void onInitialize() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> e.accept(PISTOL));
	}
}
