package com.rlosking.flora.effect;

import com.rlosking.flora.event.PlayerEvents;
import com.rlosking.flora.init.KSFBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/**
 * 花开随行。
 * <p>
 * 移动时沿路径生成野花，手持薄片类方块时改为铺设薄片；静止时脚下的野花会逐渐升级。
 */
public class FlowerPathEffect extends MobEffect {

    /** 轨迹集合超过该数量时清理已失效的方块。 */
    private static final int TRAIL_SWEEP_THRESHOLD = 4096;
    /** 每多停留多少刻就多生成一朵花。 */
    private static final int TICKS_PER_FLOWER = 20;

    /** 每位玩家上一刻所站的方块位置。 */
    private static final Map<UUID, BlockPos> STAND_POS = new HashMap<>();
    /** 每位玩家在当前方块上的停留刻数。 */
    private static final Map<UUID, Integer> STAND_TICKS = new HashMap<>();
    /** 各维度中由本效果铺设的方块位置集合。 */
    private static final Map<ResourceKey<Level>, Set<BlockPos>> TRAIL = new HashMap<>();

    /** 缓存的原版野花方块。 */
    private static Block wildflowersBlock;

    /**
     * 清理指定玩家的站位记录。
     *
     * @param uuid 玩家 UUID
     */
    public static void clearPlayer(UUID uuid) {
        STAND_POS.remove(uuid);
        STAND_TICKS.remove(uuid);
    }

    /**
     * 构造花开随行效果。
     *
     * @param category 效果类别
     * @param color    效果颜色
     */
    public FlowerPathEffect(MobEffectCategory category, int color) {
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
     * 每刻结算效果，根据移动距离沿路径铺设花朵。
     *
     * @param entity 持有者
     * @param amplifier 效果等级
     * @return 是否继续结算
     */
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide || !(entity instanceof Player player)) {
            return true;
        }
        if (!player.onGround()) {
            STAND_POS.remove(player.getUUID());
            return true;
        }
        double[] step = PlayerEvents.lastMove(player);
        double dist = Math.hypot(step[0], step[1]);
        Level level = player.level();
        ItemStack held = player.getMainHandItem();
        boolean layingFromHand = isSheetItem(held);

        UUID uuid = player.getUUID();
        BlockPos feet = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        int dwell = feet.equals(STAND_POS.get(uuid)) ? STAND_TICKS.getOrDefault(uuid, 0) + 1 : 0;
        STAND_POS.put(uuid, feet);
        STAND_TICKS.put(uuid, dwell);
        if (!layingFromHand) {
            growFlowers(level, feet, 1 + Math.min(3, dwell / TICKS_PER_FLOWER));
        }

        if (dist < 0.02) {
            if (!layingFromHand) {
                layWildflowers(level, feet);
            }
            return true;
        }

        BlockItem blockItem = layingFromHand ? (BlockItem) held.getItem() : null;
        int steps = Math.max(1, Mth.ceil(dist / 0.4));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            BlockPos pos = BlockPos.containing(
                    player.getX() - step[0] * (1.0 - t),
                    player.getY(),
                    player.getZ() - step[1] * (1.0 - t));
            if (blockItem != null && !held.isEmpty()) {
                laySheet(level, player, held, blockItem, pos);
            } else {
                layWildflowers(level, pos);
            }
        }
        return true;
    }

    /**
     * 判断手持物品是否为可铺设的花瓣方块。
     *
     * @param held 手持物品
     * @return 属于花瓣方块标签时为 true
     */
    public static boolean isSheetItem(ItemStack held) {
        return held.getItem() instanceof BlockItem bi
                && bi.getBlock().defaultBlockState().is(KSFBlockTags.SHEET_BLOCKS);
    }

    /**
     * 获取原版野花方块，首次调用时进行查找并缓存。
     *
     * @return 野花方块
     */
    public static Block wildflowers() {
        if (wildflowersBlock == null) {
            wildflowersBlock = BuiltInRegistries.BLOCK.get(
                    ResourceLocation.withDefaultNamespace("wildflowers"));
        }
        return wildflowersBlock;
    }

    /**
     * 提升方块状态中 flower_amount 属性的数值。
     *
     * @param level 所在世界
     * @param pos 方块位置
     * @param target 期望达到的花朵数量
     */
    private static void growFlowers(Level level, BlockPos pos, int target) {
        BlockState state = level.getBlockState(pos);
        for (Property<?> property : state.getProperties()) {
            if ("flower_amount".equals(property.getName()) && property instanceof IntegerProperty amount) {
                int current = state.getValue(amount);
                int wanted = Math.min(target, amount.getPossibleValues().stream()
                        .mapToInt(Integer::intValue).max().orElse(current));
                if (current >= wanted) {
                    return;
                }
                level.setBlock(pos, state.setValue(amount, wanted), 3);
                if (level instanceof ServerLevel server) {
                    server.sendParticles(ParticleTypes.CHERRY_LEAVES,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.15, 0.3, 0.02);
                }
                return;
            }
        }
    }

    /**
     * 在指定位置铺设一株野花。
     *
     * @param level 所在世界
     * @param pos 方块位置
     */
    private static void layWildflowers(Level level, BlockPos pos) {
        Block wildflowersBlock = wildflowers();
        if (wildflowersBlock == Blocks.AIR
                || !level.getBlockState(pos).canBeReplaced()
                || !level.getFluidState(pos).isEmpty()) {
            return;
        }
        BlockState state = wildflowersBlock.defaultBlockState();
        if (!state.canSurvive(level, pos)) {
            return;
        }
        level.setBlock(pos, state, 3);
        trackTrail(level, pos);
        SoundType sound = state.getSoundType(level, pos, null);
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, 0.7f, 1.0f);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CHERRY_LEAVES,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.15, 0.3, 0.02);
        }
    }

    /**
     * 记录铺设的方块位置，超过阈值时清理已失效的记录。
     *
     * @param level 所在世界
     * @param pos 方块位置
     */
    private static void trackTrail(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Set<BlockPos> trail = TRAIL.computeIfAbsent(server.dimension(), k -> new HashSet<>());
        trail.add(pos.immutable());
        if (trail.size() > TRAIL_SWEEP_THRESHOLD) {
            Block flowers = wildflowers();
            trail.removeIf(p -> !server.getBlockState(p).is(flowers));
        }
    }

    /**
     * 判断指定位置是否为本效果铺设的方块。
     *
     * @param level 所在世界
     * @param pos 方块位置
     * @return 属于本效果轨迹时为 true
     */
    public static boolean isTrailBlock(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) {
            return false;
        }
        Set<BlockPos> trail = TRAIL.get(server.dimension());
        return trail != null && trail.contains(pos);
    }

    /**
     * 从轨迹记录中移除指定位置。
     *
     * @param level 所在世界
     * @param pos 方块位置
     */
    public static void untrackTrail(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Set<BlockPos> trail = TRAIL.get(server.dimension());
        if (trail != null) {
            trail.remove(pos);
        }
    }

    /**
     * 清空指定维度的轨迹记录。
     *
     * @param dimension 维度键
     */
    public static void clearTrail(ResourceKey<Level> dimension) {
        TRAIL.remove(dimension);
    }

    /**
     * 按手持物品的放置逻辑在指定位置铺设花瓣方块。
     *
     * @param level 所在世界
     * @param player 铺设的玩家
     * @param held 手持物品
     * @param blockItem 手持物品对应的方块物品
     * @param pos 方块位置
     */
    private static void laySheet(Level level, Player player, ItemStack held, BlockItem blockItem, BlockPos pos) {
        if (!level.getBlockState(pos).canBeReplaced() || !level.getFluidState(pos).isEmpty()) {
            return;
        }
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos.below()), Direction.UP, pos.below(), false);
        BlockPlaceContext context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, held, hit);
        BlockState state = blockItem.getBlock().getStateForPlacement(context);
        if (state == null || !state.canSurvive(level, pos)) {
            return;
        }
        level.setBlock(pos, state, 3);
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        SoundType sound = state.getSoundType(level, pos, player);
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, 0.7f, 1.0f);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CHERRY_LEAVES,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.15, 0.3, 0.02);
        }
    }
}
