package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 荆棘。
 * <p>
 * 受到攻击时按概率反伤，并对攻击者施加虚弱。
 */
public class ThornsEffect extends MobEffect {

    /**
     * 构造荆棘效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public ThornsEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
