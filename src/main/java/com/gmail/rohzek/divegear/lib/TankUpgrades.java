package com.gmail.rohzek.divegear.lib;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/**
 * Smithing-table tank upgrade tiers.
 *
 * Tier 0 is the base tank. Its capacity is the minutesOfAir config value
 * (default 2 minutes). Each upgrade tier raises the capacity to at least
 * the tier's minutes; if a server configures minutesOfAir higher than a
 * tier, the config wins, so upgrading never shrinks a tank.
 *
 * The tier is stored on the stack in the simpledivegear:tank_tier data
 * component (absent = tier 0, so pre-11.1.0 tanks keep working). Charge
 * is still stored as item damage in milliseconds; upgrading preserves
 * the remaining fraction of the tank.
 */
public class TankUpgrades
{
	public static final int[] TIER_MINUTES = {2, 4, 8, 16, 40, 60};
	public static final int MAX_TIER = TIER_MINUTES.length - 1;

	public static int tier(ItemStack stack)
	{
		Integer tier = stack.get(DeferredRegistration.TANK_TIER.get());
		if(tier == null)
		{
			return 0;
		}
		return Math.max(0, Math.min(MAX_TIER, tier));
	}

	public static int capacityMinutes(ItemStack stack)
	{
		return Math.max(ConfigurationManager.GENERAL.minutesOfAir.get(), TIER_MINUTES[tier(stack)]);
	}

	public static int capacityMs(ItemStack stack)
	{
		return capacityMinutes(stack) * 60 * 1000;
	}

	public static int remainingMs(ItemStack stack)
	{
		return Math.max(0, capacityMs(stack) - stack.getDamageValue());
	}

	/**
	 * Keep the MAX_DAMAGE component in sync with the real capacity so the
	 * durability bar and getMaxDamage() agree with the air supply on
	 * versions where max damage is component-driven.
	 */
	public static void ensureMaxDamage(ItemStack stack)
	{
		int capacity = capacityMs(stack);
		Integer maxDamage = stack.get(DataComponents.MAX_DAMAGE);
		if(maxDamage == null || maxDamage != capacity)
		{
			stack.set(DataComponents.MAX_DAMAGE, capacity);
		}
		if(stack.getDamageValue() > capacity)
		{
			stack.setDamageValue(capacity);
		}
	}

	/**
	 * Move a tank to a new tier, preserving the remaining fraction of
	 * air/coolant (a half-full tank stays half-full).
	 */
	public static void setTierPreservingFraction(ItemStack stack, int newTier)
	{
		int oldCapacity = capacityMs(stack);
		int remaining = remainingMs(stack);
		stack.set(DeferredRegistration.TANK_TIER.get(), Math.max(0, Math.min(MAX_TIER, newTier)));
		int newCapacity = capacityMs(stack);
		int newRemaining = oldCapacity <= 0 ? newCapacity
				: (int) Math.round((double) remaining * newCapacity / oldCapacity);
		ensureMaxDamage(stack);
		stack.setDamageValue(Math.max(0, newCapacity - newRemaining));
	}
}
