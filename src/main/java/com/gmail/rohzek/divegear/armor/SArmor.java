package com.gmail.rohzek.divegear.armor;

import java.util.EnumMap;
import java.util.function.Supplier;

import com.gmail.rohzek.divegear.lib.DeferredRegistration;
import com.gmail.rohzek.divegear.lib.Reference;

//? if >=1.21.11 {
/*import net.minecraft.util.Util;
*///?} else {
import net.minecraft.Util;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
//? if <1.21.5 {
import net.minecraft.world.item.ArmorItem;
//?}
import net.minecraft.world.item.Item;
//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
//?}
//? if >=1.21.4 {
/*import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
*///?}
import net.neoforged.neoforge.common.Tags;

public class SArmor
{
	//? if >=1.21.2 {
	/*// ArmorMaterial is no longer a registry object; it just describes the
	// data components and the equipment model (textures) for the suit.
	public static final ArmorMaterial DIVE_GEAR_ARMOR_MATERIAL = new ArmorMaterial(
			9,
			Util.make(new EnumMap<>(ArmorType.class), map -> {
				map.put(ArmorType.BOOTS, 0);
				map.put(ArmorType.LEGGINGS, 0);
				map.put(ArmorType.CHESTPLATE, 0);
				map.put(ArmorType.HELMET, 0);
				map.put(ArmorType.BODY, 0);
			}),
			9,
			SoundEvents.ARMOR_EQUIP_GENERIC,
			0f,
			0f,
			Tags.Items.LEATHERS,
			equipmentAsset("divegear")
	);

	public static final ArmorMaterial NETHER_DIVE_GEAR_ARMOR_MATERIAL = new ArmorMaterial(
			9,
			Util.make(new EnumMap<>(ArmorType.class), map -> {
				map.put(ArmorType.BOOTS, 0);
				map.put(ArmorType.LEGGINGS, 0);
				map.put(ArmorType.CHESTPLATE, 0);
				map.put(ArmorType.HELMET, 0);
				map.put(ArmorType.BODY, 0);
			}),
			9,
			SoundEvents.ARMOR_EQUIP_GENERIC,
			0f,
			0f,
			Tags.Items.INGOTS_NETHERITE,
			equipmentAsset("netherdivegear")
	);

	private static Item.Properties armorProps(String name)
	{
		return new Item.Properties()
				.setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(Reference.MODID, name)));
	}

	public static final Supplier<Item> DIVE_HELMET = DeferredRegistration.ITEMS.register("divehelmet", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, ArmorType.HELMET, armorProps("divehelmet")));
	public static final Supplier<Item> DIVE_HELMET_LIGHTS = DeferredRegistration.ITEMS.register("divehelmetlighted", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, ArmorType.HELMET, armorProps("divehelmetlighted")));
	public static final Supplier<Item> DIVE_CHEST = DeferredRegistration.ITEMS.register("divechest", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, ArmorType.CHESTPLATE, armorProps("divechest")));
	public static final Supplier<Item> DIVE_LEGS = DeferredRegistration.ITEMS.register("divelegs", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, ArmorType.LEGGINGS, armorProps("divelegs")));
	public static final Supplier<Item> DIVE_BOOTS = DeferredRegistration.ITEMS.register("diveboots", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, ArmorType.BOOTS, armorProps("diveboots")));

	public static final Supplier<Item> NETHER_DIVE_HELMET = DeferredRegistration.ITEMS.register("netherdivehelmet", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, ArmorType.HELMET, armorProps("netherdivehelmet")));
	public static final Supplier<Item> NETHER_DIVE_HELMET_LIGHTS = DeferredRegistration.ITEMS.register("netherdivehelmetlighted", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, ArmorType.HELMET, armorProps("netherdivehelmetlighted")));
	public static final Supplier<Item> NETHER_DIVE_CHEST = DeferredRegistration.ITEMS.register("netherdivechest", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, ArmorType.CHESTPLATE, armorProps("netherdivechest")));
	public static final Supplier<Item> NETHER_DIVE_LEGS = DeferredRegistration.ITEMS.register("netherdivelegs", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, ArmorType.LEGGINGS, armorProps("netherdivelegs")));
	public static final Supplier<Item> NETHER_DIVE_BOOTS = DeferredRegistration.ITEMS.register("netherdiveboots", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, ArmorType.BOOTS, armorProps("netherdiveboots")));
	*///?} else {
	public static final Holder<ArmorMaterial> DIVE_GEAR_ARMOR_MATERIAL = DeferredRegistration.ARMOR_MATERIALS.register("divegear", () -> new ArmorMaterial(
			Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
				map.put(Type.BOOTS, 0);
				map.put(Type.LEGGINGS, 0);
				map.put(Type.CHESTPLATE, 0);
				map.put(Type.HELMET, 0);
				map.put(Type.BODY, 0);
			}),
			9,
			SoundEvents.ARMOR_EQUIP_GENERIC,
			() -> Ingredient.of(Tags.Items.LEATHERS),
			List.of(
					new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "leather"))
			),
			0f,
			0f
	));

	public static final Holder<ArmorMaterial> NETHER_DIVE_GEAR_ARMOR_MATERIAL = DeferredRegistration.ARMOR_MATERIALS.register("netherdivegear", () -> new ArmorMaterial(
			Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
				map.put(Type.BOOTS, 0);
				map.put(Type.LEGGINGS, 0);
				map.put(Type.CHESTPLATE, 0);
				map.put(Type.HELMET, 0);
				map.put(Type.BODY, 0);
			}),
			9,
			SoundEvents.ARMOR_EQUIP_GENERIC,
			() -> Ingredient.of(Tags.Items.INGOTS_NETHERITE),
			List.of(
					new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "netherite"))
			),
			0f,
			0f
	));

	public static final Supplier<ArmorItem> DIVE_HELMET = DeferredRegistration.ITEMS.register("divehelmet", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, Type.HELMET));
	public static final Supplier<ArmorItem> DIVE_HELMET_LIGHTS = DeferredRegistration.ITEMS.register("divehelmetlighted", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, Type.HELMET));
	public static final Supplier<ArmorItem> DIVE_CHEST = DeferredRegistration.ITEMS.register("divechest", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, Type.CHESTPLATE));
	public static final Supplier<ArmorItem> DIVE_LEGS = DeferredRegistration.ITEMS.register("divelegs", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, Type.LEGGINGS));
	public static final Supplier<ArmorItem> DIVE_BOOTS = DeferredRegistration.ITEMS.register("diveboots", () -> new SDiveGear(DIVE_GEAR_ARMOR_MATERIAL, Type.BOOTS));

	public static final Supplier<ArmorItem> NETHER_DIVE_HELMET = DeferredRegistration.ITEMS.register("netherdivehelmet", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, Type.HELMET));
	public static final Supplier<ArmorItem> NETHER_DIVE_HELMET_LIGHTS = DeferredRegistration.ITEMS.register("netherdivehelmetlighted", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, Type.HELMET));
	public static final Supplier<ArmorItem> NETHER_DIVE_CHEST = DeferredRegistration.ITEMS.register("netherdivechest", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, Type.CHESTPLATE));
	public static final Supplier<ArmorItem> NETHER_DIVE_LEGS = DeferredRegistration.ITEMS.register("netherdivelegs", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, Type.LEGGINGS));
	public static final Supplier<ArmorItem> NETHER_DIVE_BOOTS = DeferredRegistration.ITEMS.register("netherdiveboots", () -> new SNetherDiveGear(NETHER_DIVE_GEAR_ARMOR_MATERIAL, Type.BOOTS));
	//?}

	//? if >=1.21.4 {
	/*private static ResourceKey<EquipmentAsset> equipmentAsset(String name)
	{
		return ResourceKey.create(EquipmentAssets.ROOT_ID, ResourceLocation.fromNamespaceAndPath(Reference.MODID, name));
	}
	*///?} else if >=1.21.2 {
	/*private static ResourceLocation equipmentAsset(String name)
	{
		return ResourceLocation.fromNamespaceAndPath(Reference.MODID, name);
	}
	*///?}

	public static void register() {}
}
