package com.rlosking.flora.init;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.effect.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface KSFEffects {
    DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, KaleidoscopeFlora.MODID);

    /** 净化：立即清除最多 3 个负面效果 */
    DeferredHolder<MobEffect, MobEffect> PURGE = MOB_EFFECTS.register("purge", () -> new PurgeEffect(MobEffectCategory.BENEFICIAL, 0xF5F0C8));
    /** 困倦：每 5 秒减速 7 格内的敌对生物，并令附近的幻翼消失 */
    DeferredHolder<MobEffect, MobEffect> DROWSY = MOB_EFFECTS.register("drowsy", () -> new DrowsyAuraEffect(MobEffectCategory.BENEFICIAL, 0x9C8FB8));
    /** 辛焰：近战攻击命中时点燃目标 6 秒 */
    DeferredHolder<MobEffect, MobEffect> FIREBRAND = MOB_EFFECTS.register("firebrand", () -> new FirebrandEffect(MobEffectCategory.BENEFICIAL, 0xE86A17));
    /** 消隐：让 5×效果等级 格内的敌对生物失去仇恨 */
    DeferredHolder<MobEffect, MobEffect> FADEAWAY = MOB_EFFECTS.register("fadeaway", () -> new FadeawayEffect(MobEffectCategory.BENEFICIAL, 0xD8D8C8));
    /** 丰收：收获成熟作物时掉落翻 2 到 3 倍，共 10×效果等级 次 */
    DeferredHolder<MobEffect, MobEffect> HARVEST = MOB_EFFECTS.register("harvest", () -> new HarvestEffect(MobEffectCategory.BENEFICIAL, 0xE8A13A));
    /** 赦免：拦截新获得的负面效果 */
    DeferredHolder<MobEffect, MobEffect> ABSOLVE = MOB_EFFECTS.register("absolve", () -> new AbsolveEffect(MobEffectCategory.BENEFICIAL, 0xF2F2F2));
    /** 凌波：可在水面行走，潜行时下沉 */
    DeferredHolder<MobEffect, MobEffect> PETALWALK = MOB_EFFECTS.register("petalwalk", () -> new PetalWalkEffect(MobEffectCategory.BENEFICIAL, 0xEBA2C8));
    /** 占卜：周期性给予治疗、进食或速度 */
    DeferredHolder<MobEffect, MobEffect> DIVINATION = MOB_EFFECTS.register("divination", () -> new DivinationEffect(MobEffectCategory.BENEFICIAL, 0xEFE9C0));
    /** 轻身：免疫坠落伤害 */
    DeferredHolder<MobEffect, MobEffect> FEATHERFALL = MOB_EFFECTS.register("featherfall", () -> new FeatherfallEffect(MobEffectCategory.BENEFICIAL, 0x9ED9F0));
    /** 香吻：受到攻击时对 3 格内的其他生物施加中毒，冷却 5 秒 */
    DeferredHolder<MobEffect, MobEffect> KISS = MOB_EFFECTS.register("kiss", () -> new KissEffect(MobEffectCategory.BENEFICIAL, 0xDCEDC2));
    /** 凋零光环：持续对周围敌人施加凋零伤害 */
    DeferredHolder<MobEffect, MobEffect> WITHER_AURA = MOB_EFFECTS.register("wither_aura", () -> new WitherAuraEffect(MobEffectCategory.BENEFICIAL, 0x3A3A3A));
    /** 嗅探者之魂：手持刷子可考古泥土类方块、沙子和沙砾，挖掘成功时按战利品价值扣除时长 */
    DeferredHolder<MobEffect, MobEffect> SNIFFER_SOUL = MOB_EFFECTS.register("sniffer_soul", () -> new SnifferSoulEffect(MobEffectCategory.BENEFICIAL, 0xC8814F));
    /** 向阳：白天露天时持续恢复生命，夜晚发光 */
    DeferredHolder<MobEffect, MobEffect> SUNWARD = MOB_EFFECTS.register("sunward", () -> new SunwardEffect(MobEffectCategory.BENEFICIAL, 0xFFD835));
    /** 荆棘：受到生物攻击时按概率反伤，对攻击者施加虚弱效果，并受到基于原伤害的随机反伤 */
    DeferredHolder<MobEffect, MobEffect> THORNS = MOB_EFFECTS.register("thorns", () -> new ThornsEffect(MobEffectCategory.BENEFICIAL, 0xC62828));
    /** 消化：击杀生物后，有概率使可堆叠掉落物数量+1 ，有30%概率再完整复制全部掉落物 */
    DeferredHolder<MobEffect, MobEffect> DIGESTION = MOB_EFFECTS.register("digestion", () -> new DigestionEffect(MobEffectCategory.BENEFICIAL, 0x7BAF6A));
    /** 落英：拦截射向自己的弹射物并扣除 10 秒时长，冷却 0.5 秒 */
    DeferredHolder<MobEffect, MobEffect> PETAL_VEIL = MOB_EFFECTS.register("petal_veil", () -> new PetalVeilEffect(MobEffectCategory.BENEFICIAL, 0xF5B5D9));
    /** 回响：受到致命伤害时取消该次伤害并传送至安全位置，恢复 1 颗心与 12 秒增益 */
    DeferredHolder<MobEffect, MobEffect> ECHO = MOB_EFFECTS.register("echo", () -> new EchoEffect(MobEffectCategory.BENEFICIAL, 0xA59BB8));
    /** 萌发：每 0.5 秒以 25% 概率催熟 11×11×11 范围内的作物 */
    DeferredHolder<MobEffect, MobEffect> SPROUT = MOB_EFFECTS.register("sprout", () -> new SproutEffect(MobEffectCategory.BENEFICIAL, 0x7BBF4A));
    /** 凝视：被注视的生物累积凝视时长，4 秒后获得缓慢 VII，6 秒后降为缓慢 II */
    DeferredHolder<MobEffect, MobEffect> GAZE = MOB_EFFECTS.register("gaze", () -> new GazeEffect(MobEffectCategory.BENEFICIAL, 0x9FB6D9));
    /** 如愿：周期性获得一种随机的增益 */
    DeferredHolder<MobEffect, MobEffect> WISH = MOB_EFFECTS.register("wish", () -> new WishEffect(MobEffectCategory.BENEFICIAL, 0xFFD700));
    /** 花开随行：行走时在脚下铺出花丛，手持花叶则铺下该方块 */
    DeferredHolder<MobEffect, MobEffect> FLOWER_PATH = MOB_EFFECTS.register("flower_path", () -> new FlowerPathEffect(MobEffectCategory.BENEFICIAL, 0x9CDF6A));

    static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
    }
}
