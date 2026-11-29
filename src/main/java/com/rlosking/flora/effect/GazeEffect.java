package com.rlosking.flora.effect;

import com.rlosking.flora.config.KSFCommonConfig;
import com.rlosking.flora.init.KSFAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/**
 * 凝视。
 * <p>
 * 注视生物会累积凝视时长，使其先陷入近乎定身的缓慢，随后逐渐减轻。
 */
public class GazeEffect extends MobEffect {

    /** 从剧烈减速转为轻微减速所需的持续注视刻数。 */
    private static final int FREEZE_TICKS = 80;
    /** 两次结算间隔超过该刻数时清空注视记录。 */
    private static final long STALE_GAP_TICKS = 5;

    /** 每位饮用者对各目标已持续注视的刻数。 */
    private static final Map<UUID, Map<UUID, Integer>> STARE = new HashMap<>();
    /** 记录每位饮用者上次结算的游戏刻。 */
    private static final Map<UUID, Long> STARE_CLOCK = new HashMap<>();

    /**
     * 清理指定玩家的凝视记录。
     *
     * @param uuid 玩家 UUID
     */
    public static void clearPlayer(UUID uuid) {
        STARE.remove(uuid);
        STARE_CLOCK.remove(uuid);
    }

    /**
     * 构造凝视效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public GazeEffect(MobEffectCategory category, int color) {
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
     * 每刻结算效果，标记被注视的生物并施加减速。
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
        UUID drinker = entity.getUUID();
        long now = server.getGameTime();

        Map<UUID, Integer> stares = STARE.computeIfAbsent(drinker, k -> new HashMap<>());
        Long lastTick = STARE_CLOCK.get(drinker);
        if (lastTick == null || now - lastTick > STALE_GAP_TICKS) {
            stares.clear();
        }
        STARE_CLOCK.put(drinker, now);

        Set<UUID> stared = new HashSet<>();
        Vec3 eye = entity.getEyePosition();
        Vec3 look = entity.getViewVector(1.0F);
        double gazeRange = 25.0 * KSFCommonConfig.AURA_RANGE_MULTIPLIER.get();
        for (LivingEntity other : server.getEntitiesOfClass(LivingEntity.class,
                entity.getBoundingBox().inflate(gazeRange))) {
            if (other == entity) {
                continue;
            }
            Vec3 toOther = other.getEyePosition().subtract(eye);
            double distance = toOther.length();
            boolean seen = distance < 0.5
                    || (look.dot(toOther.normalize()) >= 0.966 && entity.hasLineOfSight(other));
            if (!seen) {
                continue;
            }
            stared.add(other.getUUID());
            if (other instanceof EnderMan && entity instanceof ServerPlayer starer) {
                KSFAdvancements.award(starer, KSFAdvancements.EVENT_GAZE_ABYSS);
            }
            int ticks = stares.getOrDefault(other.getUUID(), 0) + 1;
            stares.put(other.getUUID(), ticks);
            if (ticks < FREEZE_TICKS) {
                other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6, true, true));
            } else {
                other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, true, true));
            }
        }
        stares.keySet().retainAll(stared);
        return true;
    }
}
