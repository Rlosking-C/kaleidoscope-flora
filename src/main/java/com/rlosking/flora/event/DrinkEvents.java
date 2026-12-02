package com.rlosking.flora.event;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.effect.FlowerPathEffect;
import com.rlosking.flora.effect.GazeEffect;
import com.rlosking.flora.effect.PetalWalkEffect;
import com.rlosking.flora.init.KSFAdvancements;
import com.rlosking.flora.init.KSFEffects;
import com.rlosking.flora.init.KSFItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 花饮事件。
 * <p>
 * 处理花饮的饮用开始与完成、安眠曲夜间赠礼、赦免的负面效果抵消，
 * 以及起床成就与玩家状态清理。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID)
@SuppressWarnings("removal")
public final class DrinkEvents {

    /** 一个游戏日的刻数。 */
    private static final long DAY_TICKS = 24000L;
    /** 夜晚开始的时刻。 */
    private static final long NIGHT_START = 12000L;
    /** 赦免的初始充能次数。 */
    private static final int ABSOLVE_CHARGES = 3;

    /** 玩家剩余的赦免充能次数。 */
    private static final Map<UUID, Integer> ABSOLVE_CHARGES_LEFT = new HashMap<>();

    /** 缓存的「温暖」效果引用，首次查询后复用。 */
    static MobEffect warmthEffect;

    /**
     * 玩家完成物品使用时触发。
     * <p>
     * 处理花饮进度完成与安眠曲夜间赠礼花月饼。
     *
     * @param event 物品使用完成事件
     */
    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();

        if (entity instanceof ServerPlayer player && KSFAdvancements.isFloraDrink(event.getItem())) {
            KSFAdvancements.drinkFinished(player, event.getItem());
        }

        if (entity instanceof ServerPlayer player
                && player.level().getDayTime() % DAY_TICKS >= NIGHT_START
                && isLullaby(event.getItem())) {
            ItemStack cake = new ItemStack(KSFItems.FLOWER_CAKE.get());
            if (!player.getInventory().add(cake)) {
                player.drop(cake, false);
            }
        }
    }

    /**
     * 玩家开始使用物品时触发。
     * <p>
     * 记录花饮的开始饮用进度。
     *
     * @param event 物品使用开始事件
     */
    @SubscribeEvent
    public static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof ServerPlayer player
                && KSFAdvancements.isFloraDrink(event.getItem())) {
            KSFAdvancements.sipStarted(player);
        }
    }

    /**
     * 效果即将施加于实体时触发。
     * <p>
     * 赦免生效时抵消一次负面效果并扣除充能。
     *
     * @param event 效果适用事件
     */
    @SubscribeEvent
    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        MobEffectInstance applying = event.getEffectInstance();
        if (!event.getEntity().hasEffect(KSFEffects.ABSOLVE.get()) || applying.getEffect().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }
        event.setResult(Event.Result.DENY);
        LivingEntity warded = event.getEntity();
        UUID uuid = warded.getUUID();
        int left = ABSOLVE_CHARGES_LEFT.getOrDefault(uuid, ABSOLVE_CHARGES) - 1;
        if (left <= 0) {
            ABSOLVE_CHARGES_LEFT.remove(uuid);
            warded.removeEffect(KSFEffects.ABSOLVE.get());
            if (warded.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.END_ROD,
                        warded.getX(), warded.getY() + 1.0, warded.getZ(), 20, 0.4, 0.5, 0.4, 0.05);
            }
        } else {
            ABSOLVE_CHARGES_LEFT.put(uuid, left);
        }
    }

    /**
     * 玩家起床时触发。
     * <p>
     * 困倦状态下于黎明醒来时授予成就。
     *
     * @param event 起床事件
     */
    @SubscribeEvent
    public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (player.hasEffect(KSFEffects.DROWSY.get()) && player.level().getDayTime() % 24000L < 2400L) {
            KSFAdvancements.award(player, KSFAdvancements.EVENT_LULLABY_DAWN);
        }
    }

    /**
     * 判断物品是否为安眠曲花饮。
     *
     * @param stack 物品堆
     * @return 是否为安眠曲
     */
    private static boolean isLullaby(ItemStack stack) {
        return KSFAdvancements.isFloraDrink(stack)
                && BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().equals("lullaby");
    }

    /**
     * 缩短实体身上指定效果的剩余时长，时长耗尽后直接移除。
     *
     * @param target 目标实体
     * @param effect 效果
     * @param costTicks 需要扣除的时长（刻）
     */
    static void shortenEffect(LivingEntity target, MobEffect effect, int costTicks) {
        MobEffectInstance instance = target.getEffect(effect);
        if (instance == null) {
            return;
        }
        int remaining = instance.getDuration() - costTicks;
        target.removeEffect(effect);
        if (remaining > 0) {
            target.addEffect(new MobEffectInstance(instance.getEffect(), remaining,
                    instance.getAmplifier(), instance.isAmbient(), instance.isVisible()));
        }
    }

    /**
     * 判断实体是否拥有「温暖」效果，首次查询时解析并缓存该外部效果。
     *
     * @param entity 实体
     * @return 是否拥有温暖效果
     */
    static boolean hasWarmth(LivingEntity entity) {
        if (warmthEffect == null) {
            warmthEffect = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS
                    .getValue(new ResourceLocation("kaleidoscope_cookery", "warmth"));
        }
        return warmthEffect != null && entity.hasEffect(warmthEffect);
    }

    /**
     * 玩家退出时触发。
     * <p>
     * 清理该玩家的赦免充能，并重置花开随行、凝视与凌波的状态追踪。
     *
     * @param event 退出事件
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        ABSOLVE_CHARGES_LEFT.remove(uuid);
        FlowerPathEffect.clearPlayer(uuid);
        GazeEffect.clearPlayer(uuid);
        PetalWalkEffect.clearPlayer(uuid);
    }

    private DrinkEvents() {
    }
}
