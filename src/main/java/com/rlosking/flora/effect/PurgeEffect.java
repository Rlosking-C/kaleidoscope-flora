package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * 净化。
 * <p>
 * 立即清除若干个负面效果。
 */
public class PurgeEffect extends MobEffect {

    /** 单次结算最多清除的有害效果数量。 */
    static final int PURGE_MAX_EFFECTS = 3;

    /**
     * 构造净化效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public PurgeEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * 判断本刻是否结算效果。
     *
     * @param duration 剩余时长
     * @param amplifier 效果等级
     * @return 始终为 true，即每刻结算
     */
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    /**
     * 每刻结算效果。
     *
     * @param entity 持有者
     * @param amplifier 效果等级
     * @return 是否继续结算
     */
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        int cleared = 0;
        for (MobEffectInstance instance : List.copyOf(entity.getActiveEffects())) {
            if (cleared >= PURGE_MAX_EFFECTS) {
                break;
            }
            if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                entity.removeEffect(instance.getEffect());
                cleared++;
            }
        }
        return true;
    }
}
