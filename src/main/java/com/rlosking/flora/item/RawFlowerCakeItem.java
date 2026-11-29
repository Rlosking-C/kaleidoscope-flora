package com.rlosking.flora.item;

import net.minecraft.world.level.block.Block;

/**
 * 生花糕物品。
 * <p>
 * 可放置的生花糕，用于进一步加工。
 */
public class RawFlowerCakeItem extends PlaceableCakeItem {

    /**
     * 构造生花糕物品。
     *
     * @param block 对应的花糕方块
     * @param properties 物品属性
     */
    public RawFlowerCakeItem(Block block, Properties properties) {
        super(block, properties);
    }
}
