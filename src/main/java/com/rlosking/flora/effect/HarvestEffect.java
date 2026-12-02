package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 丰收。
 * <p>
 * 破坏成熟作物时掉落物成倍增加，可用次数耗尽后效果解除。
 */
public class HarvestEffect extends MobEffect {
    /**
     * 构造丰收效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public HarvestEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
