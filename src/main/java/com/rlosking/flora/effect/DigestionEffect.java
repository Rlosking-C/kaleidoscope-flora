package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 消化。
 * <p>
 * 击杀生物时提高掉落数量，并有概率令掉落翻倍。
 */
public class DigestionEffect extends MobEffect {
    /**
     * 构造消化效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public DigestionEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
