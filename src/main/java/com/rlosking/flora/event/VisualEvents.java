package com.rlosking.flora.event;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFAdvancements;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import java.util.List;
import java.util.Set;

/**
 * 视觉效果事件。
 * <p>
 * 处理花饮与花糕的物品提示文本，并提供环绕粒子的位置计算。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID)
public final class VisualEvents {

    /** 需要标注为即饮效果的效果翻译键。 */
    private static final Set<String> INSTANT_EFFECT_KEYS = Set.of(
            "effect.kaleidoscope_flora.purge",
            "effect.kaleidoscope_flora.fadeaway",
            "effect.kaleidoscope_flora.wish"
    );

    /**
     * 物品提示框构建时触发。
     * <p>
     * 为花饮与花糕追加说明文本、即饮效果标注，并替换物品组名称。
     *
     * @param event 提示框事件
     */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!KSFAdvancements.isFloraDrink(event.getItemStack())
                && !KSFAdvancements.isFloraCake(event.getItemStack())) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        List<Component> tooltip = event.getToolTip();

        Component description = Component.translatable(
                "tooltip." + KaleidoscopeFlora.MODID + "." + id.getPath() + ".desc")
                .withStyle(ChatFormatting.GRAY);
        int insertAt = 1;
        for (int i = 1; i < tooltip.size(); i++) {
            if (tooltip.get(i).getString().isBlank()) {
                insertAt = i;
                break;
            }
        }
        tooltip.add(Math.min(insertAt, tooltip.size()), description);

        for (int i = 0; i < tooltip.size(); i++) {
            Component line = tooltip.get(i);
            if (line.getContents() instanceof TranslatableContents contents
                    && INSTANT_EFFECT_KEYS.contains(contents.getKey())) {
                tooltip.set(i, line.copy().append(
                        Component.translatable("tooltip." + KaleidoscopeFlora.MODID + ".instant")));
            }
        }

        for (int i = 0; i < tooltip.size(); i++) {
            Component line = tooltip.get(i);
            if (line.getContents() instanceof TranslatableContents contents
                    && contents.getKey().equals("item_group.kaleidoscope_cookery.cookery_food.name")) {
                tooltip.set(i, Component.translatable("tooltip." + KaleidoscopeFlora.MODID + ".group")
                        .setStyle(line.getStyle()));
                break;
            }
        }
    }

    /**
     * 在生物周围生成一圈环绕粒子。
     *
     * @param server 服务端世界
     * @param entity 目标生物
     * @param particle 粒子类型
     */
    static void orbitParticles(ServerLevel server, LivingEntity entity, ParticleOptions particle) {
        long time = server.getGameTime();
        for (int i = 0; i < 2; i++) {
            double[] pos = orbitPos(entity, time, i);
            server.sendParticles(particle, pos[0], pos[1], pos[2], 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /**
     * 计算环绕粒子的位置。
     *
     * @param entity 目标生物
     * @param time 当前游戏时间
     * @param i 粒子序号
     * @return 粒子坐标
     */
    static double[] orbitPos(LivingEntity entity, long time, int i) {
        double angle = time / 10.0 + i * Math.PI;
        return new double[]{
                entity.getX() + Math.cos(angle) * 0.9,
                entity.getY() + 1.0 + Math.sin(time / 12.0 + i * 2.0) * 0.2,
                entity.getZ() + Math.sin(angle) * 0.9};
    }

    private VisualEvents() {
    }
}
