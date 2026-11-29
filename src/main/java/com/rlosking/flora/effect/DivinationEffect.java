package com.rlosking.flora.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 占卜。
 * <p>
 * 周期性获得生命回复、饱食或速度中的随机项。
 */
public class DivinationEffect extends MobEffect {
    /**
     * 构造消化效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public DivinationEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * 判断本刻是否结算效果。
     *
     * @param duration 剩余时长
     * @param amplifier 效果等级
     * @return 每 160 刻返回一次 true
     */
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 160 == 0;
    }

    /**
     * 每刻结算效果，随机触发治疗、进食或加速。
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
        switch (entity.getRandom().nextInt(4)) {
            case 0 -> entity.heal(2.0f);
            case 1 -> {
                if (entity instanceof Player player) {
                    player.getFoodData().eat(1, 0.4f);
                }
            }
            case 2 -> entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0));
            default -> {
            }
        }
        return true;
    }
}
