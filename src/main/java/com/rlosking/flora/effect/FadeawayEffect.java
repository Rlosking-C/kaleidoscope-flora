package com.rlosking.flora.effect;

import com.rlosking.flora.config.KSFCommonConfig;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;

/**
 * 消隐。
 * <p>
 * 让附近的敌对生物失去对你的仇恨。
 */
public class FadeawayEffect extends MobEffect {

    /** 每级效果提供的半径（格）。 */
    private static final double RANGE_PER_LEVEL = 5.0;

    /**
     * 构造消隐效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public FadeawayEffect(MobEffectCategory category, int color) {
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
     * 每刻结算效果，清除敌对生物对持有者的仇恨。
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
        double range = RANGE_PER_LEVEL * (amplifier + 1) * KSFCommonConfig.AURA_RANGE_MULTIPLIER.get();
        for (Monster monster : entity.level().getEntitiesOfClass(Monster.class,
                entity.getBoundingBox().inflate(range))) {
            if (monster.getTarget() == entity) {
                monster.setTarget(null);
            }
        }
        return true;
    }
}
