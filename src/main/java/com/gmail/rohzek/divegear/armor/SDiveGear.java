package com.gmail.rohzek.divegear.armor;

import java.util.List;
import java.util.function.Supplier;

import com.gmail.rohzek.divegear.lib.ConfigurationManager;
import com.gmail.rohzek.divegear.lib.Reference;
import com.gmail.rohzek.divegear.lib.TankUpgrades;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
//? if <1.21.5 {
import net.minecraft.world.item.ArmorItem;
//?}
import net.minecraft.world.item.Item;
//? if >=1.21.2 {
/*import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterial.Layer;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Armor pieces for both suits. All behavior (air, coolant, mobility,
 * penalties) lives in SuitTickHandler, which ticks once per player.
 * The chest piece stores its remaining air/coolant as item damage in
 * milliseconds, so max damage is minutesOfAir minutes worth.
 */
//? if >=1.21.5 {
/*public class SDiveGear extends Item
*///?} else {
public class SDiveGear extends ArmorItem
//?}
{
	private final String textureName;
	private final Supplier<Item> tankItem;
	private final String chargeLeftKey;
	private final String chargeEmptyKey;

	//? if >=1.21.5 {
	/*public SDiveGear(ArmorMaterial material, ArmorType type, Item.Properties properties)
	{
		this(material, type, properties, "divegear", () -> SArmor.DIVE_CHEST.get(),
				"display.simpledivegear.airleft", "display.simpledivegear.airempty");
	}

	protected SDiveGear(ArmorMaterial material, ArmorType type, Item.Properties properties, String textureName,
			Supplier<Item> tankItem, String chargeLeftKey, String chargeEmptyKey)
	{
		super(properties.humanoidArmor(material, type).stacksTo(1));
		this.textureName = textureName;
		this.tankItem = tankItem;
		this.chargeLeftKey = chargeLeftKey;
		this.chargeEmptyKey = chargeEmptyKey;
	}
	*///?} else if >=1.21.2 {
	/*public SDiveGear(ArmorMaterial material, ArmorType type, Item.Properties properties)
	{
		this(material, type, properties, "divegear", () -> SArmor.DIVE_CHEST.get(),
				"display.simpledivegear.airleft", "display.simpledivegear.airempty");
	}

	protected SDiveGear(ArmorMaterial material, ArmorType type, Item.Properties properties, String textureName,
			Supplier<Item> tankItem, String chargeLeftKey, String chargeEmptyKey)
	{
		super(material, type, properties.stacksTo(1));
		this.textureName = textureName;
		this.tankItem = tankItem;
		this.chargeLeftKey = chargeLeftKey;
		this.chargeEmptyKey = chargeEmptyKey;
	}
	*///?} else {
	public SDiveGear(Holder<ArmorMaterial> mat, Type equipSlot)
	{
		this(mat, equipSlot, "divegear", () -> SArmor.DIVE_CHEST.get(),
				"display.simpledivegear.airleft", "display.simpledivegear.airempty");
	}

	protected SDiveGear(Holder<ArmorMaterial> mat, Type equipSlot, String textureName,
			Supplier<Item> tankItem, String chargeLeftKey, String chargeEmptyKey)
	{
		super(mat, equipSlot, new Item.Properties().stacksTo(1));
		this.textureName = textureName;
		this.tankItem = tankItem;
		this.chargeLeftKey = chargeLeftKey;
		this.chargeEmptyKey = chargeEmptyKey;
	}
	//?}

	@Override
	public boolean isDamageable(ItemStack stack)
	{
		return true;
	}

	@Override
	public int getMaxDamage(ItemStack stack)
	{
		return TankUpgrades.capacityMs(stack);
	}

	/**
	 * Restore the suit's built-in enchantment when crafted (Erika's
	 * original onCraftedBy, re-enabled). SuitEnchantments also covers
	 * creative-tab stacks, smithing upgrades, and re-applying while worn.
	 */
	//? if >=1.21.5 {
	/*@Override
	public void onCraftedBy(ItemStack stack, net.minecraft.world.entity.player.Player player)
	{
		SuitEnchantments.ensure(stack, player.level().registryAccess());
		if(stack.getItem() == tankItem.get())
		{
			TankUpgrades.ensureMaxDamage(stack);
		}
	}
	*///?} else {
	@Override
	public void onCraftedBy(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player)
	{
		SuitEnchantments.ensure(stack, level.registryAccess());
		if(stack.getItem() == tankItem.get())
		{
			TankUpgrades.ensureMaxDamage(stack);
		}
	}
	//?}

	//? if <1.21.4 {
	@Override
	public boolean isRepairable(ItemStack stack)
	{
		return false;
	}
	//?}

	//? if <1.21.2 {
	@Override
	public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair)
	{
		return false;
	}
	//?}

	@Override
	public boolean isFoil(ItemStack stack)
	{
		return false;
	}

	//? if <1.21.2 {
	@Override
	public boolean isEnchantable(ItemStack stack)
	{
		return false;
	}
	//?}

	//? if <1.21.4 {
	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book)
	{
		return false;
	}
	//?}

	//? if <1.21.2 {
	@Override
	public @org.jetbrains.annotations.Nullable ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, Layer layer, boolean innerModel)
	{
		return ResourceLocation.fromNamespaceAndPath(Reference.MODID, "textures/models/armor/" + textureName + (slot == EquipmentSlot.LEGS ? "_layer_2" : "_layer_1") + ".png");
	}
	//?}

	//? if >=1.21.5 {
	/*@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltips, TooltipFlag tooltipFlag)
	{
		if(stack.getItem() == tankItem.get())
		{
			long milliseconds = TankUpgrades.remainingMs(stack);

			long minutes = (milliseconds / 1000) / 60;
			long seconds = (milliseconds / 1000) % 60;

			if(milliseconds <= 0)
			{
				tooltips.accept(Component.translatable(chargeEmptyKey));
			}
			else
			{
				tooltips.accept(Component.literal(I18n.get(chargeLeftKey) + ": " + minutes + ":" + (seconds < 10 ? "0" + seconds : seconds)));
			}
			tooltips.accept(Component.translatable("display.simpledivegear.tanktier",
					TankUpgrades.tier(stack), TankUpgrades.capacityMinutes(stack)));
		}
	}
	*///?} else {
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltips, TooltipFlag tooltipFlag)
	{
		if(stack.getItem() == tankItem.get())
		{
			long milliseconds = TankUpgrades.remainingMs(stack);

			long minutes = (milliseconds / 1000) / 60;
			long seconds = (milliseconds / 1000) % 60;

			if(milliseconds <= 0)
			{
				tooltips.add(Component.translatable(chargeEmptyKey));
			}
			else
			{
				tooltips.add(Component.literal(I18n.get(chargeLeftKey) + ": " + minutes + ":" + (seconds < 10 ? "0" + seconds : seconds)));
			}
			tooltips.add(Component.translatable("display.simpledivegear.tanktier",
					TankUpgrades.tier(stack), TankUpgrades.capacityMinutes(stack)));
		}
	}
	//?}
}
