package com.rlosking.flora;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.mojang.logging.LogUtils;
import com.rlosking.flora.compat.LegacyMilkSoupBase;
import com.rlosking.flora.compat.patchouli.PatchouliGuide;
import com.rlosking.flora.config.KSFCommonConfig;
import com.rlosking.flora.init.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(KaleidoscopeFlora.MODID)
@SuppressWarnings("removal")
public class KaleidoscopeFlora {
    public static final String MODID = "kaleidoscope_flora";
    public static final Logger LOGGER = LogUtils.getLogger();

    public KaleidoscopeFlora(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        context.registerConfig(ModConfig.Type.COMMON, KSFCommonConfig.SPEC);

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
        return new ResourceLocation(MODID, name);
    }
}
