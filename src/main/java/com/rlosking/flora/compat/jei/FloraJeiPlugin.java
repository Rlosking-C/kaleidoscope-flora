package com.rlosking.flora.compat.jei;

import com.rlosking.flora.KaleidoscopeFlora;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * JEI 信息页兼容插件。
 * <p>
 * 为每一种花饮登记一条 JEI 物品信息页（格言、出处与效果描述），
 * 让玩家在 JEI 中查看花饮时能直接读到相关介绍文本。
 */
@JeiPlugin
public final class FloraJeiPlugin implements IModPlugin {

    /** 需要登记信息页的花饮物品 id 列表（不含命名空间）。 */
    private static final List<String> DRINK_IDS = List.of(
            "when_the_wind_rises",
            "lullaby",
            "first_bloom",
            "fire_waltz",
            "the_unnoticed",
            "crimson_heartbeat",
            "autumn_serenade",
            "absolution",
            "rosy_stride",
            "loves_me_not",
            "prussian_leap",
            "may_kiss",
            "fleurs_du_mal",
            "breath_of_ancients",
            "the_sunward",
            "spring_waltz",
            "tender_thorns",
            "coronation",
            "voracious_urn",
            "hanami_tale",
            "echo_of_the_end",
            "vernal_awakening",
            "the_gaze",
            "as_you_wish",
            "springtime_stroll",
            "fleeting_bloom"
    );

    /**
     * 返回 JEI 插件标识。
     *
     * @return 插件 id
     */
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(KaleidoscopeFlora.MODID, "jei_plugin");
    }

    /**
     * 注册各花饮的 JEI 信息文本。
     *
     * @param registration JEI 配方注册上下文
     */
    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        int registered = 0;
        for (String id : DRINK_IDS) {
            ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(KaleidoscopeFlora.MODID, id);
            Item item = BuiltInRegistries.ITEM.get(itemId);
            if (item == null || item == Items.AIR) {
                continue;
            }
            ItemStack stack = new ItemStack(item);
            Component maxim = Component.translatable("tooltip." + KaleidoscopeFlora.MODID + "." + id + ".maxim")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_PURPLE);
            Component source = Component.translatable("tooltip." + KaleidoscopeFlora.MODID + "." + id + ".source")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY);
            Component desc = Component.translatable("tooltip." + KaleidoscopeFlora.MODID + "." + id + ".desc");
            registration.addItemStackInfo(stack, maxim, source, Component.literal(" "), desc);
            registered++;
        }
        KaleidoscopeFlora.LOGGER.info("Registered JEI info pages for {} flower drinks.", registered);
    }
}
