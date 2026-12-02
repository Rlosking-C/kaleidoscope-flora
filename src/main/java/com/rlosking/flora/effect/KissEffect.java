package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 香吻。
 * <p>
 * 受到攻击时对周围的生物施加中毒。
 */
public class KissEffect extends MobEffect {
    /**
     * 构造香吻效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public KissEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
