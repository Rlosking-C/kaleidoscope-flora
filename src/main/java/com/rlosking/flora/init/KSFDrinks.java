package com.rlosking.flora.init;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.config.KSFCommonConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.fml.ModList;

import java.util.function.Supplier;

@SuppressWarnings("removal")
public final class KSFDrinks {
    private static final String COOKERY_ID = "kaleidoscope_cookery";

    /** 花饮数据注册器。 */
    private static final TeacupRegistry REGISTRY = new TeacupRegistry();

    // ==================== 本体 ====================
    /** 赦免 */
    public static ResourceLocation ABSOLUTION;
    /** 爱我，不爱我 */
    public static ResourceLocation LOVES_ME_NOT;
    /** 安眠曲 */
    public static ResourceLocation LULLABY;
    /** 初绽 */
    public static ResourceLocation FIRST_BLOOM;
    /** 春光华尔兹 */
    public static ResourceLocation SPRING_WALTZ;
    /** 带刺的温柔 */
    public static ResourceLocation TENDER_THORNS;
    /** 绯色心跳 */
    public static ResourceLocation CRIMSON_HEARTBEAT;
    /** 花见物语 */
    public static ResourceLocation HANAMI_TALE;
    /** 火焰圆舞 */
    public static ResourceLocation FIRE_WALTZ;
    /** 花之加冕 */
    public static ResourceLocation CORONATION;
    /** 金秋小夜曲 */
    public static ResourceLocation AUTUMN_SERENADE;
    /** 末地回响 */
    public static ResourceLocation ECHO_OF_THE_END;
    /** 普鲁士之跃 */
    public static ResourceLocation PRUSSIAN_LEAP;
    /** 上古之息 */
    public static ResourceLocation BREATH_OF_ANCIENTS;
    /** 五月之吻 */
    public static ResourceLocation MAY_KISS;
    /** 霞光漫步 */
    public static ResourceLocation ROSY_STRIDE;
    /** 贪婪之瓮 */
    public static ResourceLocation VORACIOUS_URN;
    /** 恶之花 */
    public static ResourceLocation FLEURS_DU_MAL;
    /** 万物萌发 */
    public static ResourceLocation VERNAL_AWAKENING;
    /** 风起时 */
    public static ResourceLocation WHEN_THE_WIND_RISES;
    /** 逐日者 */
    public static ResourceLocation THE_SUNWARD;
    /** 无人知晓 */
    public static ResourceLocation THE_UNNOTICED;

    // ==================== 联动 ====================
    /** 如愿 */
    public static ResourceLocation AS_YOU_WISH;
    /** 凝视 */
    public static ResourceLocation THE_GAZE;
    /** 踏春 */
    public static ResourceLocation SPRINGTIME_STROLL;
    /** 刹那芳华 */
    public static ResourceLocation FLEETING_BLOOM;

    private static int ticks(int seconds) {
        return KSFCommonConfig.effectTicks(seconds);
    }

    public static void registerAll() {

        // ==================== 花茶 ====================
        ABSOLUTION = register("absolution", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.ABSOLVE.get(), ticks(180))));

        LOVES_ME_NOT = register("loves_me_not", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.DIVINATION.get(), ticks(180))));

        LULLABY = register("lullaby", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.DROWSY.get(), ticks(180))));

        FIRST_BLOOM = register("first_bloom", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(ModEffects.VITALITY.get(), ticks(300))));

        SPRING_WALTZ = register("spring_waltz", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(ModEffects.WARMTH.get(), ticks(240))));

        TENDER_THORNS = register("tender_thorns", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.THORNS.get(), ticks(180))));

        CRIMSON_HEARTBEAT = register("crimson_heartbeat", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(MobEffects.REGENERATION, ticks(180)))
                .addEffect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, ticks(180))));

        HANAMI_TALE = register("hanami_tale", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.PETAL_VEIL.get(), ticks(180))));

        FIRE_WALTZ = register("fire_waltz", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.FIREBRAND.get(), ticks(180))));

        CORONATION = register("coronation", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(MobEffects.LUCK, ticks(180)))
                .addEffect(() -> new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, ticks(60), 0)));

        AUTUMN_SERENADE = register("autumn_serenade", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.HARVEST.get(), ticks(180))));

        ECHO_OF_THE_END = register("echo_of_the_end", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.ECHO.get(), ticks(300))));

        PRUSSIAN_LEAP = register("prussian_leap", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.FEATHERFALL.get(), ticks(90))));

        BREATH_OF_ANCIENTS = register("breath_of_ancients", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.SNIFFER_SOUL.get(), ticks(300))));

        MAY_KISS = register("may_kiss", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.KISS.get(), ticks(135))));

        ROSY_STRIDE = register("rosy_stride", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.PETALWALK.get(), ticks(90))));

        VORACIOUS_URN = register("voracious_urn", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.DIGESTION.get(), ticks(240))));

        FLEURS_DU_MAL = register("fleurs_du_mal", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.WITHER_AURA.get(), ticks(180)))
                .addEffect(() -> new MobEffectInstance(MobEffects.WITHER, ticks(2))));

        VERNAL_AWAKENING = register("vernal_awakening", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.SPROUT.get(), ticks(180))));

        WHEN_THE_WIND_RISES = register("when_the_wind_rises", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.PURGE.get(), 1, 0)));

        THE_SUNWARD = register("the_sunward", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.SUNWARD.get(), ticks(180))));

        THE_UNNOTICED = register("the_unnoticed", TeacupRegistry.TeacupData.create(4)
                .addEffect(() -> new MobEffectInstance(KSFEffects.FADEAWAY.get(), 1, 0)));


        // ==================== 联动 ====================
        if (ModList.get().isLoaded("vanillabackport")) {

            AS_YOU_WISH = register("as_you_wish", TeacupRegistry.TeacupData.create(4)
                    .addEffect(() -> new MobEffectInstance(KSFEffects.WISH.get(), 1, 0)));

            THE_GAZE = register("the_gaze", TeacupRegistry.TeacupData.create(4)
                    .addEffect(() -> new MobEffectInstance(KSFEffects.GAZE.get(), ticks(180))));

            SPRINGTIME_STROLL = register("springtime_stroll", TeacupRegistry.TeacupData.create(4)
                    .addEffect(() -> new MobEffectInstance(KSFEffects.FLOWER_PATH.get(), ticks(180))));

            FLEETING_BLOOM = register("fleeting_bloom", TeacupRegistry.TeacupData.create(4)
                    .addEffect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks(60)))
                    .addEffect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, ticks(60)))
                    .addEffect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, ticks(60)))
                    .addEffect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks(60))));
        }
    }

    private static ResourceLocation register(String name, TeacupRegistry.TeacupData data) {
        ResourceLocation id = new ResourceLocation(KaleidoscopeFlora.MODID, name);
        REGISTRY.registerTeacupData(id, data);
        return id;
    }

    private static Supplier<MobEffectInstance> cookeryEffect(String path, int seconds, int amplifier) {
        return () -> {
            var effect = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS
                    .getValue(new ResourceLocation(COOKERY_ID, path));
            if (effect == null) {
                throw new IllegalStateException(
                        "Kaleidoscope Cookery effect not found: " + COOKERY_ID + ":" + path);
            }
            return new MobEffectInstance(effect, ticks(seconds), amplifier);
        };
    }
}
