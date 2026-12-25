package com.gmail.rohzek.divegear.datagen;

import com.gmail.rohzek.divegear.lib.DeferredRegistration;
import com.gmail.rohzek.divegear.lib.Reference;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
//? if >=1.21.4 {
/*import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
*///?} else {
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
//?}

//? if >=1.21.4 {
/*public class ModItemModelProvider extends ModelProvider
{
	public ModItemModelProvider(PackOutput packOutput)
	{
		super(packOutput, Reference.MODID);
	}

	@Override
	protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels)
	{
		for (DeferredHolder<Item, ? extends Item> entry : DeferredRegistration.ITEMS.getEntries())
		{
			itemModels.generateFlatItem(entry.get(), ModelTemplates.FLAT_ITEM);
		}
	}
}
*///?} else {
public class ModItemModelProvider extends ItemModelProvider 
{
	public ModItemModelProvider(PackOutput packOutput, ExistingFileHelper existingFileHelper) 
	{
		super(packOutput, Reference.MODID, existingFileHelper);
	}

	@Override
	protected void registerModels() 
	{
		for (DeferredHolder<Item, ? extends Item> entry : DeferredRegistration.ITEMS.getEntries()) 
		{
			simpleItem(entry.get());
		}
	}

	protected ItemModelBuilder simpleItem(Item item) 
	{
		return withExistingParent(BuiltInRegistries.ITEM.getKey(item).getPath(), ResourceLocation.withDefaultNamespace("item/generated")).texture("layer0", ResourceLocation.fromNamespaceAndPath(modid, "item/" + BuiltInRegistries.ITEM.getKey(item).getPath()));
	}
}
//?}
