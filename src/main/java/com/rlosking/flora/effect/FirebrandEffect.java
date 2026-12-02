package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 辛焰。
 * <p>
 * 近战攻击命中时点燃目标。
 */
public class FirebrandEffect extends MobEffect {
    /**
     * 构造辛焰效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public FirebrandEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
