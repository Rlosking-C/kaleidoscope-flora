package com.rlosking.flora.block;

import com.rlosking.flora.init.KSFItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 一盘鲜花饼方块。
 * <p>
 * 盘子可承载 0 至 4 个鲜花饼：手持鲜花饼右击可放上一个，空手右击可逐个取回；
 * 破坏时盘子与盘中鲜花饼一并掉落。
 */
public class PlateFlowerCakeBlock extends Block {

    /** 盘中鲜花饼数量方块状态 */
    public static final IntegerProperty COUNT = IntegerProperty.create("count", 0, 4);
    /** 盘中最多可摆放的鲜花饼数量。 */
    public static final int MAX_COUNT = 4;
    /** 方块外形与碰撞箱，托盘加最多四层鲜花饼的高度。 */
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 5.0, 15.0);

    /**
     * 构造一盘鲜花饼方块。
     *
     * @param properties 方块属性
     */
    public PlateFlowerCakeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(COUNT, 0));
    }

    /**
     * 注册方块状态定义，加入鲜花饼数量属性。
     *
     * @param builder 方块状态构建器
     */
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COUNT);
    }

    /**
     * 计算放置时的方块状态：刚放下时盘中装着四个鲜花饼。
     *
     * @param context 放置上下文
     * @return 放置后的方块状态
     */
    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(COUNT, MAX_COUNT);
    }

    /**
     * 手持物品使用方块：手持鲜花饼时往盘里放一个，空手时取回一个。
     *
     * @param stack 手中的物品堆
     * @param state 方块状态
     * @param level 世界
     * @param pos 方块坐标
     * @param player 玩家
     * @param hand 使用的手
     * @param hit 命中结果
     * @return 交互结果
     */
    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return takeOne(state, level, pos, player)
                    ? ItemInteractionResult.SUCCESS
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!stack.is(KSFItems.FLOWER_CAKE.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int count = state.getValue(COUNT);
        if (count >= MAX_COUNT) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(COUNT, count + 1), Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6F, 1.1F);
        }
        return ItemInteractionResult.SUCCESS;
    }

    /**
     * 空手使用方块：从盘中取回一个鲜花饼。
     *
     * @param state 方块状态
     * @param level 世界
     * @param pos 方块坐标
     * @param player 玩家
     * @param hit 命中结果
     * @return 交互结果
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (player.getMainHandItem().is(KSFItems.FLOWER_CAKE.get())) {
            return InteractionResult.PASS;
        }
        return takeOne(state, level, pos, player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    /**
     * 从盘中取回一个鲜花饼。
     *
     * @param state 方块状态
     * @param level 世界
     * @param pos 方块坐标
     * @param player 玩家
     * @return 成功取回时返回 true
     */
    private static boolean takeOne(BlockState state, Level level, BlockPos pos, Player player) {
        int count = state.getValue(COUNT);
        if (count <= 0) {
            return false;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(COUNT, count - 1), Block.UPDATE_ALL);
            ItemStack taken = new ItemStack(KSFItems.FLOWER_CAKE.get());
            if (!player.getInventory().add(taken)) {
                player.drop(taken, false);
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.1F);
        }
        return true;
    }

    /**
     * 方块被破坏后生成掉落物。
     * <p>
     * 满盘时直接掉落「一盘鲜花饼」本身；已经取过饼时掉落碗与剩余的鲜花饼。
     *
     * @param state 方块状态
     * @param level 服务端世界
     * @param pos 方块坐标
     * @param tool 破坏所用工具
     * @param dropExperience 是否掉落经验
     */
    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos,
                                ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        int count = state.getValue(COUNT);
        if (count >= MAX_COUNT) {
            popResource(level, pos, new ItemStack(asItem()));
            return;
        }
        popResource(level, pos, new ItemStack(Items.BOWL));
        if (count > 0) {
            popResource(level, pos, new ItemStack(KSFItems.FLOWER_CAKE.get(), count));
        }
    }

    /**
     * 获取方块外形。
     *
     * @param state 方块状态
     * @param level 方块读取器
     * @param pos 方块坐标
     * @param context 碰撞上下文
     * @return 方块外形
     */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /**
     * 获取方块碰撞箱。
     *
     * @param state 方块状态
     * @param level 方块读取器
     * @param pos 方块坐标
     * @param context 碰撞上下文
     * @return 方块碰撞箱
     */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
