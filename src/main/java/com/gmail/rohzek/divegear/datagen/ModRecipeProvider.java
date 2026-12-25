package com.gmail.rohzek.divegear.datagen;

import java.util.concurrent.CompletableFuture;

import com.gmail.rohzek.divegear.armor.SArmor;
import com.gmail.rohzek.divegear.items.DiveGearItems;
import com.gmail.rohzek.divegear.lib.Reference;
import com.gmail.rohzek.divegear.recipe.TankUpgradeRecipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
//? if >=26.2 {
/*import net.minecraft.advancements.triggers.RecipeUnlockedTrigger;
*///?} else if >=1.21.11 {
/*import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
*///?} else {
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
//? if <1.21.4 {
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
//?}

//? if >=26.3 {
/*public class ModRecipeProvider extends RecipeProvider 
{
	private final net.minecraft.data.worldgen.BootstrapContext<net.minecraft.world.item.crafting.Recipe<?>> recipeContext;

	public ModRecipeProvider(net.minecraft.data.worldgen.BootstrapContext<net.minecraft.world.item.crafting.Recipe<?>> recipeOutput,
			net.minecraft.data.worldgen.BootstrapContext<net.minecraft.advancements.Advancement> advancementOutput)
	{
		super(recipeOutput, advancementOutput);
		this.recipeContext = recipeOutput;
	}

	@Override
	protected void buildRecipes() 
	{
		bootsUpgrades();
		chestplateUpgrades();
		helmetUpgrades();
		leggingsUpgrades();
		tankUpgrades();
		
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, DiveGearItems.DIVE_HELMET_CORE)
				.define('P', tag(Tags.Items.GLASS_PANES))
				.pattern("PPP")
				.pattern("P P")
				.pattern("PPP")
				.unlockedBy("has_redstone", has(Items.REDSTONE))
				.save(this.output);
	}
	
	// Smithing tank upgrades: 2 -> 4 -> 8 -> 16 -> 40 -> 60 minutes.
	private void tankUpgrades()
	{
		Item[] templates = {Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.NETHERITE_SCRAP};
		Item[] additions = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.NETHERITE_SCRAP, Items.NETHERITE_INGOT};
		for(int tier = 1; tier <= 5; tier++)
		{
			tankUpgrade("divechest_tier" + tier, templates[tier - 1], SArmor.DIVE_CHEST.get(), additions[tier - 1], tier);
			tankUpgrade("netherdivechest_tier" + tier, templates[tier - 1], SArmor.NETHER_DIVE_CHEST.get(), additions[tier - 1], tier);
		}
	}

	private void tankUpgrade(String name, Item template, Item tank, Item addition, int tier)
	{
		ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE,
				ResourceLocation.fromNamespaceAndPath(Reference.MODID, name));
		Advancement.Builder advancement = this.output.advancement()
				.addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(this.recipeContext.lookup(Registries.RECIPE).getOrThrow(key)))
				.addCriterion("has_material", has(tank))
				.rewards(AdvancementRewards.Builder.recipe(key))
				.requirements(AdvancementRequirements.Strategy.OR);
		this.output.accept(key, TankUpgradeRecipe.create(template, tank, addition, tank, tier),
				advancement.build(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "recipes/combat/" + name)));
	}

	private void bootsUpgrades() 
	{
		boots(Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_ORANGE, SArmor.DIVE_BOOTS.get());
		bootsn(Tags.Items.LEATHERS,  Items.NETHERITE_SCRAP, Tags.Items.DYES_RED, SArmor.NETHER_DIVE_BOOTS.get());
	}

	private void chestplateUpgrades() 
	{
		chestplate(Tags.Items.INGOTS_IRON, Tags.Items.OBSIDIANS, SArmor.DIVE_CHEST.get());
		chestplaten(Tags.Items.INGOTS_IRON, Items.NETHERITE_SCRAP, SArmor.NETHER_DIVE_CHEST.get());
	}

	private void helmetUpgrades() 
	{
		helmet(Tags.Items.GLASS_BLOCKS_TINTED, DiveGearItems.DIVE_HELMET_CORE, SArmor.DIVE_HELMET.get());
		helmetn(Items.NETHERITE_SCRAP, DiveGearItems.DIVE_HELMET_CORE, SArmor.NETHER_DIVE_HELMET.get());
		
		helmet_lighted(Tags.Items.DUSTS_GLOWSTONE, SArmor.DIVE_HELMET.get(), Tags.Items.DUSTS_REDSTONE, SArmor.DIVE_HELMET_LIGHTS.get());
		helmet_lighted(Tags.Items.DUSTS_GLOWSTONE, SArmor.NETHER_DIVE_HELMET.get(), Tags.Items.DUSTS_REDSTONE, SArmor.NETHER_DIVE_HELMET_LIGHTS.get());
	}

	private void leggingsUpgrades() 
	{
		leggings(Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_ORANGE, SArmor.DIVE_LEGS.get());
		leggings(Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_RED, SArmor.NETHER_DIVE_LEGS.get());
	}

	protected void boots(TagKey<Item> material_base, TagKey<Item> material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', tag(material_block))
				.define('D', tag(material_color))
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}
	
	protected void bootsn(TagKey<Item> material_base, ItemLike material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', material_block)
				.define('D', tag(material_color))
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}

	protected void chestplate(TagKey<Item> material_base, TagKey<Item> material_block,  ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', tag(material_block))
				.pattern("XBX")
				.pattern("B B")
				.pattern("XBX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}
	
	protected void chestplaten(TagKey<Item> material_base, ItemLike material_block,  ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', material_block)
				.pattern("XBX")
				.pattern("B B")
				.pattern("XBX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}

	protected void helmet( TagKey<Item> material_base, ItemLike material_block, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('C', material_block)
				.pattern("XXX")
				.pattern("XCX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}
	
	protected void helmetn( ItemLike material_base, ItemLike material_block, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('C', material_block)
				.pattern("XXX")
				.pattern("XCX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}
	
	protected void helmet_lighted(TagKey<Item> material_light, ItemLike material_helmet, TagKey<Item> material_power, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, result)
				.define('X', material_helmet)
				.define('L', tag(material_light))
				.define('P', tag(material_power))
				.pattern("L")
				.pattern("X")
				.pattern("P")
				.unlockedBy("has_material", has(material_helmet))
				.save(this.output);
	}

	protected void leggings(TagKey<Item> material_base, TagKey<Item> material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.items, RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', tag(material_block))
				.define('D', tag(material_color))
				.pattern("XXX")
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}


}*/
//?} else if >=1.21.2 {
/*public class ModRecipeProvider extends RecipeProvider 
{
	private final HolderLookup.Provider registries;

	public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output)
	{
		super(registries, output);
		this.registries = registries;
	}

	@Override
	protected void buildRecipes() 
	{
		bootsUpgrades();
		chestplateUpgrades();
		helmetUpgrades();
		leggingsUpgrades();
		tankUpgrades();
		
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.MISC, DiveGearItems.DIVE_HELMET_CORE)
				.define('P', tag(Tags.Items.GLASS_PANES))
				.pattern("PPP")
				.pattern("P P")
				.pattern("PPP")
				.unlockedBy("has_redstone", has(Items.REDSTONE))
				.save(this.output);
	}
	
	private void bootsUpgrades() 
	{
		boots(Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_ORANGE, SArmor.DIVE_BOOTS.get());
		bootsn(Tags.Items.LEATHERS,  Items.NETHERITE_SCRAP, Tags.Items.DYES_RED, SArmor.NETHER_DIVE_BOOTS.get());
	}

	private void chestplateUpgrades() 
	{
		chestplate(Tags.Items.INGOTS_IRON, Tags.Items.OBSIDIANS, SArmor.DIVE_CHEST.get());
		chestplaten(Tags.Items.INGOTS_IRON, Items.NETHERITE_SCRAP, SArmor.NETHER_DIVE_CHEST.get());
	}

	private void helmetUpgrades() 
	{
		helmet(Tags.Items.GLASS_BLOCKS_TINTED, DiveGearItems.DIVE_HELMET_CORE, SArmor.DIVE_HELMET.get());
		helmetn(Items.NETHERITE_SCRAP, DiveGearItems.DIVE_HELMET_CORE, SArmor.NETHER_DIVE_HELMET.get());
		
		helmet_lighted(Tags.Items.DUSTS_GLOWSTONE, SArmor.DIVE_HELMET.get(), Tags.Items.DUSTS_REDSTONE, SArmor.DIVE_HELMET_LIGHTS.get());
		helmet_lighted(Tags.Items.DUSTS_GLOWSTONE, SArmor.NETHER_DIVE_HELMET.get(), Tags.Items.DUSTS_REDSTONE, SArmor.NETHER_DIVE_HELMET_LIGHTS.get());
	}

	private void leggingsUpgrades() 
	{
		leggings(Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_ORANGE, SArmor.DIVE_LEGS.get());
		leggings(Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_RED, SArmor.NETHER_DIVE_LEGS.get());
	}

	protected void boots(TagKey<Item> material_base, TagKey<Item> material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', tag(material_block))
				.define('D', tag(material_color))
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}
	
	protected void bootsn(TagKey<Item> material_base, ItemLike material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', material_block)
				.define('D', tag(material_color))
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}

	protected void chestplate(TagKey<Item> material_base, TagKey<Item> material_block,  ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', tag(material_block))
				.pattern("XBX")
				.pattern("B B")
				.pattern("XBX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}
	
	protected void chestplaten(TagKey<Item> material_base, ItemLike material_block,  ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', material_block)
				.pattern("XBX")
				.pattern("B B")
				.pattern("XBX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}

	protected void helmet( TagKey<Item> material_base, ItemLike material_block, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('C', material_block)
				.pattern("XXX")
				.pattern("XCX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}
	
	protected void helmetn( ItemLike material_base, ItemLike material_block, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('C', material_block)
				.pattern("XXX")
				.pattern("XCX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}
	
	protected void helmet_lighted(TagKey<Item> material_light, ItemLike material_helmet, TagKey<Item> material_power, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.COMBAT, result)
				.define('X', material_helmet)
				.define('L', tag(material_light))
				.define('P', tag(material_power))
				.pattern("L")
				.pattern("X")
				.pattern("P")
				.unlockedBy("has_material", has(material_helmet))
				.save(this.output);
	}

	protected void leggings(TagKey<Item> material_base, TagKey<Item> material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), RecipeCategory.COMBAT, result)
				.define('X', tag(material_base))
				.define('B', tag(material_block))
				.define('D', tag(material_color))
				.pattern("XXX")
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(this.output);
	}


	// Smithing tank upgrades: 2 -> 4 -> 8 -> 16 -> 40 -> 60 minutes.
	private void tankUpgrades()
	{
		Item[] templates = {Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.NETHERITE_SCRAP};
		Item[] additions = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.NETHERITE_SCRAP, Items.NETHERITE_INGOT};
		for(int tier = 1; tier <= 5; tier++)
		{
			tankUpgrade("divechest_tier" + tier, templates[tier - 1], SArmor.DIVE_CHEST.get(), additions[tier - 1], tier);
			tankUpgrade("netherdivechest_tier" + tier, templates[tier - 1], SArmor.NETHER_DIVE_CHEST.get(), additions[tier - 1], tier);
		}
	}

	private void tankUpgrade(String name, Item template, Item tank, Item addition, int tier)
	{
		ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE,
				ResourceLocation.fromNamespaceAndPath(Reference.MODID, name));
		Advancement.Builder advancement = this.output.advancement()
				.addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(key))
				.addCriterion("has_material", has(tank))
				.rewards(AdvancementRewards.Builder.recipe(key))
				.requirements(AdvancementRequirements.Strategy.OR);
		this.output.accept(key, TankUpgradeRecipe.create(template, tank, addition, tank, tier),
				advancement.build(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "recipes/combat/" + name)));
	}

	public static class Runner extends RecipeProvider.Runner
	{
		public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
		{
			super(output, registries);
		}

		@Override
		protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output)
		{
			return new ModRecipeProvider(registries, output);
		}

		@Override
		public String getName()
		{
			return "Simple Diving Gear Recipes";
		}
	}
}*/
//?} else {
public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder 
{
	public ModRecipeProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) 
	{
		super(packOutput, lookupProvider);
	}

	@Override
	protected void buildRecipes(RecipeOutput recipeOutput) 
	{
		bootsUpgrades(recipeOutput);
		chestplateUpgrades(recipeOutput);
		helmetUpgrades(recipeOutput);
		leggingsUpgrades(recipeOutput);
		tankUpgrades(recipeOutput);
		
		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, DiveGearItems.DIVE_HELMET_CORE)
				.define('P', Tags.Items.GLASS_PANES)
				.pattern("PPP")
				.pattern("P P")
				.pattern("PPP")
				.unlockedBy("has_redstone", has(Items.REDSTONE))
				.save(recipeOutput);
	}
	
	private static void bootsUpgrades(RecipeOutput recipeOutput) 
	{
		boots(recipeOutput, Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_ORANGE, SArmor.DIVE_BOOTS.get());
		bootsn(recipeOutput, Tags.Items.LEATHERS,  Items.NETHERITE_SCRAP, Tags.Items.DYES_RED, SArmor.NETHER_DIVE_BOOTS.get());
	}

	private static void chestplateUpgrades(RecipeOutput recipeOutput) 
	{
		chestplate(recipeOutput, Tags.Items.INGOTS_IRON, Tags.Items.OBSIDIANS, SArmor.DIVE_CHEST.get());
		chestplaten(recipeOutput, Tags.Items.INGOTS_IRON, Items.NETHERITE_SCRAP, SArmor.NETHER_DIVE_CHEST.get());
	}

	private static void helmetUpgrades(RecipeOutput recipeOutput) 
	{
		helmet(recipeOutput, Tags.Items.GLASS_BLOCKS_TINTED, DiveGearItems.DIVE_HELMET_CORE, SArmor.DIVE_HELMET.get());
		helmetn(recipeOutput, Items.NETHERITE_SCRAP, DiveGearItems.DIVE_HELMET_CORE, SArmor.NETHER_DIVE_HELMET.get());
		
		helmet_lighted(recipeOutput, Tags.Items.DUSTS_GLOWSTONE, SArmor.DIVE_HELMET.get(), Tags.Items.DUSTS_REDSTONE, SArmor.DIVE_HELMET_LIGHTS.get());
		helmet_lighted(recipeOutput, Tags.Items.DUSTS_GLOWSTONE, SArmor.NETHER_DIVE_HELMET.get(), Tags.Items.DUSTS_REDSTONE, SArmor.NETHER_DIVE_HELMET_LIGHTS.get());
	}

	private static void leggingsUpgrades(RecipeOutput recipeOutput) 
	{
		leggings(recipeOutput, Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_ORANGE, SArmor.DIVE_LEGS.get());
		leggings(recipeOutput, Tags.Items.LEATHERS, Tags.Items.OBSIDIANS, Tags.Items.DYES_RED, SArmor.NETHER_DIVE_LEGS.get());
	}

	protected static void boots(RecipeOutput recipeOutput, TagKey<Item> material_base, TagKey<Item> material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('B', material_block)
				.define('D', material_color)
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(recipeOutput);
	}
	
	protected static void bootsn(RecipeOutput recipeOutput, TagKey<Item> material_base, ItemLike material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('B', material_block)
				.define('D', material_color)
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(recipeOutput);
	}

	protected static void chestplate(RecipeOutput recipeOutput, TagKey<Item> material_base, TagKey<Item> material_block,  ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('B', material_block)
				.pattern("XBX")
				.pattern("B B")
				.pattern("XBX")
				.unlockedBy("has_material", has(material_base))
				.save(recipeOutput);
	}
	
	protected static void chestplaten(RecipeOutput recipeOutput, TagKey<Item> material_base, ItemLike material_block,  ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('B', material_block)
				.pattern("XBX")
				.pattern("B B")
				.pattern("XBX")
				.unlockedBy("has_material", has(material_base))
				.save(recipeOutput);
	}

	protected static void helmet(RecipeOutput recipeOutput,  TagKey<Item> material_base, ItemLike material_block, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('C', material_block)
				.pattern("XXX")
				.pattern("XCX")
				.unlockedBy("has_material", has(material_base))
				.save(recipeOutput);
	}
	
	protected static void helmetn(RecipeOutput recipeOutput,  ItemLike material_base, ItemLike material_block, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('C', material_block)
				.pattern("XXX")
				.pattern("XCX")
				.unlockedBy("has_material", has(material_base))
				.save(recipeOutput);
	}
	
	protected static void helmet_lighted(RecipeOutput recipeOutput, TagKey<Item> material_light, ItemLike material_helmet, TagKey<Item> material_power, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
				.define('X', material_helmet)
				.define('L', material_light)
				.define('P', material_power)
				.pattern("L")
				.pattern("X")
				.pattern("P")
				.unlockedBy("has_material", has(material_helmet))
				.save(recipeOutput);
	}

	protected static void leggings(RecipeOutput recipeOutput, TagKey<Item> material_base, TagKey<Item> material_block, TagKey<Item> material_color, ItemLike result) 
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
				.define('X', material_base)
				.define('B', material_block)
				.define('D', material_color)
				.pattern("XXX")
				.pattern("XBX")
				.pattern("XDX")
				.unlockedBy("has_material", has(material_base))
				.save(recipeOutput);
	}

	/** Smithing tank upgrades: 2 -> 4 -> 8 -> 16 -> 40 -> 60 minutes. */
	private static void tankUpgrades(RecipeOutput recipeOutput)
	{
		Item[] templates = {Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.NETHERITE_SCRAP};
		Item[] additions = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.NETHERITE_SCRAP, Items.NETHERITE_INGOT};
		for(int tier = 1; tier <= 5; tier++)
		{
			tankUpgrade(recipeOutput, "divechest_tier" + tier, templates[tier - 1], SArmor.DIVE_CHEST.get(), additions[tier - 1], tier);
			tankUpgrade(recipeOutput, "netherdivechest_tier" + tier, templates[tier - 1], SArmor.NETHER_DIVE_CHEST.get(), additions[tier - 1], tier);
		}
	}

	private static void tankUpgrade(RecipeOutput recipeOutput, String name, Item template, Item tank, Item addition, int tier)
	{
		ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Reference.MODID, name);
		Advancement.Builder advancement = recipeOutput.advancement()
				.addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
				.addCriterion("has_material", has(tank))
				.rewards(AdvancementRewards.Builder.recipe(id))
				.requirements(AdvancementRequirements.Strategy.OR);
		recipeOutput.accept(id, TankUpgradeRecipe.create(template, tank, addition, tank, tier),
				advancement.build(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "recipes/combat/" + name)));
	}

}
//?}
