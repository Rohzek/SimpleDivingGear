package com.gmail.rohzek.divegear.datagen;

import java.util.concurrent.CompletableFuture;

import com.gmail.rohzek.divegear.lib.Reference;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
//? if <1.21.4 {
import net.neoforged.neoforge.common.data.ExistingFileHelper;
//?}

//? if >=1.21.6 {
/*@EventBusSubscriber(modid = Reference.MODID)
*///?} else {
@EventBusSubscriber(modid = Reference.MODID, bus = EventBusSubscriber.Bus.MOD)
//?}
public class DataGenerators
{
	//? if >=1.21.4 {
	/*@SubscribeEvent
	public static void gatherDataClient(GatherDataEvent.Client event)
	{
		event.createProvider(ModItemModelProvider::new);
	}
	*///?}

	//? if >=1.21.4 && <26.3 {
	/*@SubscribeEvent
	public static void gatherDataServer(GatherDataEvent.Server event)
	{
		event.createProvider(ModRecipeProvider.Runner::new);
	}
	*///?}

	//? if >=26.3 {
	/*@SubscribeEvent
	public static void gatherRecipes(net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent event)
	{
		event.recipe(ModRecipeProvider::new);
	}
	*///?}

	//? if <1.21.4 {
	@SubscribeEvent
	public static void gatherData(GatherDataEvent event)
	{
		DataGenerator dataGenerator = event.getGenerator();
		PackOutput packOutput = dataGenerator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
		ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

		//? if >=1.21.2 {
		/*dataGenerator.addProvider(event.includeServer(), new ModRecipeProvider.Runner(packOutput, lookupProvider));
		*///?} else {
		dataGenerator.addProvider(event.includeServer(), new ModRecipeProvider(packOutput, lookupProvider));
		//?}
		dataGenerator.addProvider(event.includeClient(), new ModItemModelProvider(packOutput, existingFileHelper));
	}
	//?}
}
