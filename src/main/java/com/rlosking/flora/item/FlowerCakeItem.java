package com.rlosking.flora.item;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.entity.ThrownFlowerCake;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * 鲜花饼物品。
 * <p>
 * 直接食用会恢复饱食度并延长食用者身上的本模组效果；
 * 潜行时使用会将其投掷出去，命中生物后延长目标身上的本模组效果。
 */
public class FlowerCakeItem extends Item {

    /** 每次延长效果的时长（刻）。 */
    private static final int EXTEND_TICKS = 30 * 20;

    /**
     * 构造鲜花饼物品。
     *
     * @param properties 物品属性
     */
    public FlowerCakeItem(Properties properties) {
        super(properties);
    }

    /**
     * 使用物品。
     * <p>
     * 潜行时投掷鲜花饼，否则走默认的食用流程。
     *
     * @param level  世界
     * @param player 使用者
     * @param hand   使用的手
     * @return 使用结果
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.success(stack);
        }
        ThrownFlowerCake cake = new ThrownFlowerCake(serverLevel, player);
        cake.setItem(stack);
        cake.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.2F, 0.5F);
        serverLevel.addFreshEntity(cake);
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.success(stack);
    }

    /**
     * 完成物品使用，食用后延长本模组效果。
     *
     * @param stack  物品堆
     * @param level  世界
     * @param entity 食用者
     * @return 使用后的物品堆
     */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        extendFloraEffects(entity);
        return result;
    }

    /**
     * 延长目标身上属于本模组的非瞬时效果。
     * <p>
     * 只处理已存在且持续时间有限的模组效果，瞬时效果（如饱和）不受影响。
     *
     * @param entity 目标生物
     */
    public static void extendFloraEffects(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }
        List<MobEffectInstance> extended = new ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value());
            if (id == null || !KaleidoscopeFlora.MODID.equals(id.getNamespace())) {
                continue;
            }
            if (instance.getEffect().value().isInstantenous()) {
                continue;
            }
            extended.add(new MobEffectInstance(instance.getEffect(), instance.getDuration() + EXTEND_TICKS,
                    instance.getAmplifier(), instance.isAmbient(), instance.isVisible(), instance.showIcon()));
        }
        for (MobEffectInstance instance : extended) {
            entity.addEffect(instance);
        }
    }
}
