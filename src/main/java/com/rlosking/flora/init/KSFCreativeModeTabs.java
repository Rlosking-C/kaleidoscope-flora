package com.rlosking.flora.init;

import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.rlosking.flora.KaleidoscopeFlora;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@SuppressWarnings("removal")
public interface KSFCreativeModeTabs {
    DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KaleidoscopeFlora.MODID);

    RegistryObject<CreativeModeTab> FLORA_TAB =
            CREATIVE_MODE_TABS.register("flora", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(TeacupRegistry.getItem(KaleidoscopeFlora.id("when_the_wind_rises"))))
                    .title(Component.translatable("itemGroup." + KaleidoscopeFlora.MODID))
                    .withTabsBefore(new ResourceLocation("kaleidoscope_cookery", "cookery_main"))
                    .displayItems((parameters, output) -> KSFCreativeSections.addItems(output))
                    .build());

    static void register(IEventBus bus) {
        CREATIVE_MODE_TABS.register(bus);
    }
}
