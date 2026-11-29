package com.rlosking.flora.effect;

import com.rlosking.flora.init.KSFAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * 向阳。
 * <p>
 * 白天露天时持续恢复生命，夜晚发光。
 */
public class SunwardEffect extends MobEffect {
    /**
     * 构造向阳效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public SunwardEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * 判断本刻是否结算效果。
     *
     * @param duration 剩余时长
     * @param amplifier 效果等级
     * @return 每 20 刻返回一次 true
     */
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    /**
     * 每刻结算效果，根据昼夜与天空可见性给予不同增益。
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
        if (level.isDay() && level.canSeeSky(entity.blockPosition())) {
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0, true, false));
            if (entity instanceof ServerPlayer player) {
                KSFAdvancements.sunwardDayForm(player);
            }
        } else if (!level.isDay()) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false));
        }
        return true;
    }
}
