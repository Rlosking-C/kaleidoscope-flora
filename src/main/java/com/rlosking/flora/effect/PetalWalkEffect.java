package com.rlosking.flora.effect;

import com.rlosking.flora.event.PlayerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 凌波。
 * <p>
 * 可以在水面站立与行走，潜行时下潜。
 */
public class PetalWalkEffect extends MobEffect {

    /** 落水时的下潜速度。 */
    public static final double PLUNGE_SPEED = 0.55;

    /** 记录每位玩家上次播放水声的时间戳。 */
    private static final Map<UUID, Long> SPLASH_CLOCK = new HashMap<>();

    /**
     * 清理指定玩家的溅水记录。
     *
     * @param uuid 玩家 UUID
     */
    public static void clearPlayer(UUID uuid) {
        SPLASH_CLOCK.remove(uuid);
    }

    /**
     * 构造凌波效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public PetalWalkEffect(MobEffectCategory category, int color) {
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
     * 每刻结算效果，在水面行走时生成粒子与声音。
     *
     * @param entity 持有者
     * @param amplifier 效果等级
     * @return 是否继续结算
     */
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level level = entity.level();
        BlockPos under = BlockPos.containing(entity.getX(), entity.getY() - 0.15, entity.getZ());
        if (entity instanceof Player player && player.isShiftKeyDown()
                && (level.getFluidState(under).is(FluidTags.WATER) || PlayerEvents.isOnPetalFilm(player))) {
            player.setDeltaMovement(player.getDeltaMovement().x, -PLUNGE_SPEED,
                    player.getDeltaMovement().z);
        }
        if (level.isClientSide()) {
            return true;
        }
        if (!entity.onGround() || !level.getFluidState(under).is(FluidTags.WATER)) {
            return true;
        }
        ServerLevel server = (ServerLevel) level;
        double strideDist = entity instanceof Player walker
                ? Math.hypot(PlayerEvents.lastMove(walker)[0], PlayerEvents.lastMove(walker)[1])
                : entity.getDeltaMovement().horizontalDistance();
        boolean striding = strideDist > 0.01;
        if (striding) {
            if (entity.getRandom().nextInt(2) == 0) {
                server.sendParticles(ParticleTypes.CHERRY_LEAVES,
                        entity.getX(), entity.getY() + 0.1, entity.getZ(), 2, 0.3, 0.02, 0.3, 0.01);
            }
            server.sendParticles(ParticleTypes.SPLASH,
                    entity.getX(), entity.getY() + 0.1, entity.getZ(), 8, 0.4, 0.1, 0.4, 0.05);
            server.sendParticles(ParticleTypes.FALLING_WATER,
                    entity.getX(), entity.getY() + 0.4, entity.getZ(), 2, 0.3, 0.05, 0.3, 0.0);
            Long lastSplash = SPLASH_CLOCK.get(entity.getUUID());
            if (lastSplash == null || System.currentTimeMillis() - lastSplash >= 250L) {
                SPLASH_CLOCK.put(entity.getUUID(), System.currentTimeMillis());
                level.playSound(null, entity.blockPosition(), SoundEvents.GENERIC_SPLASH,
                        SoundSource.PLAYERS, 0.12f, 1.0f + entity.getRandom().nextFloat() * 0.3f);
            }
        } else if (entity.getRandom().nextInt(4) == 0) {
            server.sendParticles(ParticleTypes.CHERRY_LEAVES,
                    entity.getX(), entity.getY() + 0.1, entity.getZ(), 2, 0.3, 0.02, 0.3, 0.01);
        }
        return true;
    }
}
