package com.rlosking.flora.data;

import com.rlosking.flora.KaleidoscopeFlora;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = KaleidoscopeFlora.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class KSFDataGenerator {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        KSFBlockTagsProvider blockTags = new KSFBlockTagsProvider(packOutput, lookupProvider, existingFileHelper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(),
                new KSFItemTagsProvider(packOutput, lookupProvider, blockTags.contentsGetter(), existingFileHelper));
        generator.addProvider(event.includeServer(), new KSFRecipeProvider(packOutput, lookupProvider));
        generator.addProvider(event.includeServer(), new KSFAdvancementProvider(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeClient(), new KSFItemModelsProvider(packOutput, existingFileHelper));
    }
}
