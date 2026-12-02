package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 落英。
 * <p>
 * 拦截射向你的弹射物，并消耗效果时长。
 */
public class PetalVeilEffect extends MobEffect {
    /**
     * 构造落英效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public PetalVeilEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
