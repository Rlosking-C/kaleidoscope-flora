package com.rlosking.flora.init;

import com.rlosking.flora.KaleidoscopeFlora;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public interface KSFItemTags {

    /** 可以用于制作花糕的花。 */
    TagKey<Item> CAKE_FLOWERS = modTag("cake_flowers");

    /** 只占一格的花，用于鲜花饼配方。 */
    TagKey<Item> CAKE_FLOWERS_SINGLE = modTag("cake_flowers_single");

    /** 占两格高的花，用于鲜花饼配方。 */
    TagKey<Item> CAKE_FLOWERS_TALL = modTag("cake_flowers_tall");

    /** 嗅探者之魂可以挖掘出的稀有战利品。 */
    TagKey<Item> SNIFFER_RARE_LOOT = modTag("sniffer_rare_loot");

    /** 嗅探者之魂稀有战利品中的纹饰模板池，每次从中随机取一个。 */
    TagKey<Item> SNIFFER_RARE_TRIMS = modTag("sniffer_rare_trims");

    /** 嗅探者之魂可以挖掘出的普通战利品。 */
    TagKey<Item> SNIFFER_COMMON_LOOT = modTag("sniffer_common_loot");

    /** 嗅探者之魂普通战利品中的陶片池，每次从中随机取一个。 */
    TagKey<Item> SNIFFER_COMMON_SHERDS = modTag("sniffer_common_sherds");

    /** 嗅探者之魂普通战利品中的染料池，每次从中随机取一个。 */
    TagKey<Item> SNIFFER_COMMON_DYES = modTag("sniffer_common_dyes");

    private static TagKey<Item> modTag(String name) {
        return TagKey.create(Registries.ITEM, KaleidoscopeFlora.id(name));
    }
}
