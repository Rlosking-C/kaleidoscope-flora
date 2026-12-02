package com.rlosking.flora.data;

import com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder.PotRecipeBuilder;
import com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder.SteamerBuilder;
import com.github.ysbbbbbb.kaleidoscopecookery.datagen.builder.TeapotBuilder;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.google.gson.JsonObject;
import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFDrinks;
import com.rlosking.flora.init.KSFItemTags;
import com.rlosking.flora.init.KSFItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@SuppressWarnings("removal")
public class KSFRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public KSFRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> recipeOutput) {
        Consumer<FinishedRecipe> output = silent(recipeOutput);

        teaBagRecipes(output);
        teaDrinkRecipes(output);
        vanillaBackportRecipes(output);
        flowerCakeRecipes(output);
        guideBookRecipe(output);
    }

    /** 花茶包配方。 */
    private void teaBagRecipes(Consumer<FinishedRecipe> output) {

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.DANDELION_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.DANDELION)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.HONEY_BOTTLE)
                .define('C', Items.SUGAR)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/dandelion_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.POPPY_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTA")
                .pattern("AAA")
                .define('A', Items.POPPY)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.HONEY_BOTTLE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/poppy_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.BLUE_ORCHID_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.BLUE_ORCHID)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.SUGAR)
                .define('C', Items.GLOW_BERRIES)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/blue_orchid_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.ALLIUM_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTA")
                .pattern("AAA")
                .define('A', Items.ALLIUM)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', TagKey.create(Registries.ITEM, new ResourceLocation("c", "crops/chilipepper")))
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/allium_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.AZURE_BLUET_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTA")
                .pattern("AAA")
                .define('A', Items.AZURE_BLUET)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.PHANTOM_MEMBRANE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/azure_bluet_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.RED_TULIP_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTB")
                .pattern("AAA")
                .define('A', Items.RED_TULIP)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.SWEET_BERRIES)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/red_tulip_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.ORANGE_TULIP_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.ORANGE_TULIP)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.CARROT)
                .define('C', Items.SUGAR)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/orange_tulip_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.WHITE_TULIP_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTA")
                .pattern("AAA")
                .define('A', Items.WHITE_TULIP)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.HONEY_BOTTLE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/white_tulip_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.PINK_TULIP_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("DAA")
                .define('A', Items.PINK_TULIP)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.SUGAR)
                .define('C', Items.FEATHER)
                .define('D', Items.NAUTILUS_SHELL)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/pink_tulip_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.OXEYE_DAISY_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTA")
                .pattern("AAA")
                .define('A', Items.OXEYE_DAISY)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.RABBIT_FOOT)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/oxeye_daisy_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.CORNFLOWER_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.CORNFLOWER)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.FEATHER)
                .define('C', Items.SUGAR)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/cornflower_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.LILY_OF_THE_VALLEY_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTA")
                .pattern("AAA")
                .define('A', Items.LILY_OF_THE_VALLEY)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.HONEY_BOTTLE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/lily_of_the_valley_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.WITHER_ROSE_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.WITHER_ROSE)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.BONE)
                .define('C', Items.SUGAR)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/wither_rose_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.TORCHFLOWER_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.TORCHFLOWER)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.HONEY_BOTTLE)
                .define('C', Items.GLOW_BERRIES)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/torchflower_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.SUNFLOWER_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.SUNFLOWER)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.GLOW_BERRIES)
                .define('C', Items.HONEY_BOTTLE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/sunflower_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.LILAC_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTB")
                .pattern("CAA")
                .define('A', Items.LILAC)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.SWEET_BERRIES)
                .define('C', Items.HONEY_BOTTLE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/lilac_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.ROSE_BUSH_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTB")
                .pattern("AAA")
                .define('A', Items.ROSE_BUSH)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.SWEET_BERRIES)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/rose_bush_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.PEONY_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.PEONY)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.GOLD_NUGGET)
                .define('C', Items.SUGAR)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/peony_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.PITCHER_PLANT_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTB")
                .pattern("AAA")
                .define('A', Items.PITCHER_PLANT)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.SPIDER_EYE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/pitcher_plant_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.PINK_PETALS_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.PINK_PETALS)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.SUGAR)
                .define('C', Items.HONEY_BOTTLE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/pink_petals_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.CHORUS_FLOWER_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.CHORUS_FLOWER)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.ENDER_PEARL)
                .define('C', Items.DRAGON_BREATH)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/chorus_flower_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.SPORE_BLOSSOM_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', Items.SPORE_BLOSSOM)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.BONE_MEAL)
                .define('C', Items.GLOW_BERRIES)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(output, KaleidoscopeFlora.id("tea_bag/spore_blossom_tea_bag"));

    }

    /** 茶壶花饮配方。 */
    private void teaDrinkRecipes(java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> output) {

        TeapotBuilder.builder()
                .setTeaFluid(new ResourceLocation("minecraft", "milk"))
                .setIngredient(KSFItems.WHITE_TULIP_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.ABSOLUTION))
                .save(output, KaleidoscopeFlora.id("absolution"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.OXEYE_DAISY_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.LOVES_ME_NOT))
                .save(output, KaleidoscopeFlora.id("loves_me_not"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.POPPY_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.LULLABY))
                .save(output, KaleidoscopeFlora.id("lullaby"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.BLUE_ORCHID_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.FIRST_BLOOM))
                .save(output, KaleidoscopeFlora.id("first_bloom"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.LILAC_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.SPRING_WALTZ))
                .save(output, KaleidoscopeFlora.id("spring_waltz"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.ROSE_BUSH_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.TENDER_THORNS))
                .save(output, KaleidoscopeFlora.id("tender_thorns"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.RED_TULIP_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.CRIMSON_HEARTBEAT))
                .save(output, KaleidoscopeFlora.id("crimson_heartbeat"));
        TeapotBuilder.builder()
                .setTeaFluid(new ResourceLocation("minecraft", "milk"))
                .setIngredient(KSFItems.PINK_PETALS_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.HANAMI_TALE))
                .save(output, KaleidoscopeFlora.id("hanami_tale"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.ALLIUM_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.FIRE_WALTZ))
                .save(output, KaleidoscopeFlora.id("fire_waltz"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.PEONY_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.CORONATION))
                .save(output, KaleidoscopeFlora.id("coronation"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.ORANGE_TULIP_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.AUTUMN_SERENADE))
                .save(output, KaleidoscopeFlora.id("autumn_serenade"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.CHORUS_FLOWER_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.ECHO_OF_THE_END))
                .save(output, KaleidoscopeFlora.id("echo_of_the_end"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.CORNFLOWER_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.PRUSSIAN_LEAP))
                .save(output, KaleidoscopeFlora.id("prussian_leap"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.TORCHFLOWER_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.BREATH_OF_ANCIENTS))
                .save(output, KaleidoscopeFlora.id("breath_of_ancients"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.LILY_OF_THE_VALLEY_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.MAY_KISS))
                .save(output, KaleidoscopeFlora.id("may_kiss"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.PINK_TULIP_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.ROSY_STRIDE))
                .save(output, KaleidoscopeFlora.id("rosy_stride"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.PITCHER_PLANT_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.VORACIOUS_URN))
                .save(output, KaleidoscopeFlora.id("voracious_urn"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.WITHER_ROSE_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.FLEURS_DU_MAL))
                .save(output, KaleidoscopeFlora.id("fleurs_du_mal"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.SPORE_BLOSSOM_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.VERNAL_AWAKENING))
                .save(output, KaleidoscopeFlora.id("vernal_awakening"));
        TeapotBuilder.builder()
                .setTeaFluid(new ResourceLocation("minecraft", "milk"))
                .setIngredient(KSFItems.DANDELION_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.WHEN_THE_WIND_RISES))
                .save(output, KaleidoscopeFlora.id("when_the_wind_rises"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.SUNFLOWER_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.THE_SUNWARD))
                .save(output, KaleidoscopeFlora.id("the_sunward"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.AZURE_BLUET_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.THE_UNNOTICED))
                .save(output, KaleidoscopeFlora.id("the_unnoticed"));

    }


    private void vanillaBackportRecipes(java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> output) {
        // 这些配方全部依赖 VanillaBackport 的物品，未安装时整批跳过。
        java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> vbOutput = conditional(output, modLoaded("vanillabackport"));

        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.GOLDEN_DANDELION_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.AS_YOU_WISH))
                .save(vbOutput, KaleidoscopeFlora.id("as_you_wish"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.WILDFLOWERS_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', item("minecraft:wildflowers"))
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.BONE_MEAL)
                .define('C', Items.HONEY_BOTTLE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(vbOutput, KaleidoscopeFlora.id("tea_bag/wildflowers_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.CACTUS_FLOWER_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', item("minecraft:cactus_flower"))
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.SUGAR)
                .define('C', Items.GLOW_BERRIES)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(vbOutput, KaleidoscopeFlora.id("tea_bag/cactus_flower_tea_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.EYEBLOSSOM_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', item("minecraft:closed_eyeblossom"))
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.GHAST_TEAR)
                .define('C', Items.SUGAR)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(vbOutput, KaleidoscopeFlora.id("tea_bag/closed_eyeblossom"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.EYEBLOSSOM_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTC")
                .pattern("AAA")
                .define('A', item("minecraft:open_eyeblossom"))
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.GHAST_TEAR)
                .define('C', Items.SUGAR)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(vbOutput, KaleidoscopeFlora.id("tea_bag/open_eyeblossom"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, KSFItems.GOLDEN_DANDELION_TEA_BAG.get())
                .pattern("AAA")
                .pattern("BTB")
                .pattern("AAA")
                .define('A', Items.GOLD_INGOT)
                .define('T', ModItems.DRIED_TEA_LEAVES.get())
                .define('B', Items.HONEY_BOTTLE)
                .unlockedBy("has_dried_tea_leaves", has(ModItems.DRIED_TEA_LEAVES.get()))
                .save(vbOutput, KaleidoscopeFlora.id("tea_bag/golden_dandelion_tea_bag"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.EYEBLOSSOM_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.THE_GAZE))
                .save(vbOutput, KaleidoscopeFlora.id("the_gaze"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.WILDFLOWERS_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.SPRINGTIME_STROLL))
                .save(vbOutput, KaleidoscopeFlora.id("springtime_stroll"));
        TeapotBuilder.builder()
                .setTeaFluid(Fluids.WATER)
                .setIngredient(KSFItems.CACTUS_FLOWER_TEA_BAG.get())
                .setIngredientCount(1)
                .setTime(240)
                .setResult(TeacupRegistry.getItem(KSFDrinks.FLEETING_BLOOM))
                .save(vbOutput, KaleidoscopeFlora.id("fleeting_bloom"));

    }

    /** 鲜花饼配方。 */
    private void flowerCakeRecipes(java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> output) {

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, KSFItems.RAW.get())
                .requires(ModItems.RAW_DOUGH.get())
                .requires(Ingredient.of(KSFItemTags.CAKE_FLOWERS_SINGLE), 2)
                .unlockedBy("has_raw_dough", has(ModItems.RAW_DOUGH.get()))
                .save(output, KaleidoscopeFlora.id("raw_flower_cake_from_single_flowers"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, KSFItems.RAW.get())
                .requires(ModItems.RAW_DOUGH.get())
                .requires(Ingredient.of(KSFItemTags.CAKE_FLOWERS_TALL))
                .unlockedBy("has_raw_dough", has(ModItems.RAW_DOUGH.get()))
                .save(output, KaleidoscopeFlora.id("raw_flower_cake_from_tall_flowers"));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(KSFItems.RAW.get()), RecipeCategory.FOOD,
                        KSFItems.FLOWER_CAKE.get(), 0.35F, 200)
                .unlockedBy("has_raw_flower_cake", has(KSFItems.RAW.get()))
                .save(output, KaleidoscopeFlora.id("flower_cake_from_smelting"));
        PotRecipeBuilder.builder()
                .addInput(KSFItems.RAW.get())
                .setResult(KSFItems.FLOWER_CAKE.get())
                .save(output, KaleidoscopeFlora.id("flower_cake_from_pot"));
        SteamerBuilder.builder()
                .setIngredient(KSFItems.RAW.get())
                .setResult(KSFItems.FLOWER_CAKE.get())
                .setCookTick(600)
                .save(output, KaleidoscopeFlora.id("flower_cake_from_steamer"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, KSFItems.PLATE.get())
                .requires(KSFItems.FLOWER_CAKE.get(), 4)
                .requires(Items.BOWL)
                .unlockedBy("has_flower_cake", has(KSFItems.FLOWER_CAKE.get()))
                .save(output, KaleidoscopeFlora.id("plate_flower_cake"));

    }

    /** 手册配方：任意花加书。 */
    private void guideBookRecipe(java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> output) {
        Item guideBook = ForgeRegistries.ITEMS.getValue(new ResourceLocation("patchouli", "guide_book"));
        if (guideBook == null || guideBook == Items.AIR) {
            return;
        }
        ItemStack result = new ItemStack(guideBook);

        List<FinishedRecipe> captured = new ArrayList<>();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, guideBook)
                .requires(KSFItemTags.CAKE_FLOWERS)
                .requires(Items.BOOK)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(captured::add, KaleidoscopeFlora.id("flora_guide"));
        if (captured.isEmpty()) {
            return;
        }

        CompoundTag bookTag = new CompoundTag();
        bookTag.putString("patchouli:book", KaleidoscopeFlora.MODID + ":flora_guide");
        output.accept(new NbtResultRecipe(captured.get(0), bookTag));
    }

    /**
     * 包装输出，丢弃配方自带的解锁进度。
     *
     * @param delegate 真实输出
     * @return 静默输出
     */
    private static Consumer<FinishedRecipe> silent(Consumer<FinishedRecipe> delegate) {
        return recipe -> delegate.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(JsonObject json) {
                recipe.serializeRecipeData(json);
            }

            @Override
            public ResourceLocation getId() {
                return recipe.getId();
            }

            @Override
            public RecipeSerializer<?> getType() {
                return recipe.getType();
            }

            @Nullable
            @Override
            public JsonObject serializeAdvancement() {
                return null;
            }

            @Nullable
            @Override
            public ResourceLocation getAdvancementId() {
                return null;
            }
        });
    }

    /**
     * 包装输出，为每条配方写入 Forge 加载条件。
     *
     * @param delegate   真实输出
     * @param conditions 加载条件
     * @return 带条件的输出
     */
    private static Consumer<FinishedRecipe> conditional(Consumer<FinishedRecipe> delegate, ICondition... conditions) {
        return recipe -> delegate.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(JsonObject json) {
                json.add("conditions",
                        net.minecraftforge.common.crafting.CraftingHelper.serialize(conditions));
                recipe.serializeRecipeData(json);
            }

            @Override
            public ResourceLocation getId() {
                return recipe.getId();
            }

            @Override
            public RecipeSerializer<?> getType() {
                return recipe.getType();
            }

            @Nullable
            @Override
            public JsonObject serializeAdvancement() {
                return recipe.serializeAdvancement();
            }

            @Nullable
            @Override
            public ResourceLocation getAdvancementId() {
                return recipe.getAdvancementId();
            }
        });
    }

    /**
     * 给配方结果的物品附加 NBT。
     */
    private record NbtResultRecipe(FinishedRecipe delegate, CompoundTag nbt) implements FinishedRecipe {

        @Override
        public void serializeRecipeData(JsonObject json) {
            delegate.serializeRecipeData(json);
            if (json.has("result")) {
                json.getAsJsonObject("result").add("nbt",
                        NbtOps.INSTANCE.convertTo(com.mojang.serialization.JsonOps.INSTANCE, nbt));
            }
        }

        @Override
        public ResourceLocation getId() {
            return delegate.getId();
        }

        @Override
        public RecipeSerializer<?> getType() {
            return delegate.getType();
        }

        @Nullable
        @Override
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Nullable
        @Override
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }

    private static Item item(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
    }
}
