package com.rlosking.flora.client.compat.dynamic_lights;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFEffects;
import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;
import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;

/**
 * LambDynamicLights 初始化器。
 * <p>
 * 实现新版 LambDynamicLights 的初始化接口，
 * 在动态光照上下文中为玩家注册 Sunward 亮度来源：
 * 夜间带有该效果的玩家亮度为 15，其余情况为 0。
 */
public final class FloraDynamicLightsInitializer implements DynamicLightsInitializer {

    /** Sunward 光源亮度，取原版最大光照等级 15。 */
    private static final int SUNWARD_LUMINANCE = 15;

    /**
     * 初始化动态光照。
     * <p>
     * 通过实体光源管理器注册玩家对应的 Sunward 亮度来源，并记录日志。
     *
     * @param context 动态光照上下文
     */
    public void onInitializeDynamicLights(DynamicLightsContext context) {
        context.entityLightSourceManager().onRegisterEvent().register(registry ->
                registry.register(EntityType.PLAYER, SunwardLuminance.INSTANCE));
        KaleidoscopeFlora.LOGGER.info(
                "Registered The Sunward dynamic light for LambDynamicLights (level {}).", SUNWARD_LUMINANCE);
    }

    /**
     * 初始化物品光源（本模组不需要，留空）。
     *
     * @param itemLightSourceManager 物品光源管理器
     */
    public void onInitializeDynamicLights(ItemLightSourceManager itemLightSourceManager) {
    }

    /**
     * 无参初始化（本模组不需要，留空）。
     */
    public void onInitializeDynamicLights() {
    }

    /**
     * Sunward 亮度来源。
     * <p>
     * 以单例形式注册亮度来源类型，并据此计算玩家实体的发光亮度。
     */
    static final class SunwardLuminance implements EntityLuminance {

        /** 单例实例，注册与查询共用。 */
        static final SunwardLuminance INSTANCE = new SunwardLuminance();

        /** 亮度来源类型 */
        static final EntityLuminance.Type TYPE = EntityLuminance.Type.registerSimple(
                ResourceLocation.fromNamespaceAndPath(KaleidoscopeFlora.MODID, "sunward"), INSTANCE);

        private SunwardLuminance() {
        }

        /**
         * 返回本亮度来源的类型。
         *
         * @return 亮度来源类型
         */
        @Override
        public EntityLuminance.Type type() {
            return TYPE;
        }

        /**
         * 计算实体的发光亮度。
         *
         * @param itemLightSourceManager 物品光源管理器
         * @param entity                 待判定的实体
         * @return 夜间带有 Sunward 效果的玩家返回 15，否则返回 0
         */
        @Override
        public int getLuminance(ItemLightSourceManager itemLightSourceManager, Entity entity) {
            if (entity instanceof Player player
                    && player.hasEffect(KSFEffects.SUNWARD)
                    && !player.level().isDay()) {
                return SUNWARD_LUMINANCE;
            }
            return 0;
        }
    }
}
