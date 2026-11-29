package com.rlosking.flora.init;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.block.FlowerCakeBlock;
import com.rlosking.flora.block.PlateFlowerCakeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface KSFBlocks {
    DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(KaleidoscopeFlora.MODID);

    /** 生鲜花饼方块 */
    DeferredBlock<FlowerCakeBlock> RAW_FLOWER_CAKE = BLOCKS.register("raw_flower_cake",
            () -> new FlowerCakeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.5F)
                    .sound(SoundType.CROP).noOcclusion().pushReaction(PushReaction.DESTROY)));
    /** 一盘鲜花饼方块 */
    DeferredBlock<PlateFlowerCakeBlock> PLATE_FLOWER_CAKE = BLOCKS.register("plate_flower_cake",
            () -> new PlateFlowerCakeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F)
                    .sound(SoundType.DECORATED_POT).noOcclusion().pushReaction(PushReaction.DESTROY)));

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
