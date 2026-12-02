package com.rlosking.flora.event;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * 花糕事件。
 * <p>
 * 处理轻身效果带来的摔落保护与轻柔落地音效。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID)
public final class CakeEvents {

    /**
     * 生物落地时触发。
     * <p>
     * 轻身效果可免除落地伤害，并根据脚下方块播放轻柔落地音效。
     *
     * @param event 落地事件
     */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(KSFEffects.FEATHERFALL.get())) {
            event.setCanceled(true);
            playSoftLanding(entity, event.getDistance());
        }
    }

    /**
     * 根据脚下方块播放轻柔落地音效。
     *
     * @param entity   落地实体
     * @param distance 落地距离
     */
    private static void playSoftLanding(LivingEntity entity, float distance) {
        if (entity.isSilent() || distance <= 1.5f) {
            return;
        }
        BlockPos below = BlockPos.containing(entity.getX(), entity.getY() - 0.2F, entity.getZ());
        BlockState state = entity.level().getBlockState(below);
        if (!state.isAir()) {
            SoundType soundType = state.getSoundType(entity.level(), below, entity);
            entity.playSound(soundType.getFallSound(), soundType.getVolume() * 0.5F, soundType.getPitch() * 0.75F);
        }
    }

    private CakeEvents() {
    }
}
