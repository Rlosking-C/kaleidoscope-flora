package com.rlosking.flora.effect;

import com.rlosking.flora.config.KSFCommonConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;

/**
 * 凋零光环。
 * <p>
 * 周期性对附近的敌对目标施加凋零。
 */
public class WitherAuraEffect extends MobEffect {

    /**
     * 构造如愿效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public WitherAuraEffect(MobEffectCategory category, int color) {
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
     * 每刻结算效果，对周围有效目标施加凋零并生成烟雾。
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
        ServerLevel server = (ServerLevel) entity.level();
        double range = 7.0 * KSFCommonConfig.AURA_RANGE_MULTIPLIER.get();
        for (LivingEntity other : server.getEntitiesOfClass(LivingEntity.class,
                entity.getBoundingBox().inflate(range))) {
            if (other == entity || !isValidTarget(other)) {
                continue;
            }
            other.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0));
            server.sendParticles(ParticleTypes.SMOKE,
                    other.getX(), other.getY() + other.getBbHeight() * 0.5, other.getZ(),
                    3, 0.15, 0.25, 0.15, 0.01);
        }
        return true;
    }

    /**
     * 判断目标是否可被凋零光环影响。
     *
     * @param other 待判断的生物
     * @return 非驯服生物且属于敌人或正在攻击时为 true
     */
    private static boolean isValidTarget(LivingEntity other) {
        if (other instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) {
            return false;
        }
        if (other instanceof Enemy) {
            return true;
        }
        return other instanceof Mob mob && mob.getTarget() != null;
    }

}
