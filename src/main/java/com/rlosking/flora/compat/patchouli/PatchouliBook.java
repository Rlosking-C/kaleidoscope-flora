package com.rlosking.flora.compat.patchouli;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 帕秋莉手册辅助类。
 * <p>
 * 封装帕秋莉 API 的常用调用：根据手册标识生成对应的物品堆叠，
 * 以及为服务端玩家打开指定手册的具体条目与页码。
 */
final class PatchouliBook {

    private PatchouliBook() {
    }

    /**
     * 获取指定手册的物品堆叠。
     *
     * @param book 手册标识
     * @return 手册物品堆叠
     */
    static ItemStack stack(ResourceLocation book) {
        return vazkii.patchouli.api.PatchouliAPI.get().getBookStack(book);
    }

    /**
     * 为玩家打开手册的具体条目。
     *
     * @param player 服务端玩家
     * @param book   手册标识
     * @param entry  条目标识
     * @param page   页码
     */
    static void openEntry(ServerPlayer player, ResourceLocation book, ResourceLocation entry, int page) {
        vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(player, book, entry, page);
    }
}
