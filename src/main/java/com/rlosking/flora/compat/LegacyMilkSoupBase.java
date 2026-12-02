package com.rlosking.flora.compat;

import com.github.ysbbbbbb.kaleidoscopecookery.api.client.render.ISoupBaseRender;
import com.github.ysbbbbbb.kaleidoscopecookery.api.recipe.soupbase.ISoupBase;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.rlosking.flora.KaleidoscopeFlora;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 旧版牛奶汤底兼容实现。
 * <p>
 * 把本模组的牛奶汤底整体转发给森罗物语·烹饪的原版牛奶汤底，
 * 从而在保持旧存档与旧配方可用的同时，直接复用其冒泡颜色、展示物品、容器返还与渲染表现。
 */
public class LegacyMilkSoupBase implements ISoupBase {
    /** 原版牛奶汤底的 id。 */
    private static final ResourceLocation NATIVE_MILK = ResourceLocation.withDefaultNamespace("milk");
    /** 本模组注册的牛奶汤底 id。 */
    private static final ResourceLocation MILK_SOUP_BASE = KaleidoscopeFlora.id("milk");

    /**
     * 取得原版牛奶汤底实例。
     *
     * @return 原版牛奶汤底
     */
    private static ISoupBase milk() {
        return SoupBaseManager.getSoupBase(NATIVE_MILK);
    }

    /**
     * 返回本汤底的 id。
     *
     * @return 本模组的牛奶汤底 id
     */
    @Override
    public ResourceLocation getName() {
        return MILK_SOUP_BASE;
    }

    /**
     * 返回汤底冒泡的颜色。
     *
     * @return 冒泡颜色（转发自原版牛奶汤底）
     */
    @Override
    public int getBubbleColor() {
        return milk().getBubbleColor();
    }

    /**
     * 返回用于展示的汤底物品。
     *
     * @return 展示用物品堆（转发自原版牛奶汤底）
     */
    @Override
    public ItemStack getDisplayStack() {
        return milk().getDisplayStack();
    }

    /**
     * 判断物品是否为汤底。
     * <p>
     * 该实现始终返回 false，表示不接受任何汤底物品。
     *
     * @param stack 物品堆叠
     * @return 恒为 false
     */
    @Override
    public boolean isSoupBase(ItemStack stack) {
        return false;
    }

    /**
     * 返回使用后返还的容器物品。
     *
     * @param level  所在世界
     * @param entity 使用汤底的实体
     * @param stack  使用的物品
     * @return 返还的容器物品堆（转发自原版牛奶汤底）
     */
    @Override
    public ItemStack getReturnContainer(Level level, LivingEntity entity, ItemStack stack) {
        return milk().getReturnContainer(level, entity, stack);
    }

    /**
     * 判断物品是否为可盛装本汤底的容器。
     *
     * @param stack 待判定的物品
     * @return 是否为容器（转发自原版牛奶汤底）
     */
    @Override
    public boolean isContainer(ItemStack stack) {
        return milk().isContainer(stack);
    }

    /**
     * 返回使用后返还的汤底物品。
     *
     * @param level  所在世界
     * @param entity 使用汤底的实体
     * @param stack  使用的物品
     * @return 返还的汤底物品堆（转发自原版牛奶汤底）
     */
    @Override
    public ItemStack getReturnSoupBase(Level level, LivingEntity entity, ItemStack stack) {
        return milk().getReturnSoupBase(level, entity, stack);
    }

    /**
     * 返回汤底在锅中的客户端渲染器。
     *
     * @return 汤底渲染器（转发自原版牛奶汤底）
     */
    @Override
    @OnlyIn(Dist.CLIENT)
    public ISoupBaseRender getRender() {
        return milk().getRender();
    }
}
