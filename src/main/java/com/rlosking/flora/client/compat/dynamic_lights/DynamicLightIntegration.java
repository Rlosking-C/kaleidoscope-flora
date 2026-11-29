package com.rlosking.flora.client.compat.dynamic_lights;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFEffects;
import dev.lambdaurora.lambdynlights.api.DynamicLightHandler;
import dev.lambdaurora.lambdynlights.api.DynamicLightHandlers;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 动态光照兼容层。
 * <p>
 * 客户端初始化时依次探测 Sodium Dynamic Lights、LambDynamicLights 与 RyoamicLights，
 * 并为 Sunward 效果注册玩家光源：夜间带有该效果的玩家会像携带光源一样照亮周围。
 * 三种引擎可同时尝试注册，全部失败时只记录一条提示日志。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID, value = Dist.CLIENT)
public final class DynamicLightIntegration {

    /** Sunward 光源亮度，取原版最大光照等级 15。 */
    private static final int SUNWARD_LUMINANCE = 15;

    private DynamicLightIntegration() {
    }

    /**
     * 客户端初始化：探测并注册可用的动态光照引擎。
     * <p>
     * 分别检测 Sodium Dynamic Lights、LambDynamicLights 与 RyoamicLights，
     * 存在时尝试注册玩家光源；全部未成功时记录提示日志。
     *
     * @param event 客户端初始化事件
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        boolean registered = false;

        if (ModList.get().isLoaded("sodiumdynamiclights")) {
            registered |= tryRegister("SodiumDynamicLights", DynamicLightIntegration::registerPlayerLight);
        }
        if (ModList.get().isLoaded("lambdynlights")
                && !classPresent("dev.lambdaurora.lambdynlights.api.DynamicLightsContext")) {
            registered |= tryRegister("LambDynamicLights", DynamicLightIntegration::registerPlayerLight);
        }
        if (ModList.get().isLoaded("ryoamiclights")) {
            registered |= tryRegister("RyoamicLights", DynamicLightIntegration::registerRyoamicLight);
        }

        if (!registered) {
            KaleidoscopeFlora.LOGGER.info(
                    "No dynamic-lighting engine found - The Sunward will only glow via its outline.");
        }
    }

    /**
     * 尝试执行注册，并记录成功或失败日志。
     *
     * @param engineName   引擎名称
     * @param registration 注册动作
     * @return 注册成功返回 true
     */
    private static boolean tryRegister(String engineName, Runnable registration) {
        try {
            registration.run();
            KaleidoscopeFlora.LOGGER.info(
                    "Registered The Sunward dynamic light for {} (level {}).", engineName, SUNWARD_LUMINANCE);
            return true;
        } catch (Throwable t) {
            KaleidoscopeFlora.LOGGER.warn("{} integration failed: {}", engineName, t.toString());
            return false;
        }
    }

    /**
     * 判断指定类是否存在。
     *
     * @param name 类名
     * @return 存在返回 true
     */
    private static boolean classPresent(String name) {
        try {
            Class.forName(name, false, DynamicLightIntegration.class.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * 为 LambDynamicLights 注册玩家光源。
     * <p>
     * 夜间且拥有 Sunward 效果的玩家亮度为 15，否则为 0。
     */
    private static void registerPlayerLight() {
        DynamicLightHandlers.registerDynamicLightHandler(EntityType.PLAYER,
                DynamicLightHandler.makeHandler(
                        player -> {
                            if (player.hasEffect(KSFEffects.SUNWARD) && !player.level().isDay()) {
                                return SUNWARD_LUMINANCE;
                            }
                            return 0;
                        },
                        player -> false));
        assert Minecraft.getInstance() != null;
    }

    /**
     * 为 RyoamicLights 注册玩家光源。
     * <p>
     * 夜间且拥有 Sunward 效果的玩家亮度为 15，否则为 0。
     */
    private static void registerRyoamicLight() {
        org.thinkingstudio.ryoamiclights.api.DynamicLightHandlers.registerDynamicLightHandler(EntityType.PLAYER,
                org.thinkingstudio.ryoamiclights.api.DynamicLightHandler.makeHandler(
                        player -> {
                            if (player.hasEffect(KSFEffects.SUNWARD) && !player.level().isDay()) {
                                return SUNWARD_LUMINANCE;
                            }
                            return 0;
                        },
                        player -> false)
        );
    }
}
