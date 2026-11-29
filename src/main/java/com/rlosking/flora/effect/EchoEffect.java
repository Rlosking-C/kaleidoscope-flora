package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 回响。
 * <p>
 * 受到致命伤害时取消该次伤害，将你传送到附近的落脚点，恢复少量生命并获得多种增益。
 */
public class EchoEffect extends MobEffect {
    /**
     * 构造回响效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public EchoEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
