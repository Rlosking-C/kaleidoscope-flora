package com.rlosking.flora.init;

import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.rlosking.flora.KaleidoscopeFlora;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class KSFCreativeSections {

    /**
     * 一个分区。
     *
     * @param key     分区的语言键后缀
     * @param icon    分区按钮上显示的图标
     * @param content 向页签填充该分区物品的逻辑
     */
    public record Section(String key, Supplier<ItemStack> icon, Consumer<CreativeModeTab.Output> content) {
        /**
         * 分区的显示名称。
         *
         * @return 翻译后的名称
         */
        public Component name() {
            return Component.translatable("creative_tab." + KaleidoscopeFlora.MODID + "." + this.key);
        }
    }

    /** 全部分区，顺序即按钮顺序。 */
    private static final List<Section> SECTIONS = List.of(
            /* 花茶分区 - 1.0版本 */
            new Section("floratea",
                    () -> new ItemStack(TeacupRegistry.getItem(KaleidoscopeFlora.id("lullaby"))),
                    output -> {
                        output.accept(TeacupRegistry.getItem(KSFDrinks.WHEN_THE_WIND_RISES));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.LULLABY));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.FIRST_BLOOM));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.FIRE_WALTZ));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.THE_UNNOTICED));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.CRIMSON_HEARTBEAT));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.AUTUMN_SERENADE));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.ABSOLUTION));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.ROSY_STRIDE));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.LOVES_ME_NOT));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.PRUSSIAN_LEAP));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.MAY_KISS));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.FLEURS_DU_MAL));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.BREATH_OF_ANCIENTS));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.THE_SUNWARD));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.SPRING_WALTZ));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.TENDER_THORNS));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.CORONATION));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.VORACIOUS_URN));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.HANAMI_TALE));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.ECHO_OF_THE_END));
                        output.accept(TeacupRegistry.getItem(KSFDrinks.VERNAL_AWAKENING));
                        if (KSFDrinks.THE_GAZE != null) {
                            output.accept(TeacupRegistry.getItem(KSFDrinks.THE_GAZE));
                        }
                        if (KSFDrinks.AS_YOU_WISH != null) {
                            output.accept(TeacupRegistry.getItem(KSFDrinks.AS_YOU_WISH));
                        }
                        if (KSFDrinks.SPRINGTIME_STROLL != null) {
                            output.accept(TeacupRegistry.getItem(KSFDrinks.SPRINGTIME_STROLL));
                        }
                        if (KSFDrinks.FLEETING_BLOOM != null) {
                            output.accept(TeacupRegistry.getItem(KSFDrinks.FLEETING_BLOOM));
                        }

                        output.accept(KSFItems.DANDELION_TEA_BAG.get());
                        output.accept(KSFItems.POPPY_TEA_BAG.get());
                        output.accept(KSFItems.BLUE_ORCHID_TEA_BAG.get());
                        output.accept(KSFItems.ALLIUM_TEA_BAG.get());
                        output.accept(KSFItems.AZURE_BLUET_TEA_BAG.get());
                        output.accept(KSFItems.RED_TULIP_TEA_BAG.get());
                        output.accept(KSFItems.ORANGE_TULIP_TEA_BAG.get());
                        output.accept(KSFItems.WHITE_TULIP_TEA_BAG.get());
                        output.accept(KSFItems.PINK_TULIP_TEA_BAG.get());
                        output.accept(KSFItems.OXEYE_DAISY_TEA_BAG.get());
                        output.accept(KSFItems.CORNFLOWER_TEA_BAG.get());
                        output.accept(KSFItems.LILY_OF_THE_VALLEY_TEA_BAG.get());
                        output.accept(KSFItems.WITHER_ROSE_TEA_BAG.get());
                        output.accept(KSFItems.TORCHFLOWER_TEA_BAG.get());
                        output.accept(KSFItems.SUNFLOWER_TEA_BAG.get());
                        output.accept(KSFItems.LILAC_TEA_BAG.get());
                        output.accept(KSFItems.ROSE_BUSH_TEA_BAG.get());
                        output.accept(KSFItems.PEONY_TEA_BAG.get());
                        output.accept(KSFItems.PITCHER_PLANT_TEA_BAG.get());
                        output.accept(KSFItems.PINK_PETALS_TEA_BAG.get());
                        output.accept(KSFItems.CHORUS_FLOWER_TEA_BAG.get());
                        output.accept(KSFItems.SPORE_BLOSSOM_TEA_BAG.get());
                        if (KSFItems.WILDFLOWERS_TEA_BAG != null) {
                            output.accept(KSFItems.WILDFLOWERS_TEA_BAG.get());
                        }
                        if (KSFItems.CACTUS_FLOWER_TEA_BAG != null) {
                            output.accept(KSFItems.CACTUS_FLOWER_TEA_BAG.get());
                        }
                        if (KSFItems.EYEBLOSSOM_TEA_BAG != null) {
                            output.accept(KSFItems.EYEBLOSSOM_TEA_BAG.get());
                        }
                        if (KSFItems.GOLDEN_DANDELION_TEA_BAG != null) {
                            output.accept(KSFItems.GOLDEN_DANDELION_TEA_BAG.get());
                        }

                        output.accept(KSFItems.RAW.get());
                        output.accept(KSFItems.FLOWER_CAKE.get());
                        output.accept(KSFItems.PLATE.get());
                    }));


    private static final Set<Integer> ACTIVE_SECTIONS = new TreeSet<>();

    static {
        for (int i = 0; i < SECTIONS.size(); i++) {
            ACTIVE_SECTIONS.add(i);
        }
    }

    private KSFCreativeSections() {
    }

    /**
     * 获取全部分区。
     *
     * @return 分区列表
     */
    public static List<Section> sections() {
        return SECTIONS;
    }

    /**
     * 判断分区是否处于激活状态。
     *
     * @param index 分区下标
     * @return 是否激活
     */
    public static boolean isActive(int index) {
        return ACTIVE_SECTIONS.contains(index);
    }

    /**
     * 只激活指定分区。
     *
     * @param index 分区下标
     */
    public static void selectSection(int index) {
        ACTIVE_SECTIONS.clear();
        ACTIVE_SECTIONS.add(index);
    }

    /**
     * 切换分区的激活状态。
     * <p>
     * 若切换后一个分区都不剩，则保持原状态不变。
     *
     * @param index 分区下标
     */
    public static void toggleSection(int index) {
        if (ACTIVE_SECTIONS.contains(index) && ACTIVE_SECTIONS.size() > 1) {
            ACTIVE_SECTIONS.remove(index);
        } else {
            ACTIVE_SECTIONS.add(index);
        }
    }

    /**
     * 把所有分区的物品填进页签。
     * <p>
     * 未激活的分区用 {@link SearchOnlyOutput} 包装，物品只进入搜索列表。
     *
     * @param output 页签输出
     */
    public static void addItems(CreativeModeTab.Output output) {
        for (int i = 0; i < SECTIONS.size(); i++) {
            Section section = SECTIONS.get(i);
            if (ACTIVE_SECTIONS.contains(i)) {
                section.content().accept(output);
            } else {
                section.content().accept(new SearchOnlyOutput(output));
            }
        }
    }

    /**
     * 只把物品登记进搜索列表的输出包装。
     *
     * @param delegate 实际的页签输出
     */
    private record SearchOnlyOutput(CreativeModeTab.Output delegate) implements CreativeModeTab.Output {
        @Override
        public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
            this.delegate.accept(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
        }
    }
}
