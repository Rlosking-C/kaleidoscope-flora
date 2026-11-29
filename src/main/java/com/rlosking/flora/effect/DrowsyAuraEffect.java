package com.rlosking.flora.effect;

import com.rlosking.flora.config.KSFCommonConfig;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.Level;

/**
 * 困倦。
 * <p>
 * 周期性让附近的敌对生物陷入缓慢，并令幻翼消失。
 */
public class DrowsyAuraEffect extends MobEffect {

    /** 两次结算之间的间隔（刻）。 */
    private static final int PULSE_TICKS = 100;
    /** 单次施加的缓慢时长（刻）。 */
    private static final int SLOW_TICKS = 120;

    /**
     * 构造困倦效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public DrowsyAuraEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * 判断本刻是否结算效果。
     *
     * @param duration 剩余时长
     * @param amplifier 效果等级
     * @return 每 5 秒返回一次 true
     */
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % PULSE_TICKS == 0;
    }

    /**
     * 结算一次效果，减速附近的敌对生物并清除幻翼。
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
        Level level = entity.level();
        double range = 7.0 * KSFCommonConfig.AURA_RANGE_MULTIPLIER.get();
        for (Phantom phantom : level.getEntitiesOfClass(Phantom.class,
                entity.getBoundingBox().inflate(range))) {
            phantom.discard();
        }
        for (Monster monster : level.getEntitiesOfClass(Monster.class,
                entity.getBoundingBox().inflate(range))) {
            monster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, amplifier));
        }
        return true;
    }
}
