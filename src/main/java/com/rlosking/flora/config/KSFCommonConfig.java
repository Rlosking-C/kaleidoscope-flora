package com.rlosking.flora.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class KSFCommonConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue EFFECT_DURATION_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue AURA_RANGE_MULTIPLIER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("效果配置").push("Effects");
        EFFECT_DURATION_MULTIPLIER = builder
                .comment("全部花饮效果时长的倍率，1.0 为正常。")
                .comment("Multiplier for all drink effect durations, 1.0 is normal")
                .defineInRange("effectDurationMultiplier", 1.0D, 0.25D, 4.0D);
        AURA_RANGE_MULTIPLIER = builder
                .comment("光环类效果范围的倍率，影响困倦、凋零光环、凝视与消隐。")
                .comment("Multiplier for aura effect ranges")
                .defineInRange("auraRangeMultiplier", 1.0D, 0.25D, 3.0D);
        builder.pop();

        SPEC = builder.build();
    }

    /**
     * 按配置倍率把秒数换算成效果持续刻数。
     * <p>
     * 配置尚未加载时按 1.0 倍处理，结果至少为 1 刻。
     *
     * @param seconds 配置未生效时的秒数
     * @return 实际持续刻数
     */
    public static int effectTicks(int seconds) {
        double multiplier = SPEC.isLoaded() ? EFFECT_DURATION_MULTIPLIER.get() : 1.0;
        return Math.max(1, (int) (seconds * 20 * multiplier));
    }
}
