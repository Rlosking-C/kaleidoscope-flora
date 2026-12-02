package com.rlosking.flora.event;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.compat.patchouli.PatchouliGuide;
import com.rlosking.flora.init.KSFAdvancements;
import com.rlosking.flora.init.KSFEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 玩家事件。
 * <p>
 * 处理玩家与生物的每 tick 逻辑，包括移动追踪、温暖驱寒、
 * 花瓣环绕、幸运与丰收效果表现，以及登录奖励与成就推进。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID)
public final class PlayerEvents {

    /** 玩家上一 tick 的坐标缓存。 */
    public static final Map<UUID, double[]> LAST_XZ = new HashMap<>();
    /** 玩家上一 tick 的水平位移缓存。 */
    public static final Map<UUID, double[]> MOVE_DELTA = new HashMap<>();
    /** 玩家幸运效果的开始时刻缓存。 */
    public static final Map<UUID, Long> LUCK_START = new HashMap<>();

    /**
     * 玩家每 tick 后触发。
     * <p>
     * 记录水平位移，供花饮与进度判定使用。
     *
     * @param event 玩家 tick 事件
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide) {
            return;
        }
        UUID uuid = player.getUUID();

        double[] last = LAST_XZ.get(uuid);
        double x = player.getX();
        double z = player.getZ();
        MOVE_DELTA.put(uuid, last == null ? new double[]{0.0, 0.0} : new double[]{x - last[0], z - last[1]});
        LAST_XZ.put(uuid, new double[]{x, z});
    }

    /**
     * 生物每 tick 后触发。
     * <p>
     * 处理温暖驱寒、花瓣环绕粒子，以及幸运与丰收效果表现。
     *
     * @param event 实体 tick 事件
     */
    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel server)) {
            return;
        }
        if (DrinkEvents.hasWarmth(entity)) {
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }
            if (entity.isOnFire()) {
                entity.setRemainingFireTicks(0);
            }
        }
        if (server.getGameTime() % 4 == 0) {
            if (entity.hasEffect(KSFEffects.PETAL_VEIL.get())) {
                VisualEvents.orbitParticles(server, entity, ParticleTypes.CHERRY_LEAVES);
            }
        }
        if (entity.hasEffect(MobEffects.LUCK)) {
            coronationMotes(server, entity);
        } else {
            LUCK_START.remove(entity.getUUID());
        }
    }

    /**
     * 玩家每 tick 后触发。
     * <p>
     * 站在水面花瓣膜上时产生行走起伏。
     *
     * @param event 玩家 tick 事件
     */
    @SubscribeEvent
    public static void onPlayerTickPetalBob(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (!player.hasEffect(KSFEffects.PETALWALK.get())
                || player.isSwimming()
                || player.isDeadOrDying()) {
            return;
        }
        if (player.onGround() || !isOnPetalFilm(player)) {
            return;
        }
        float stride = Math.min(0.1F, (float) player.getDeltaMovement().horizontalDistance());
        player.bob = player.oBob + (stride - player.oBob) * 0.4F;
    }

    /**
     * 玩家每 tick 后触发。
     * <p>
     * 推进成就并解锁手册中的花朵图鉴。
     *
     * @param event 玩家 tick 事件
     */
    @SubscribeEvent
    public static void onPlayerTickAdvancements(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        KSFAdvancements.tick(player);
        PatchouliGuide.tickFlowerUnlock(player);
    }

    /**
     * 玩家登录时触发。
     * <p>
     * 首次登录时发放帕秋莉手册。
     *
     * @param event 登录事件
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        PatchouliGuide.giveOnce(event.getEntity());
    }

    /**
     * 判断玩家是否站在水面花瓣膜上，即脚下为水面顶层且脚部贴近水面。
     *
     * @param player 玩家
     * @return 是否站在花瓣膜上
     */
    public static boolean isOnPetalFilm(Player player) {
        BlockPos support = BlockPos.containing(player.getX(), player.getY() - 0.2, player.getZ());
        FluidState fluid = player.level().getFluidState(support);
        if (!fluid.is(FluidTags.WATER)) {
            return false;
        }
        if (player.level().getFluidState(support.above()).is(FluidTags.WATER)) {
            return false;
        }
        double surface = support.getY() + fluid.getHeight(player.level(), support);
        double feet = player.getY();
        return feet >= surface - 0.05 && feet <= surface + 0.15;
    }

    /**
     * 返回玩家上一 tick 的水平位移。
     *
     * @param player 玩家
     * @return 水平位移（x、z）
     */
    public static double[] lastMove(Player player) {
        double[] delta = MOVE_DELTA.get(player.getUUID());
        return delta == null ? new double[]{0.0, 0.0} : delta;
    }

    /**
     * 生成幸运效果的金色环绕粒子。
     *
     * @param server 服务端世界
     * @param entity 目标生物
     */
    public static void coronationMotes(ServerLevel server, LivingEntity entity) {
        long time = server.getGameTime();
        long started = LUCK_START.computeIfAbsent(entity.getUUID(), k -> time);
        MobEffectInstance luck = entity.getEffect(MobEffects.LUCK);
        if (luck == null) {
            return;
        }
        double fadeIn = Math.min(1.0, (time - started) / 40.0);
        double fadeOut = Math.min(1.0, luck.getDuration() / 60.0);
        double density = fadeIn * fadeOut;
        DustParticleOptions gold = new DustParticleOptions(new Vector3f(1.0F, 0.84F, 0.0F), 0.9F);
        for (int i = 0; i < 2; i++) {
            if (entity.getRandom().nextDouble() > density * 0.5) {
                continue;
            }
            double[] pos = VisualEvents.orbitPos(entity, time, i);
            server.sendParticles(gold, pos[0], pos[1], pos[2], 1, 0.05, 0.05, 0.05, 0.0);
        }
    }

    /**
     * 玩家退出时触发。
     * <p>
     * 清理该玩家的移动与幸运缓存，并重置成就状态。
     *
     * @param event 退出事件
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        LAST_XZ.remove(uuid);
        MOVE_DELTA.remove(uuid);
        LUCK_START.remove(uuid);
        KSFAdvancements.clearPlayer(uuid);
    }

    private PlayerEvents() {
    }
}
