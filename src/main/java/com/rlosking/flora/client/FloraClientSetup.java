package com.rlosking.flora.client;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * 客户端初始化。
 * <p>
 * 只在客户端加载；在这里把配置界面挂到模组容器上，
 * 这样通用代码里就不需要再判断物理客户端。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID, value = Dist.CLIENT)
public final class FloraClientSetup {

    /**
     * 客户端初始化时触发。
     * <p>
     * 为模组注册 NeoForge 的配置界面工厂。
     *
     * @param event 客户端初始化事件
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ModList.get().getModContainerById(KaleidoscopeFlora.MODID)
                .ifPresent(container -> container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new));
    }

    /**
     * 注册实体渲染器。
     * <p>
     * 投掷出去的鲜花饼直接用物品模型渲染。
     *
     * @param event 渲染器注册事件
     */
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(KSFEntities.FLOWER_CAKE.get(), ThrownItemRenderer::new);
    }
}
