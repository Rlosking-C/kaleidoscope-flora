package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 嗅探者之魂。
 * <p>
 * 用刷子挖掘地面时，有机会挖到稀有或普通战利品，并消耗效果时长。
 */
public class SnifferSoulEffect extends MobEffect {
    /**
     * 构造嗅探者之魂效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public SnifferSoulEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
