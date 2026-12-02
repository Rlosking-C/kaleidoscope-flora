package com.rlosking.flora.init;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.block.PlateFlowerCakeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public interface KSFBlocks {
    DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, KaleidoscopeFlora.MODID);

    /** 一盘鲜花饼方块 */
    RegistryObject<PlateFlowerCakeBlock> PLATE_FLOWER_CAKE = BLOCKS.register("plate_flower_cake",
            () -> new PlateFlowerCakeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F)
                    .sound(SoundType.DECORATED_POT).noOcclusion().pushReaction(PushReaction.DESTROY)));

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
