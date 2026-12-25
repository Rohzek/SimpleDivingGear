package com.gmail.rohzek.divegear.lib;

import java.util.function.Supplier;

import com.gmail.rohzek.divegear.armor.SArmor;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
//? if <1.21.2 {
import net.minecraft.world.item.ArmorMaterial;
//?}
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DeferredRegistration 
{
	public static final DeferredRegister.Items ITEMS = DeferredRegister.Items.createItems(Reference.MODID);
	//? if <1.21.2 {
	public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(BuiltInRegistries.ARMOR_MATERIAL, Reference.MODID);
	//?}
	private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, Reference.MODID);

	public static void register(IEventBus bus)
	{
		//? if <1.21.2 {
		ARMOR_MATERIALS.register(bus);
		//?}
		ITEMS.register(bus);
		TABS.register(bus);
	}

	public static final Supplier<CreativeModeTab> ITEM_GROUP = TABS.register(Reference.MODID, () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup." + Reference.MODID))
			.icon(() -> new ItemStack(SArmor.DIVE_CHEST.get()))
			.displayItems((params, output) -> {
				ITEMS.getEntries().forEach(entry -> {
					output.accept(entry.get());
				});
			})
			.build()
	);
}
