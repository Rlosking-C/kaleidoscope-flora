package com.rlosking.flora;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.mojang.logging.LogUtils;
import com.rlosking.flora.compat.LegacyMilkSoupBase;
import com.rlosking.flora.compat.patchouli.PatchouliGuide;
import com.rlosking.flora.config.KSFCommonConfig;
import com.rlosking.flora.init.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(KaleidoscopeFlora.MODID)
public class KaleidoscopeFlora {
    public static final String MODID = "kaleidoscope_flora";
    public static final Logger LOGGER = LogUtils.getLogger();

    public KaleidoscopeFlora(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, KSFCommonConfig.SPEC);

        KSFEffects.register(modEventBus);
        KSFAdvancements.register(modEventBus);
        KSFBlocks.register(modEventBus);
        KSFItems.register(modEventBus);
        KSFEntities.register(modEventBus);
        KSFCreativeModeTabs.register(modEventBus);

        KSFDrinks.registerAll();
        PatchouliGuide.applyConfigFlags();
        SoupBaseManager.registerSoupBase(new LegacyMilkSoupBase());
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MODID, name);
    }
}
