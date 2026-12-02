package com.rlosking.flora.event;

import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.rlosking.flora.KaleidoscopeFlora;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * 通用初始化。
 * <p>
 * 把本模组的饮品从 森罗物语厨房 的食物页签中移出，避免同一物品出现在两处。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID)
public final class FloraCommonSetup {

    /**
     * 模组通用初始化时触发。
     * <p>
     * 在延迟任务中整理创造模式页签。
     *
     * @param event 通用初始化事件
     */
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(FloraCommonSetup::moveFloraDrinksOutOfCookeryTab);
    }

    /**
     * 把本模组的饮品从 Cookery 的食物页签中移除。
     * <p>
     * 饮品物品仍由 Cookery 注册，只是不再出现在 Cookery 页签的展示列表中，
     * 它们统一由本模组的页签展示。
     */
    private static void moveFloraDrinksOutOfCookeryTab() {
        int before = TeacupRegistry.TEACUP_DATA_MAP.size();
        TeacupRegistry.TEACUP_DATA_MAP.keySet()
                .removeIf(id -> id.getNamespace().equals(KaleidoscopeFlora.MODID));
        KaleidoscopeFlora.LOGGER.info("Moved {} drinks out of Cookery's food tab into the Flora tab",
                before - TeacupRegistry.TEACUP_DATA_MAP.size());
    }

    private FloraCommonSetup() {
    }
}
