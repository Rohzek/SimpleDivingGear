package com.gmail.rohzek.divegear.armor;

import com.gmail.rohzek.divegear.items.DiveGearItems;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * The suits' built-in enchantments, restored from Erika's original
 * (commented-out) onCraftedBy code:
 *
 * Water suit: helmet Respiration I, tank Aqua Affinity, pants Swift
 * Sneak I, flippers Depth Strider I.
 * Lava suit: Fire Protection I on every piece.
 *
 * These are intrinsic to the gear: they are applied when crafted, shown
 * in the creative tab, preserved through smithing tank upgrades, and
 * re-applied while worn, so a grindstone cannot strip them permanently.
 * The pieces still cannot be enchanted further at a table/anvil.
 */
public class SuitEnchantments
{
	public static ResourceKey<Enchantment> enchantmentFor(Item item)
	{
		if(item == SArmor.DIVE_HELMET.get() || item == SArmor.DIVE_HELMET_LIGHTS.get())
		{
			return Enchantments.RESPIRATION;
		}
		if(item == SArmor.DIVE_CHEST.get())
		{
			return Enchantments.AQUA_AFFINITY;
		}
		if(item == SArmor.DIVE_LEGS.get())
		{
			return Enchantments.SWIFT_SNEAK;
		}
		if(item == SArmor.DIVE_BOOTS.get())
		{
			return Enchantments.DEPTH_STRIDER;
		}
		if(item == SArmor.NETHER_DIVE_HELMET.get() || item == SArmor.NETHER_DIVE_HELMET_LIGHTS.get()
				|| item == SArmor.NETHER_DIVE_CHEST.get() || item == SArmor.NETHER_DIVE_LEGS.get()
				|| item == SArmor.NETHER_DIVE_BOOTS.get())
		{
			return Enchantments.FIRE_PROTECTION;
		}
		return null;
	}

	public static void ensure(ItemStack stack, HolderLookup.Provider registries)
	{
		if(stack.isEmpty() || registries == null)
		{
			return;
		}
		ResourceKey<Enchantment> key = enchantmentFor(stack.getItem());
		if(key == null)
		{
			return;
		}
		Holder<Enchantment> holder = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
		if(EnchantmentHelper.getItemEnchantmentLevel(holder, stack) < 1)
		{
			stack.enchant(holder, 1);
		}
	}

	/** Creative-tab / display stack with its built-in enchantment applied. */
	public static ItemStack displayStack(Item item, HolderLookup.Provider registries)
	{
		ItemStack stack = new ItemStack(item);
		if(item != DiveGearItems.DIVE_HELMET_CORE.get())
		{
			ensure(stack, registries);
		}
		return stack;
	}
}
