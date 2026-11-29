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
 * 花糕方块。
 * <p>
 * 可放置的蛋糕状食物方块，支持最多 4 层的叠放；空手右击逐层取回，破坏时按剩余层数掉落。
 */
public class FlowerCakeBlock extends Block {

    /** 叠放层数方块状态 */
    public static final IntegerProperty STACK_COUNT = IntegerProperty.create("stack_count", 0, 4);
    /** 方块外形与碰撞箱 */
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0);

    /**
     * 构造花糕方块。
     *
     * @param properties 方块属性
     */
    public FlowerCakeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STACK_COUNT, 0));
    }

    /**
     * 注册方块状态定义，加入叠放层数属性。
     *
     * @param builder 方块状态构建器
     */
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STACK_COUNT);
    }

    /**
     * 判断方块是否可被放置的物品替换。
     *
     * @param state 当前方块状态
     * @param context 放置上下文
     * @return 手中为同类物品且叠放层数未满 4 时返回 true
     */
    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return context.getItemInHand().getItem() == this.asItem()
                && state.getValue(STACK_COUNT) < 4;
    }

    /**
     * 计算放置时的方块状态。
     *
     * @param context 放置上下文
     * @return 若点击位置已有同类方块则将其层数加一，否则使用父类默认逻辑
     */
    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
        if (existing.is(this)) {
            return existing.setValue(STACK_COUNT, Math.min(existing.getValue(STACK_COUNT) + 1, 4));
        }
        return super.getStateForPlacement(context);
    }

    /**
     * 手持物品使用方块：空手时逐层取回花糕。
     *
     * @param stack 手中的物品堆
     * @param state 方块状态
     * @param level 世界
     * @param pos 方块坐标
     * @param player 玩家
     * @param hand 使用的手
     * @param hit 命中结果
     * @return 交互结果，手中非空时交给默认放置流程
     */
    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return takeOne(state, level, pos, player)
                ? ItemInteractionResult.SUCCESS
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /**
     * 玩家空手使用方块时的交互，逐层取回花糕。
     *
     * @param state 方块状态
     * @param level 世界
     * @param pos 方块坐标
     * @param player 玩家
     * @param hit 命中结果
     * @return 交互结果，双手非空时返回 PASS
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (player.getMainHandItem().is(KSFItems.RAW.get())) {
            return InteractionResult.PASS;
        }
        return takeOne(state, level, pos, player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    /**
     * 取回一层花糕。
     *
     * @param state 方块状态
     * @param level 世界
     * @param pos 方块坐标
     * @param player 玩家
     * @return 成功取回时返回 true
     */
    private static boolean takeOne(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide) {
            int count = state.getValue(STACK_COUNT);
            if (count > 0) {
                level.setBlock(pos, state.setValue(STACK_COUNT, count - 1), Block.UPDATE_ALL);
            } else {
                level.removeBlock(pos, false);
            }
            ItemStack taken = new ItemStack(state.getBlock().asItem());
            if (!player.getInventory().add(taken)) {
                player.drop(taken, false);
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.1F);
        }
        return true;
    }

    /**
     * 方块被破坏后生成掉落物。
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
        popResource(level, pos, new ItemStack(asItem(), state.getValue(STACK_COUNT) + 1));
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
