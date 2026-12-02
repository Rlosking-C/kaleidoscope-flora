package com.rlosking.flora.client;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * 客户端初始化。
 * <p>
 * 只在客户端加载；负责注册实体渲染器等纯客户端内容。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FloraClientSetup {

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
