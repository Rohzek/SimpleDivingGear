package com.gmail.rohzek.divegear.items;

import com.gmail.rohzek.divegear.lib.DeferredRegistration;
import com.gmail.rohzek.divegear.lib.Reference;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}

public class DiveGearItems
{
	//? if >=1.21.2 {
	/*public static final DeferredItem<Item> DIVE_HELMET_CORE = DeferredRegistration.ITEMS.register("divehelmetcore",
			() -> new DiveItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,
					ResourceLocation.fromNamespaceAndPath(Reference.MODID, "divehelmetcore")))));
	*///?} else {
	public static final DeferredItem<Item> DIVE_HELMET_CORE = DeferredRegistration.ITEMS.register("divehelmetcore",
			() -> new DiveItem(new Item.Properties()));
	//?}

	public static void register() {}
}
