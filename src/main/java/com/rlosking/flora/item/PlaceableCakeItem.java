package com.rlosking.flora.item;

import com.rlosking.flora.block.FlowerCakeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 可放置蛋糕物品的抽象基类。
 * <p>
 * 统一处理原地叠放与放置交互。
 */
public abstract class PlaceableCakeItem extends BlockItem {

    /**
     * 构造可放置蛋糕物品。
     *
     * @param block 对应的蛋糕方块
     * @param properties 物品属性
     */
    protected PlaceableCakeItem(Block block, Properties properties) {
        super(block, properties);
    }

    /**
     * 对着一方块面使用物品。
     *
     * @param context 使用上下文
     * @return 点击位置已有同类方块或玩家潜行时执行放置
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().getBlockState(context.getClickedPos()).is(getBlock())) {
            return super.useOn(context);
        }
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    /**
     * 放置蛋糕，若点击位置已有同类方块则增加其叠放层数。
     *
     * @param context 放置上下文
     * @return 放置结果
     */
    @Override
    public InteractionResult place(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.is(getBlock())) {
            int count = state.getValue(FlowerCakeBlock.STACK_COUNT);
            if (count >= 4) {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(FlowerCakeBlock.STACK_COUNT, count + 1),
                        Block.UPDATE_ALL);
                Player player = context.getPlayer();
                if (player == null || !player.isCreative()) {
                    context.getItemInHand().shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.place(context);
    }
}
