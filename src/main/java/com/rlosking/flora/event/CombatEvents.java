package com.rlosking.flora.event;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFAdvancements;
import com.rlosking.flora.init.KSFEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 战斗事件。
 * <p>
 * 处理受击时的回响免死、温暖免伤、落英格挡与香吻毒雾，
 * 以及攻击结算中的吸血、辛焰与荆棘反伤。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID)
public final class CombatEvents {

    /** 香吻毒雾的冷却时长（刻）。 */
    public static final int KISS_COOLDOWN_TICKS = 100;
    /** 落英格挡一次所消耗的效果时长（刻）。 */
    public static final int PETAL_VEIL_BLOCK_COST_TICKS = 200;
    /** 落英格挡的冷却时长（刻）。 */
    public static final int PETAL_VEIL_COOLDOWN_TICKS = 10;
    /** 回响救援后增益的持续时长（刻）。 */
    public static final int ECHO_BUFF_TICKS = 240;

    /** 玩家香吻效果毒雾的冷却记录。 */
    public static final Map<UUID, Long> KISS_COOLDOWN = new HashMap<>();
    /** 玩家落英格挡的冷却截止时刻。 */
    public static final Map<UUID, Long> PETAL_VEIL_COOLDOWN_UNTIL = new HashMap<>();

    /**
     * 生物即将受到伤害时触发。
     * <p>
     * 依次处理回响免死、温暖免疫冰冻与火焰、落英格挡弹射物以及香吻的毒雾反击。
     *
     * @param event 受击事件
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();

        if (target.hasEffect(KSFEffects.ECHO.get())
                && event.getAmount() >= target.getHealth() + target.getAbsorptionAmount()
                && target.level() instanceof ServerLevel server) {
            event.setCanceled(true);
            performEchoRescue(server, target);
            return;
        }

        if (event.getSource().is(DamageTypeTags.IS_FREEZING) && DrinkEvents.hasWarmth(target)) {
            event.setCanceled(true);
            return;
        }

        if (event.getSource().is(DamageTypeTags.IS_FIRE) && DrinkEvents.hasWarmth(target)) {
            event.setCanceled(true);
            return;
        }

        if (target.hasEffect(KSFEffects.PETAL_VEIL.get())
                && event.getSource().getDirectEntity() instanceof Projectile projectile) {
            long now = target.level().getGameTime();
            Long nextAllowed = PETAL_VEIL_COOLDOWN_UNTIL.get(target.getUUID());
            if (nextAllowed != null && now < nextAllowed) {
                return;
            }
            PETAL_VEIL_COOLDOWN_UNTIL.put(target.getUUID(), now + PETAL_VEIL_COOLDOWN_TICKS);
            event.setCanceled(true);
            projectile.discard();
            if (target instanceof ServerPlayer veiled) {
                KSFAdvancements.petalVeilBlock(veiled);
            }
            DrinkEvents.shortenEffect(target, KSFEffects.PETAL_VEIL.get(), PETAL_VEIL_BLOCK_COST_TICKS);
            if (target.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.CHERRY_LEAVES,
                        target.getX(), target.getY() + 1.0, target.getZ(), 25, 0.5, 0.8, 0.5, 0.1);
                server.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
            return;
        }

        if (target.hasEffect(KSFEffects.KISS.get())
                && event.getSource().getEntity() instanceof LivingEntity) {
            long now = target.level().getGameTime();
            Long last = KISS_COOLDOWN.get(target.getUUID());
            if (last == null || now - last >= KISS_COOLDOWN_TICKS) {
                KISS_COOLDOWN.put(target.getUUID(), now);
                for (LivingEntity nearby : target.level().getEntitiesOfClass(LivingEntity.class,
                        target.getBoundingBox().inflate(3.0))) {
                    if (nearby != target) {
                        nearby.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                    }
                }
                if (target.level() instanceof ServerLevel server) {
                    server.sendParticles(ParticleTypes.EFFECT,
                            target.getX(), target.getY() + 1.0, target.getZ(), 40, 1.0, 0.8, 1.0, 0.05);
                }
            }
        }
    }

    /**
     * 伤害结算前触发。
     * <p>
     * 处理攻击者的辛焰与受击者的荆棘反伤。
     *
     * @param event 伤害事件
     */
    @SubscribeEvent
    public static void onLivingDamagePre(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        float damage = event.getAmount();
        if (damage <= 0) {
            return;
        }
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity a ? a : null;

        if (attacker != null && attacker.hasEffect(KSFEffects.FIREBRAND.get())
                && event.getSource().getDirectEntity() instanceof LivingEntity) {
            victim.setSecondsOnFire(6);
        }

        if (victim.hasEffect(KSFEffects.THORNS.get()) && attacker != null && attacker != victim) {
            float roll = victim.getRandom().nextFloat();
            float share = roll < 0.05f ? 2.0f : roll < 0.30f ? 1.0f : 0.5f;
            attacker.hurt(victim.damageSources().thorns(victim), damage * share);
            attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
        }
    }

    /**
     * 执行回响免死。
     * <p>
     * 移除回响效果，将目标传送至安全位置，恢复少量生命并给予保护增益。
     *
     * @param server 服务端世界
     * @param target 被救下的生物
     */
    public static void performEchoRescue(ServerLevel server, LivingEntity target) {
        target.removeEffect(KSFEffects.ECHO.get());

        if (target instanceof ServerPlayer rescued) {
            KSFAdvancements.award(rescued, KSFAdvancements.EVENT_CHEATED_DEATH);
        }

        double fromX = target.getX();
        double fromY = target.getY();
        double fromZ = target.getZ();
        server.sendParticles(ParticleTypes.PORTAL,
                fromX, fromY + 1.0, fromZ, 40, 0.5, 1.0, 0.5, 0.3);

        BlockPos spot = findStandableSpot(server, target, target.getRandom());
        if (spot != null) {
            double x = spot.getX() + 0.5;
            double y = spot.getY();
            double z = spot.getZ() + 0.5;
            target.teleportTo(x, y, z);
            server.sendParticles(ParticleTypes.PORTAL, x, y + 1.0, z, 40, 0.5, 1.0, 0.5, 0.3);
            server.playSound(null, x, y, z,
                    SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
        } else {
            server.playSound(null, fromX, fromY, fromZ,
                    SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
        }

        target.setHealth(Math.min(2.0f, target.getMaxHealth()));
        target.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, ECHO_BUFF_TICKS, 0));
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, ECHO_BUFF_TICKS, 4));
        target.addEffect(new MobEffectInstance(MobEffects.JUMP, ECHO_BUFF_TICKS, 4));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ECHO_BUFF_TICKS, 4));
    }

    /**
     * 在生物附近随机寻找可站立的安全位置。
     *
     * @param level 服务端世界
     * @param entity 目标实体
     * @param random 随机源
     * @return 安全位置，找不到时返回 null
     */
    public static BlockPos findStandableSpot(ServerLevel level, LivingEntity entity, RandomSource random) {
        for (int attempt = 0; attempt < 32; attempt++) {
            BlockPos pos = entity.blockPosition()
                    .offset(random.nextInt(25) - 12, random.nextInt(11) - 4, random.nextInt(25) - 12);
            BlockPos ground = pos.below();
            if (!level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) {
                continue;
            }
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                    || !level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
                continue;
            }
            if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.above()).isEmpty()) {
                continue;
            }
            return pos;
        }
        return null;
    }

    /**
     * 玩家退出时触发。
     * <p>
     * 清理该玩家的香吻与落英冷却缓存。
     *
     * @param event 退出事件
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        KISS_COOLDOWN.remove(uuid);
        PETAL_VEIL_COOLDOWN_UNTIL.remove(uuid);
    }

    private CombatEvents() {
    }
}
