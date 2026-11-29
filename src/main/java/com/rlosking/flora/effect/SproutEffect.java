package com.rlosking.flora.effect;

import com.rlosking.flora.init.KSFAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 萌发。
 * <p>
 * 周期性以随机概率催熟周围的作物。
 */
public class SproutEffect extends MobEffect {
    /**
     * 构造萌发效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public SproutEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * 判断本刻是否结算效果。
     *
     * @param duration 剩余时长
     * @param amplifier 效果等级
     * @return 每 10 刻返回一次 true
     */
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 10 == 0;
    }

    /**
     * 每刻结算效果，按概率催熟周围的作物。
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
        BlockPos center = entity.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-5, -5, -5), center.offset(5, 5, 5))) {
            if (entity.getRandom().nextFloat() >= 0.25f) {
                continue;
            }
            if (!ripenOne(server, pos, entity)) {
                continue;
            }
            if (entity instanceof ServerPlayer player) {
                KSFAdvancements.sproutCropRipened(player);
            }
        }
        return true;
    }

    /**
     * 尝试催熟单个方块位置的作物。
     *
     * @param level 所在服务端世界
     * @param pos 方块位置
     * @param entity 持有者，用于提供随机数
     * @return 是否成功催熟
     */
    private static boolean ripenOne(ServerLevel level, BlockPos pos, LivingEntity entity) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof CropBlock && state.hasProperty(CropBlock.AGE)) {
            int age = state.getValue(CropBlock.AGE);
            if (age >= MAX_CROP_AGE) {
                return false;
            }
            level.setBlock(pos, state.setValue(CropBlock.AGE, age + 1), 2);
            return true;
        }
        if (!(state.getBlock() instanceof BonemealableBlock growable)) {
            return false;
        }
        if (!growable.isValidBonemealTarget(level, pos, state)
                || !growable.isBonemealSuccess(level, entity.getRandom(), pos, state)) {
            return false;
        }
        growable.performBonemeal(level, entity.getRandom(), pos, state);
        return true;
    }

    /** 作物可达到的最大年龄。 */
    private static final int MAX_CROP_AGE = CropBlock.AGE.getPossibleValues().stream()
            .mapToInt(Integer::intValue).max().orElse(7);
}
