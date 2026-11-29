package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 轻身。
 * <p>
 * 免疫坠落伤害。
 */
public class FeatherfallEffect extends MobEffect {
    /**
     * 构造轻身效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public FeatherfallEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
