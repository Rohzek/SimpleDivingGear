package com.gmail.rohzek.divegear.armor;

import com.gmail.rohzek.divegear.lib.ConfigurationManager;
import com.gmail.rohzek.divegear.lib.LogHelper;
import com.gmail.rohzek.divegear.lib.Reference;
import com.gmail.rohzek.divegear.lib.TankUpgrades;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Single server-side tick handler for both suits.
 *
 * The air/coolant logic used to live in ArmorItem.inventoryTick, which runs
 * once per equipped piece, so drain rate depended on how many pieces were
 * worn and damage/repair calls could cancel each other out (helmet + tank
 * without pants never ran out of air). Running once per player per tick
 * makes the timer exact: a full tank lasts minutesOfAir minutes.
 *
 * Tank charge is stored as item damage in milliseconds, like before.
 * One tick is 50ms, so draining adds 50 damage per tick.
 */
@EventBusSubscriber(modid = Reference.MODID)
public class SuitTickHandler
{
	private static final int MS_PER_TICK = 50;
	private static final String FLIGHT_FLAG = Reference.MODID + ":granted_flight";
	//? if >=1.21.5 {
	/*private static final net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> SLOWNESS_EFFECT = MobEffects.SLOWNESS;
	private static final net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> MINING_FATIGUE_EFFECT = MobEffects.MINING_FATIGUE;
	*///?} else {
	private static final net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> SLOWNESS_EFFECT = MobEffects.MOVEMENT_SLOWDOWN;
	private static final net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> MINING_FATIGUE_EFFECT = MobEffects.DIG_SLOWDOWN;
	//?}

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event)
	{
		Player player = event.getEntity();

		// All suit logic is server authoritative. The client only renders
		// the air counter overlay.
		if(player.level().isClientSide())
		{
			return;
		}

		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
		ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
		ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
		ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);

		// Built-in enchantments are intrinsic: re-apply while worn so a
		// grindstone (or an older un-enchanted stack) cannot strip them.
		// ensure() is a no-op when the enchantment is already present.
		SuitEnchantments.ensure(head, player.level().registryAccess());
		SuitEnchantments.ensure(chest, player.level().registryAccess());
		SuitEnchantments.ensure(legs, player.level().registryAccess());
		SuitEnchantments.ensure(feet, player.level().registryAccess());
		if(is(chest, SArmor.DIVE_CHEST.get()) || is(chest, SArmor.NETHER_DIVE_CHEST.get()))
		{
			TankUpgrades.ensureMaxDamage(chest);
		}

		if(ConfigurationManager.GENERAL.invincibleArmor.get())
		{
			repairArmor(head, legs, feet);
		}

		// We don't care about the player's statuses if not in survival
		if(player.isCreative() || player.isSpectator())
		{
			return;
		}

		boolean inWater = player.isInWater();
		boolean eyeInWater = player.isUnderWater();
		boolean inLava = player.isInLava();
		boolean eyeInLava = player.isEyeInFluidType(Fluids.LAVA.getFluidType());

		boolean waterHelmet = is(head, SArmor.DIVE_HELMET.get()) || is(head, SArmor.DIVE_HELMET_LIGHTS.get());
		boolean waterTank = is(chest, SArmor.DIVE_CHEST.get());
		boolean waterLegs = is(legs, SArmor.DIVE_LEGS.get());
		boolean waterBoots = is(feet, SArmor.DIVE_BOOTS.get());
		boolean anyWaterPiece = waterHelmet || waterTank || waterLegs || waterBoots;

		boolean netherHelmet = is(head, SArmor.NETHER_DIVE_HELMET.get()) || is(head, SArmor.NETHER_DIVE_HELMET_LIGHTS.get());
		boolean netherTank = is(chest, SArmor.NETHER_DIVE_CHEST.get());
		boolean netherLegs = is(legs, SArmor.NETHER_DIVE_LEGS.get());
		boolean netherBoots = is(feet, SArmor.NETHER_DIVE_BOOTS.get());
		boolean anyNetherPiece = netherHelmet || netherTank || netherLegs || netherBoots;

		// --- Water suit ---
		if(waterHelmet && is(head, SArmor.DIVE_HELMET_LIGHTS.get()) && eyeInWater)
		{
			player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 5, 0, false, false));
		}

		if(waterHelmet && waterTank)
		{
			if(eyeInWater)
			{
				if(hasCharge(chest))
				{
					player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 5, 0, false, false));
					player.setAirSupply(player.getMaxAirSupply());
					drainTank(chest);
				}
			}
			else
			{
				// Head is out of the water, tank refills
				refillTank(chest);
			}
		}
		else if(waterTank && !eyeInWater)
		{
			refillTank(chest);
		}

		// --- Nether suit ---
		if(netherHelmet && is(head, SArmor.NETHER_DIVE_HELMET_LIGHTS.get()) && eyeInLava)
		{
			player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 5, 0, false, false));
		}

		if(netherHelmet && netherTank)
		{
			if(inLava && hasCharge(chest))
			{
				player.extinguishFire();
				player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 5, 0, false, false));
			}

			if(eyeInLava)
			{
				if(hasCharge(chest))
				{
					player.setAirSupply(player.getMaxAirSupply());
					drainTank(chest);
				}
			}
			else
			{
				refillTank(chest);
			}
		}
		else if(netherTank && !eyeInLava)
		{
			refillTank(chest);
		}

		// --- Mobility: legs + boots let you swim/fly in the suit's fluid ---
		boolean swimWater = waterLegs && waterBoots && inWater;
		boolean swimLava = netherLegs && netherBoots && inLava;

		if(swimWater || swimLava)
		{
			grantFlight(player);
		}
		else
		{
			removeFlight(player);
		}

		// --- Land penalties: the suits are heavy out of their fluid ---
		if(anyWaterPiece && !inWater)
		{
			player.addEffect(new MobEffectInstance(SLOWNESS_EFFECT, 5, 0, false, false));
		}

		if(waterTank && !inWater)
		{
			player.addEffect(new MobEffectInstance(MINING_FATIGUE_EFFECT, 5, 0, false, false));
		}

		if(anyNetherPiece && !inLava)
		{
			player.addEffect(new MobEffectInstance(SLOWNESS_EFFECT, 5, 0, false, false));
		}

		if(netherTank && !inLava)
		{
			player.addEffect(new MobEffectInstance(MINING_FATIGUE_EFFECT, 5, 0, false, false));
		}
	}

	private static boolean is(ItemStack stack, Item item)
	{
		return !stack.isEmpty() && stack.getItem() == item;
	}

	/**
	 * True if the tank still has air/coolant, or if the config disables
	 * air consumption entirely (unlimited air).
	 */
	private static boolean hasCharge(ItemStack chest)
	{
		if(!ConfigurationManager.GENERAL.consumeAir.get())
		{
			return true;
		}

		return TankUpgrades.remainingMs(chest) > 0;
	}

	private static void drainTank(ItemStack chest)
	{
		if(!ConfigurationManager.GENERAL.consumeAir.get())
		{
			return;
		}

		TankUpgrades.ensureMaxDamage(chest);
		int capacity = TankUpgrades.capacityMs(chest);
		int damage = Math.min(chest.getDamageValue() + MS_PER_TICK, capacity);
		chest.setDamageValue(damage);
		LogHelper.Debug("Tank draining. Damage is at: " + damage + " Capacity is: " + capacity);
	}

	private static void refillTank(ItemStack chest)
	{
		if(!ConfigurationManager.GENERAL.consumeAir.get())
		{
			return;
		}

		TankUpgrades.ensureMaxDamage(chest);
		int refill = MS_PER_TICK * ConfigurationManager.GENERAL.airReturnSpeed.get();
		chest.setDamageValue(Math.max(chest.getDamageValue() - refill, 0));
	}

	/**
	 * Head, legs, and feet repair themselves if the config allows it.
	 * The chest piece is the tank, its damage is the air supply, so it
	 * is never repaired here.
	 */
	private static void repairArmor(ItemStack head, ItemStack legs, ItemStack feet)
	{
		if(is(head, SArmor.DIVE_HELMET.get()) || is(head, SArmor.DIVE_HELMET_LIGHTS.get())
				|| is(head, SArmor.NETHER_DIVE_HELMET.get()) || is(head, SArmor.NETHER_DIVE_HELMET_LIGHTS.get()))
		{
			if(head.isDamaged())
			{
				head.setDamageValue(0);
			}
		}

		if(is(legs, SArmor.DIVE_LEGS.get()) || is(legs, SArmor.NETHER_DIVE_LEGS.get()))
		{
			if(legs.isDamaged())
			{
				legs.setDamageValue(0);
			}
		}

		if(is(feet, SArmor.DIVE_BOOTS.get()) || is(feet, SArmor.NETHER_DIVE_BOOTS.get()))
		{
			if(feet.isDamaged())
			{
				feet.setDamageValue(0);
			}
		}
	}

	/**
	 * TODO: Figure out the new way of the deprecated mayfly option, for when it gets removed.
	 * We remember that *we* granted flight so we never strip flight granted
	 * by creative mode or another mod.
	 */
	@SuppressWarnings("deprecation")
	private static void grantFlight(Player player)
	{
		if(!player.getAbilities().mayfly)
		{
			player.getPersistentData().putBoolean(FLIGHT_FLAG, true);
		}

		player.getAbilities().flying = true;
		player.getAbilities().mayfly = true;
	}

	@SuppressWarnings("deprecation")
	private static void removeFlight(Player player)
	{
		//? if >=1.21.5 {
		/*if(player.getPersistentData().getBooleanOr(FLIGHT_FLAG, false))
		*///?} else {
		if(player.getPersistentData().getBoolean(FLIGHT_FLAG))
		//?}
		{
			player.getPersistentData().remove(FLIGHT_FLAG);
			player.getAbilities().flying = false;
			player.getAbilities().mayfly = false;
		}
	}
}
