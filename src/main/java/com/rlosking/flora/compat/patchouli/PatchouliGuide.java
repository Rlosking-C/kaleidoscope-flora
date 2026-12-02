package com.rlosking.flora.compat.patchouli;

import com.rlosking.flora.KaleidoscopeFlora;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

/**
 * 帕秋莉手册《花香指南》的发放与解锁逻辑。
 * <p>
 * 负责三件事：首次获得花茶袋时发放手册、玩家背包中出现新的花茶袋时解锁对应条目、
 * 以及向手册同步其他模组的配置开关（如 Vanilla Backport）。未安装帕秋莉时所有方法
 * 都会安全地跳过。
 */
@SuppressWarnings("removal")
public final class PatchouliGuide {

    /** 帕秋莉模组 id。 */
    public static final String PATCHOULI = "patchouli";
    /** 本模组指南手册的 id。 */
    public static final ResourceLocation BOOK = KaleidoscopeFlora.id("flora_guide");
    /** 标记“已发放指南”的进度 id。 */
    private static final ResourceLocation GIVEN_ADVANCEMENT = KaleidoscopeFlora.id("flora_guide_given");
    /** 玩家持久化数据中记录“已发放手册”的键。 */
    private static final String GIVEN = "flora_guide_given";
    /** 玩家持久化数据中记录“已解锁花茶条目”的复合标签键。 */
    private static final String SHOWN = "flora_guide_shown";

    /**
     * 私有构造函数。
     * <p>
     * 本类仅提供静态方法，不允许实例化。
     */
    private PatchouliGuide() {
    }

    /**
     * 判断帕秋莉是否已加载。
     *
     * @return 是否加载了帕秋莉
     */
    public static boolean isLoaded() {
        return ModList.get().isLoaded(PATCHOULI);
    }

    /**
     * 获取指南手册的物品堆。
     *
     * @return 手册物品堆
     */
    public static ItemStack bookStack() {
        if (!isLoaded()) {
            return ItemStack.EMPTY;
        }
        return PatchouliBook.stack(BOOK);
    }

    /**
     * 向玩家发放一次指南手册。
     * <p>
     * 已通过进度标记或背包检查确认拥有手册时只补记标记，不重复发放；
     * 否则先记录标记，再把手册放入玩家背包。
     *
     * @param player 目标玩家
     */
    public static void giveOnce(Player player) {
        if (!isLoaded()) {
            return;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (hasGuideFlag(serverPlayer) || hasGuide(serverPlayer)) {
            markGuideGiven(serverPlayer);
            return;
        }
        markGuideGiven(serverPlayer);
        ItemStack book = bookStack();
        if (!book.isEmpty()) {
            serverPlayer.getInventory().add(book);
        }
    }

    /**
     * 判断玩家是否已完成“已发放指南”进度。
     *
     * @param player 目标玩家（服务端）
     * @return 进度是否已完成
     */
    private static boolean hasGuideFlag(ServerPlayer player) {
        var holder = player.server.getAdvancements().getAdvancement(GIVEN_ADVANCEMENT);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /**
     * 授予“已发放指南”进度，作为手册已发放的持久化标记。
     *
     * @param player 目标玩家（服务端）
     */
    private static void markGuideGiven(ServerPlayer player) {
        var holder = player.server.getAdvancements().getAdvancement(GIVEN_ADVANCEMENT);
        if (holder != null) {
            player.getAdvancements().award(holder, "given");
        }
    }

    /**
     * 检查玩家背包与副手中是否已有帕秋莉的指南书。
     *
     * @param player 目标玩家（服务端）
     * @return 是否已持有指南书
     */
    private static boolean hasGuide(ServerPlayer player) {
        Item guide = net.minecraft.core.registries.BuiltInRegistries.ITEM
                .get(new ResourceLocation(PATCHOULI, "guide_book"));
        if (guide == null) {
            return false;
        }
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(guide)) {
                return true;
            }
        }
        return player.getOffhandItem().is(guide);
    }

    /**
     * 每 20 刻检查一次背包，解锁新获得的花茶袋对应条目。
     *
     * @param player 目标玩家（服务端）
     */
    public static void tickFlowerUnlock(ServerPlayer player) {
        if (!isLoaded() || player.tickCount % 20 != 0) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        CompoundTag shown = data.getCompound(SHOWN);
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!KaleidoscopeFlora.MODID.equals(id.getNamespace()) || !id.getPath().endsWith("_tea_bag")) {
                continue;
            }
            String flower = id.getPath().substring(0, id.getPath().length() - "_tea_bag".length());
            if (shown.getBoolean(flower)) {
                continue;
            }
            shown.putBoolean(flower, true);
            if (shown.getAllKeys().size() == 1) {
                giveOnce(player);
            }
            data.put(SHOWN, shown);
            ResourceLocation entry = KaleidoscopeFlora.id("flowers/" + flower);
            PatchouliBook.openEntry(player, BOOK, entry, 0);
            return;
        }
    }

    /**
     * 把其他模组的存在状态同步为手册的配置开关。
     * <p>
     * 仅在帕秋莉与 Vanilla Backport 同时加载时生效，用于在手册中启用对应内容分支。
     */
    public static void applyConfigFlags() {
        if (!isLoaded() || !ModList.get().isLoaded("vanillabackport")) {
            return;
        }
        vazkii.patchouli.api.PatchouliAPI.get().setConfigFlag("kaleidoscope_flora:vanillabackport", true);
    }
}
