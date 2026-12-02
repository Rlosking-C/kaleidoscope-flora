package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 赦免。
 * <p>
 * 在负面效果生效前将其拦截，拦截次数耗尽后解除。已在身上的负面效果不受影响。 。
 */
public class AbsolveEffect extends MobEffect {
    /**
     * 构造赦免效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public AbsolveEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
