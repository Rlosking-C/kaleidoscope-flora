package com.rlosking.flora.data;

import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFAdvancements;
import com.rlosking.flora.init.KSFDrinks;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * 进度生成器。
 * <p>
 * 生成「万花镜物语」的全部进度，包含以花饮品尝数与自定义事件为条件的进度。
 */
public class KSFAdvancementProvider extends AdvancementProvider {

    /**
     * 构造进度生成器。
     *
     * @param output             输出目录
     * @param registries         注册表查询
     * @param existingFileHelper 现有文件校验器
     */
    public KSFAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                  ExistingFileHelper existingFileHelper) {
        super(output, registries, List.of(new SubProvider(existingFileHelper)));
    }

    /**
     * 进度生成子提供器，把现有文件校验器传进生成逻辑。
     */
    private record SubProvider(ExistingFileHelper existingFileHelper) implements AdvancementSubProvider {

        @Override
        public void generate(HolderLookup.Provider registries, Consumer<Advancement> saver) {
            KSFAdvancementProvider.generate(saver, existingFileHelper);
        }
    }

    /**
     * 生成全部进度。
     *
     * @param saver              进度输出
     * @param existingFileHelper 现有文件校验器
     */
    private static void generate(Consumer<Advancement> saver, ExistingFileHelper existingFileHelper) {
        Advancement root = Advancement.Builder.advancement()
                .display(drink(KSFDrinks.WHEN_THE_WIND_RISES),
                        title("root"), description("root"),
                        KaleidoscopeFlora.id("textures/advancement/background.png"),
                        FrameType.TASK, true, true, false)
                .addCriterion("first_sip", drinksTasted(1))
                .save(saver, KaleidoscopeFlora.id("root"), existingFileHelper);

        Advancement halfWorld = Advancement.Builder.advancement()
                .parent(root)
                .display(drink(KSFDrinks.MAY_KISS), title("half_world"), description("half_world"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("nine_cups", drinksTasted(9))
                .save(saver, KaleidoscopeFlora.id("half_world"), existingFileHelper);

        Advancement fullGarden = Advancement.Builder.advancement()
                .parent(halfWorld)
                .display(drink(KSFDrinks.CORONATION), title("full_garden"), description("full_garden"),
                        null, FrameType.CHALLENGE, true, true, false)
                .addCriterion("every_cup", drinksTasted(26))
                .save(saver, KaleidoscopeFlora.id("full_garden"), existingFileHelper);

        event(saver, existingFileHelper, fullGarden, "full_bouquet", "bouquet", new ItemStack(Items.CHEST),
                KSFAdvancements.EVENT_FULL_BOUQUET, FrameType.CHALLENGE, true);
        event(saver, existingFileHelper, root, "wind_play", "falling_sip", new ItemStack(Items.FEATHER),
                KSFAdvancements.EVENT_WIND_PLAY, FrameType.GOAL, true);
        event(saver, existingFileHelper, root, "bread_of_life", "hungry_sip", new ItemStack(Items.BREAD),
                KSFAdvancements.EVENT_BREAD_OF_LIFE, FrameType.GOAL, true);
        event(saver, existingFileHelper, root, "cheated_death", "survived", new ItemStack(Items.TOTEM_OF_UNDYING),
                KSFAdvancements.EVENT_CHEATED_DEATH, FrameType.CHALLENGE, true);
        event(saver, existingFileHelper, root, "gaze_abyss", "pinned", new ItemStack(Items.ENDER_EYE),
                KSFAdvancements.EVENT_GAZE_ABYSS, FrameType.GOAL, true);
        event(saver, existingFileHelper, root, "water_dancer", "crossing", new ItemStack(Items.LILY_PAD),
                KSFAdvancements.EVENT_WATER_DANCER, FrameType.CHALLENGE, true);
        event(saver, existingFileHelper, root, "arrow_shield", "five_blocked", new ItemStack(Items.SHIELD),
                KSFAdvancements.EVENT_ARROW_SHIELD, FrameType.CHALLENGE, true);
        event(saver, existingFileHelper, root, "chasing_sun", "dawn_to_dusk", new ItemStack(Items.CLOCK),
                KSFAdvancements.EVENT_CHASING_SUN, FrameType.CHALLENGE, true);
        event(saver, existingFileHelper, root, "greedy_urn", "triple_double", drink(KSFDrinks.VORACIOUS_URN),
                KSFAdvancements.EVENT_GREEDY_URN, FrameType.GOAL, true);
        event(saver, existingFileHelper, root, "flowers_for_wine", "toast", new ItemStack(Items.HONEY_BOTTLE),
                KSFAdvancements.EVENT_FLOWERS_FOR_WINE, FrameType.GOAL, true);
        event(saver, existingFileHelper, root, "believe_spring", "fifty_crops", drink(KSFDrinks.VERNAL_AWAKENING),
                KSFAdvancements.EVENT_BELIEVE_SPRING, FrameType.CHALLENGE, true);
        event(saver, existingFileHelper, root, "lullaby_dawn", "dawn", drink(KSFDrinks.LULLABY),
                KSFAdvancements.EVENT_LULLABY_DAWN, FrameType.GOAL, true);

        Advancement.Builder.advancement()
                .addCriterion("given", new Criterion(new ImpossibleTrigger.TriggerInstance()))
                .save(saver, KaleidoscopeFlora.id("flora_guide_given"), existingFileHelper);
    }

    /**
     * 生成一个以自定义事件为条件的进度。
     *
     * @param saver              进度输出
     * @param existingFileHelper 现有文件校验器
     * @param parent             父进度
     * @param name               进度 id
     * @param criterionKey       条件键
     * @param icon               图标
     * @param event              事件名
     * @param frame              边框类型
     * @param hidden             是否隐藏
     */
    private static void event(Consumer<Advancement> saver, ExistingFileHelper existingFileHelper,
                              Advancement parent, String name, String criterionKey, ItemStack icon,
                              String event, FrameType frame, boolean hidden) {
        Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, title(name), description(name), null, frame, true, true, hidden)
                .addCriterion(criterionKey, new Criterion(
                        new KSFAdvancements.FloraEventTrigger.TriggerInstance(
                                net.minecraft.advancements.critereon.ContextAwarePredicate.ANY, event)))
                .save(saver, KaleidoscopeFlora.id(name), existingFileHelper);
    }

    /**
     * 取花饮物品。
     *
     * @param drink 花饮 id
     * @return 图标
     */
    private static ItemStack drink(ResourceLocation drink) {
        Item item = TeacupRegistry.getItem(drink);
        return new ItemStack(item);
    }

    /**
     * 构建进度标题。
     *
     * @param name 进度 id
     * @return 标题组件
     */
    private static Component title(String name) {
        return Component.translatable("advancement.kaleidoscope_flora." + name);
    }

    /**
     * 构建进度描述。
     *
     * @param name 进度 id
     * @return 描述组件
     */
    private static Component description(String name) {
        return Component.translatable("advancement.kaleidoscope_flora." + name + ".desc");
    }

    /**
     * 构建花饮品尝数条件。
     *
     * @param count 需要的品尝数
     * @return 条件
     */
    private static Criterion drinksTasted(int count) {
        return new Criterion(
                new KSFAdvancements.DrinksTastedTrigger.TriggerInstance(
                        net.minecraft.advancements.critereon.ContextAwarePredicate.ANY, count));
    }
}
