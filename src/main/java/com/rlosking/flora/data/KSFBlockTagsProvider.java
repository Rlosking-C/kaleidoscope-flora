package com.rlosking.flora.data;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFBlockTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

@SuppressWarnings("removal")
public class KSFBlockTagsProvider extends BlockTagsProvider {
    public KSFBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, KaleidoscopeFlora.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(KSFBlockTags.SHEET_BLOCKS)
                .addTag(BlockTags.WOOL_CARPETS)
                .add(Blocks.MOSS_CARPET, Blocks.SNOW, Blocks.PINK_PETALS)
                .addOptional(new ResourceLocation("minecraft", "wildflowers"))
                .addOptional(new ResourceLocation("minecraft", "leaf_litter"))
                .addOptional(new ResourceLocation("minecraft", "pale_moss_carpet"));

        tag(KSFBlockTags.SOFT_LANDINGS)
                .add(Blocks.POWDER_SNOW, Blocks.HAY_BLOCK, Blocks.HONEY_BLOCK)
                .addTag(BlockTags.BEDS);
    }
}
