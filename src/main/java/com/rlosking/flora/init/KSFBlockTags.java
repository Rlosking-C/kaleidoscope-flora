package com.rlosking.flora.init;

import com.rlosking.flora.KaleidoscopeFlora;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public interface KSFBlockTags {

    /** 可以铺成花径的方块。 */
    TagKey<Block> SHEET_BLOCKS = modTag("sheet_blocks");
    /** 视为柔软、不会触发清露落地冲击的方块。 */
    TagKey<Block> SOFT_LANDINGS = modTag("soft_landings");

    static TagKey<Block> modTag(String name) {
        return TagKey.create(Registries.BLOCK, KaleidoscopeFlora.id(name));
    }
}
