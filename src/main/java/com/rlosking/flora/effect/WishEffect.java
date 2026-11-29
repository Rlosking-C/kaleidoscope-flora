package com.rlosking.flora.effect;

import com.rlosking.flora.config.KSFCommonConfig;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

/**
 * 如愿。
 * <p>
 * 立即随机获得某种增益。
 */
public class WishEffect extends MobEffect {

    /**
     * 构造如愿效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public WishEffect(MobEffectCategory category, int color) {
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
     * 每刻结算效果，随机给予一种增益并生成粒子。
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
        int blessing = KSFCommonConfig.effectTicks(120);
        MobEffectInstance[] pool = {
                new MobEffectInstance(MobEffects.DAMAGE_BOOST, blessing, 1),
                new MobEffectInstance(MobEffects.MOVEMENT_SPEED, blessing, 1),
                new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, blessing, 1),
                new MobEffectInstance(MobEffects.DIG_SPEED, blessing, 1),
                new MobEffectInstance(MobEffects.LUCK, blessing, 0)};
        entity.addEffect(pool[entity.getRandom().nextInt(pool.length)]);
        if (entity.level() instanceof ServerLevel server) {
            server.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.84F, 0.0F), 0.9F),
                    entity.getX(), entity.getY() + 1.0, entity.getZ(), 30, 0.4, 0.6, 0.4, 0.05);
        }
        return true;
    }
}
