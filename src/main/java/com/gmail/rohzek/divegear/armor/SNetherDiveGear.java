package com.gmail.rohzek.divegear.armor;

//? if >=1.21.2 {
/*import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
//?}

/**
 * Lava suit pieces. Behavior is in SuitTickHandler; this only swaps the
 * armor texture, tank item, and tooltip wording to the coolant versions.
 */
public class SNetherDiveGear extends SDiveGear
{
	//? if >=1.21.2 {
	/*public SNetherDiveGear(ArmorMaterial material, ArmorType type, Item.Properties properties)
	{
		super(material, type, properties, "netherdivegear", () -> SArmor.NETHER_DIVE_CHEST.get(),
				"display.simpledivegear.coolantleft", "display.simpledivegear.coolantempty");
	}
	*///?} else {
	public SNetherDiveGear(Holder<ArmorMaterial> mat, Type equipSlot)
	{
		super(mat, equipSlot, "netherdivegear", () -> SArmor.NETHER_DIVE_CHEST.get(),
				"display.simpledivegear.coolantleft", "display.simpledivegear.coolantempty");
	}
	//?}
}
