package com.rlosking.flora.data;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFItemTags;
import com.rlosking.flora.init.KSFItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class KSFItemTagsProvider extends ItemTagsProvider {

    public KSFItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               CompletableFuture<TagLookup<Block>> blockTags,
                               @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, KaleidoscopeFlora.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(KSFItemTags.CAKE_FLOWERS)
                .add(Items.DANDELION, Items.POPPY, Items.BLUE_ORCHID, Items.ALLIUM, Items.AZURE_BLUET,
                        Items.RED_TULIP, Items.ORANGE_TULIP, Items.WHITE_TULIP, Items.PINK_TULIP,
                        Items.OXEYE_DAISY, Items.CORNFLOWER, Items.LILY_OF_THE_VALLEY, Items.WITHER_ROSE,
                        Items.TORCHFLOWER, Items.SUNFLOWER, Items.LILAC, Items.ROSE_BUSH, Items.PEONY,
                        Items.PITCHER_PLANT, Items.PINK_PETALS, Items.CHORUS_FLOWER, Items.SPORE_BLOSSOM)
                .addOptional(ResourceLocation.fromNamespaceAndPath("minecraft", "wildflowers"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("minecraft", "cactus_flower"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("minecraft", "closed_eyeblossom"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("minecraft", "open_eyeblossom"));

        tag(KSFItemTags.CAKE_FLOWERS_SINGLE)
                .add(Items.DANDELION, Items.POPPY, Items.BLUE_ORCHID, Items.ALLIUM, Items.AZURE_BLUET,
                        Items.RED_TULIP, Items.ORANGE_TULIP, Items.WHITE_TULIP, Items.PINK_TULIP,
                        Items.OXEYE_DAISY, Items.CORNFLOWER, Items.LILY_OF_THE_VALLEY, Items.WITHER_ROSE,
                        Items.TORCHFLOWER, Items.PINK_PETALS, Items.CHORUS_FLOWER, Items.SPORE_BLOSSOM)
                .addOptional(ResourceLocation.fromNamespaceAndPath("minecraft", "wildflowers"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("minecraft", "cactus_flower"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("minecraft", "closed_eyeblossom"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("minecraft", "open_eyeblossom"));

        tag(KSFItemTags.CAKE_FLOWERS_TALL)
                .add(Items.SUNFLOWER, Items.LILAC, Items.ROSE_BUSH, Items.PEONY, Items.PITCHER_PLANT);

        tag(KSFItemTags.SNIFFER_RARE_LOOT)
                .add(Items.TORCHFLOWER_SEEDS, Items.PITCHER_POD, KSFItems.FLOWER_CAKE.get(), Items.DIAMOND);

        tag(KSFItemTags.SNIFFER_RARE_TRIMS)
                .add(Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE);

        tag(KSFItemTags.SNIFFER_COMMON_LOOT)
                .add(ModItems.TEA_SEED.get(), Items.LEATHER, Items.FEATHER, Items.BONE, Items.CHARCOAL,
                        Items.WHEAT_SEEDS);

        tag(KSFItemTags.SNIFFER_COMMON_SHERDS)
                .addTag(ItemTags.DECORATED_POT_SHERDS);

        tag(KSFItemTags.SNIFFER_COMMON_DYES)
                .add(Items.WHITE_DYE, Items.ORANGE_DYE, Items.MAGENTA_DYE, Items.LIGHT_BLUE_DYE,
                        Items.YELLOW_DYE, Items.LIME_DYE, Items.PINK_DYE, Items.GRAY_DYE,
                        Items.LIGHT_GRAY_DYE, Items.CYAN_DYE, Items.PURPLE_DYE, Items.BLUE_DYE,
                        Items.BROWN_DYE, Items.GREEN_DYE, Items.RED_DYE, Items.BLACK_DYE);
    }
}
