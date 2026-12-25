package com.gmail.rohzek.divegear.lib;

import java.util.function.Supplier;

import com.gmail.rohzek.divegear.armor.SArmor;
import com.gmail.rohzek.divegear.armor.SuitEnchantments;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
//? if <1.21.2 {
import net.minecraft.world.item.ArmorMaterial;
//?}
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DeferredRegistration 
{
	public static final DeferredRegister.Items ITEMS = DeferredRegister.Items.createItems(Reference.MODID);
	//? if <1.21.2 {
	public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(BuiltInRegistries.ARMOR_MATERIAL, Reference.MODID);
	//?}
	private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, Reference.MODID);

	/** Tank upgrade tier (0-5) stored on the tank stack. Absent = tier 0. */
	public static final DeferredRegister.DataComponents DATA_COMPONENTS =
			DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Reference.MODID);
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TANK_TIER =
			DATA_COMPONENTS.registerComponentType("tank_tier", builder -> builder
					.persistent(Codec.intRange(0, TankUpgrades.MAX_TIER))
					.networkSynchronized(ByteBufCodecs.VAR_INT));

	/** Serializer for the smithing tank-upgrade recipes. */
	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
			DeferredRegister.create(Registries.RECIPE_SERIALIZER, Reference.MODID);
	public static final Supplier<RecipeSerializer<?>> TANK_UPGRADE_SERIALIZER =
			RECIPE_SERIALIZERS.register("tank_upgrade", () -> com.gmail.rohzek.divegear.recipe.TankUpgradeRecipe.SERIALIZER);

	public static void register(IEventBus bus)
	{
		//? if <1.21.2 {
		ARMOR_MATERIALS.register(bus);
		//?}
		ITEMS.register(bus);
		TABS.register(bus);
		DATA_COMPONENTS.register(bus);
		RECIPE_SERIALIZERS.register(bus);
	}

	public static final Supplier<CreativeModeTab> ITEM_GROUP = TABS.register(Reference.MODID, () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup." + Reference.MODID))
			.icon(() -> SuitEnchantments.displayStack(SArmor.DIVE_CHEST.get(), null))
			.displayItems((params, output) -> {
				ITEMS.getEntries().forEach(entry -> {
					output.accept(SuitEnchantments.displayStack(entry.get(), params.holders()));
				});
			})
			.build()
	);
}
