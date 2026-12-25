package com.gmail.rohzek.divegear.recipe;

import java.util.Optional;

import com.gmail.rohzek.divegear.armor.SuitEnchantments;
import com.gmail.rohzek.divegear.lib.DeferredRegistration;
import com.gmail.rohzek.divegear.lib.TankUpgrades;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=26.1 {
/*import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
*///?} else if >=1.21.5 {
/*import net.minecraft.world.item.crafting.TransmuteResult;
*///?}
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;

/**
 * Smithing-table tank upgrade. Behaves like a vanilla smithing transform
 * (same slots, recipe-book display, and placement), except:
 *
 * - it only matches a tank of exactly the previous tier, and
 * - assembling copies the base tank and moves it to the new tier while
 *   preserving the remaining air/coolant fraction, instead of copying
 *   the raw damage value into the larger tank.
 *
 * The result stack/template in the recipe JSON carries the new
 * simpledivegear:tank_tier component so the recipe book shows the
 * upgraded tank; the explicit "tier" field is authoritative.
 */
public class TankUpgradeRecipe extends SmithingTransformRecipe
{
	private final int tier;

	//? if >=26.1 {
	/*private final Optional<Ingredient> template;
	private final Ingredient base;
	private final Optional<Ingredient> addition;
	private final ItemStackTemplate result;

	public TankUpgradeRecipe(Recipe.CommonInfo commonInfo, Optional<Ingredient> template, Ingredient base,
			Optional<Ingredient> addition, ItemStackTemplate result, int tier)
	{
		super(commonInfo, template, base, addition, result);
		this.template = template;
		this.base = base;
		this.addition = addition;
		this.result = result;
		this.tier = tier;
	}

	public static final MapCodec<TankUpgradeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
			Ingredient.CODEC.optionalFieldOf("template").forGetter(recipe -> recipe.template),
			Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
			Ingredient.CODEC.optionalFieldOf("addition").forGetter(recipe -> recipe.addition),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
			Codec.intRange(1, TankUpgrades.MAX_TIER).fieldOf("tier").forGetter(recipe -> recipe.tier)
	).apply(instance, TankUpgradeRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, TankUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
			Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.template,
			Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.base,
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
			ItemStackTemplate.STREAM_CODEC, recipe -> recipe.result,
			ByteBufCodecs.VAR_INT, recipe -> recipe.tier,
			TankUpgradeRecipe::new);

	public static TankUpgradeRecipe create(Item template, Item base, Item addition, Item result, int tier)
	{
		DataComponentPatch patch = DataComponentPatch.builder()
				.set(DeferredRegistration.TANK_TIER.get(), tier).build();
		return new TankUpgradeRecipe(new Recipe.CommonInfo(true),
				Optional.of(Ingredient.of(template)), Ingredient.of(base),
				Optional.of(Ingredient.of(addition)),
				new ItemStackTemplate(result, 1, patch), tier);
	}

	@Override
	public ItemStack assemble(SmithingRecipeInput input)
	{
		ItemStack upgraded = input.base().copyWithCount(1);
		TankUpgrades.setTierPreservingFraction(upgraded, this.tier);
		return upgraded;
	}
	*///?} else if >=1.21.5 {
	/*private final Optional<Ingredient> template;
	private final Ingredient base;
	private final Optional<Ingredient> addition;
	private final TransmuteResult result;

	public TankUpgradeRecipe(Optional<Ingredient> template, Ingredient base,
			Optional<Ingredient> addition, TransmuteResult result, int tier)
	{
		super(template, base, addition, result);
		this.template = template;
		this.base = base;
		this.addition = addition;
		this.result = result;
		this.tier = tier;
	}

	public static final MapCodec<TankUpgradeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.optionalFieldOf("template").forGetter(recipe -> recipe.template),
			Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
			Ingredient.CODEC.optionalFieldOf("addition").forGetter(recipe -> recipe.addition),
			TransmuteResult.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
			Codec.intRange(1, TankUpgrades.MAX_TIER).fieldOf("tier").forGetter(recipe -> recipe.tier)
	).apply(instance, TankUpgradeRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, TankUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.template,
			Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.base,
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
			TransmuteResult.STREAM_CODEC, recipe -> recipe.result,
			ByteBufCodecs.VAR_INT, recipe -> recipe.tier,
			TankUpgradeRecipe::new);

	public static TankUpgradeRecipe create(Item template, Item base, Item addition, Item result, int tier)
	{
		DataComponentPatch patch = DataComponentPatch.builder()
				.set(DeferredRegistration.TANK_TIER.get(), tier).build();
		return new TankUpgradeRecipe(Optional.of(Ingredient.of(template)), Ingredient.of(base),
				Optional.of(Ingredient.of(addition)),
				new TransmuteResult(result.builtInRegistryHolder(), 1, patch), tier);
	}
	*///?} else if >=1.21.2 {
	/*private final Optional<Ingredient> template;
	private final Optional<Ingredient> base;
	private final Optional<Ingredient> addition;
	private final ItemStack result;

	public TankUpgradeRecipe(Optional<Ingredient> template, Optional<Ingredient> base,
			Optional<Ingredient> addition, ItemStack result, int tier)
	{
		super(template, base, addition, result);
		this.template = template;
		this.base = base;
		this.addition = addition;
		this.result = result;
		this.tier = tier;
	}

	public static final MapCodec<TankUpgradeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.optionalFieldOf("template").forGetter(recipe -> recipe.template),
			Ingredient.CODEC.optionalFieldOf("base").forGetter(recipe -> recipe.base),
			Ingredient.CODEC.optionalFieldOf("addition").forGetter(recipe -> recipe.addition),
			ItemStack.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
			Codec.intRange(1, TankUpgrades.MAX_TIER).fieldOf("tier").forGetter(recipe -> recipe.tier)
	).apply(instance, TankUpgradeRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, TankUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.template,
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.base,
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
			ItemStack.STREAM_CODEC, recipe -> recipe.result,
			ByteBufCodecs.VAR_INT, recipe -> recipe.tier,
			TankUpgradeRecipe::new);

	public static TankUpgradeRecipe create(Item template, Item base, Item addition, Item result, int tier)
	{
		ItemStack resultStack = new ItemStack(result);
		resultStack.set(DeferredRegistration.TANK_TIER.get(), tier);
		return new TankUpgradeRecipe(Optional.of(Ingredient.of(template)), Optional.of(Ingredient.of(base)),
				Optional.of(Ingredient.of(addition)), resultStack, tier);
	}
	*///?} else {
	private final Ingredient template;
	private final Ingredient base;
	private final Ingredient addition;
	private final ItemStack result;

	public TankUpgradeRecipe(Ingredient template, Ingredient base, Ingredient addition, ItemStack result, int tier)
	{
		super(template, base, addition, result);
		this.template = template;
		this.base = base;
		this.addition = addition;
		this.result = result;
		this.tier = tier;
	}

	public static final MapCodec<TankUpgradeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.fieldOf("template").forGetter(recipe -> recipe.template),
			Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
			Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition),
			ItemStack.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
			Codec.intRange(1, TankUpgrades.MAX_TIER).fieldOf("tier").forGetter(recipe -> recipe.tier)
	).apply(instance, TankUpgradeRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, TankUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.template,
			Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.base,
			Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
			ItemStack.STREAM_CODEC, recipe -> recipe.result,
			ByteBufCodecs.VAR_INT, recipe -> recipe.tier,
			TankUpgradeRecipe::new);

	public static TankUpgradeRecipe create(Item template, Item base, Item addition, Item result, int tier)
	{
		ItemStack resultStack = new ItemStack(result);
		resultStack.set(DeferredRegistration.TANK_TIER.get(), tier);
		return new TankUpgradeRecipe(Ingredient.of(template), Ingredient.of(base),
				Ingredient.of(addition), resultStack, tier);
	}
	//?}

	//? if >=26.1 {
	/*public static final RecipeSerializer<TankUpgradeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
	*///?} else {
	public static final RecipeSerializer<TankUpgradeRecipe> SERIALIZER = new RecipeSerializer<TankUpgradeRecipe>()
	{
		@Override
		public MapCodec<TankUpgradeRecipe> codec()
		{
			return MAP_CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, TankUpgradeRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}
	};
	//?}

	@Override
	public boolean matches(SmithingRecipeInput input, Level level)
	{
		return super.matches(input, level)
				&& TankUpgrades.tier(input.base()) == this.tier - 1;
	}

	//? if <26.1 {
	@Override
	public ItemStack assemble(SmithingRecipeInput input, net.minecraft.core.HolderLookup.Provider registries)
	{
		ItemStack upgraded = input.base().copyWithCount(1);
		TankUpgrades.setTierPreservingFraction(upgraded, this.tier);
		SuitEnchantments.ensure(upgraded, registries);
		return upgraded;
	}
	//?}

	@Override
	@SuppressWarnings("unchecked")
	public RecipeSerializer<SmithingTransformRecipe> getSerializer()
	{
		return (RecipeSerializer<SmithingTransformRecipe>) (RecipeSerializer<?>) SERIALIZER;
	}
}
