package com.rlosking.flora.event;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.effect.FlowerPathEffect;
import com.rlosking.flora.init.KSFAdvancements;
import com.rlosking.flora.init.KSFEffects;
import com.rlosking.flora.init.KSFItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import java.util.*;

/**
 * 收获事件。
 * <p>
 * 处理消化与丰收效果带来的额外掉落、花径方块的掉落抑制，
 * 以及嗅探者之魂效果下的刷子挖掘与考古战利品。
 */
@EventBusSubscriber(modid = KaleidoscopeFlora.MODID)
public final class HarvestEvents {

    /** 刷子挖掘所需的时长（刻）。 */
    public static final int BRUSH_DIG_TICKS = 48;
    /** 丰收效果每级提供的初始充能次数。 */
    public static final int HARVEST_CHARGES_PER_LEVEL = 10;
    /** 丰收掉落的最小倍率。 */
    public static final int HARVEST_MIN_MULTIPLIER = 2;
    /** 丰收掉落的最大倍率。 */
    public static final int HARVEST_MAX_MULTIPLIER = 3;
    /** 嗅探挖掘抽中稀有战利品的概率。 */
    public static final float SNIFFER_RARE_CHANCE = 0.25F;
    /** 挖到稀有战利品时消耗的效果时长（刻）。 */
    public static final int SNIFFER_RARE_COST_TICKS = 10 * 20;
    /** 挖到普通战利品时消耗的效果时长（刻）。 */
    public static final int SNIFFER_COMMON_COST_TICKS = 5 * 20;

    /** 玩家当前的刷子挖掘目标位置。 */
    public static final Map<UUID, BlockPos> BRUSH_TARGET = new HashMap<>();
    /** 玩家剩余的丰收充能次数。 */
    public static final Map<UUID, Integer> HARVEST_CHARGES_LEFT = new HashMap<>();

    /** 缓存的苍白苔藓块引用，首次查询后复用。 */
    static Block paleMossBlock;

    /**
     * 生物掉落时触发。
     * <p>
     * 消化效果下提高堆叠类掉落数量，并有概率将整份掉落翻倍。
     *
     * @param event 掉落事件
     */
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!event.isRecentlyHit()
                || !(event.getSource().getEntity() instanceof Player player)
                || !player.hasEffect(KSFEffects.DIGESTION.get())) {
            return;
        }
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (stack.getMaxStackSize() > 1 && player.getRandom().nextInt(2) == 0) {
                stack.grow(1);
            }
        }
        int multiplier = player.getRandom().nextFloat() < 0.30f ? 2 : 1;
        List<ItemEntity> drops = List.copyOf(event.getDrops());
        for (int i = 1; i < multiplier; i++) {
            for (ItemEntity drop : drops) {
                ItemEntity copy = new ItemEntity(event.getEntity().level(),
                        drop.getX(), drop.getY(), drop.getZ(), drop.getItem().copy());
                copy.setDefaultPickUpDelay();
                event.getDrops().add(copy);
            }
        }
        if (multiplier > 1 && player instanceof ServerPlayer urnBearer) {
            KSFAdvancements.urnDoubleDrop(urnBearer);
        }
    }

    /**
     * 方块掉落时触发。
     * <p>
     * 丰收效果收获成熟作物时额外复制掉落，并按次数消耗充能。
     *
     * @param event 方块掉落事件
     */
    @SubscribeEvent
    public static void onBlockDrops(BlockEvent.BreakEvent event) {
        BlockState state = event.getState();
        if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)) {
            return;
        }
        Player breaker = event.getPlayer();
        if (breaker == null || !breaker.hasEffect(KSFEffects.HARVEST.get())
                || !(event.getLevel() instanceof ServerLevel server)) {
            return;
        }
        UUID uuid = breaker.getUUID();
        int left = HARVEST_CHARGES_LEFT.getOrDefault(uuid, harvestCharges(breaker));
        if (left <= 0) {
            HARVEST_CHARGES_LEFT.remove(uuid);
            breaker.removeEffect(KSFEffects.HARVEST.get());
            return;
        }
        int multiplier = HARVEST_MIN_MULTIPLIER
                + breaker.getRandom().nextInt(HARVEST_MAX_MULTIPLIER - HARVEST_MIN_MULTIPLIER + 1);
        if (multiplier > 1) {
            List<ItemStack> drops = Block.getDrops(state, server, event.getPos(), null, breaker,
                    breaker.getMainHandItem());
            for (int i = 1; i < multiplier; i++) {
                for (ItemStack drop : drops) {
                    if (!drop.isEmpty()) {
                        Block.popResource(server, event.getPos(), drop.copy());
                    }
                }
            }
        }
        left--;
        if (left <= 0) {
            HARVEST_CHARGES_LEFT.remove(uuid);
            breaker.removeEffect(KSFEffects.HARVEST.get());
        } else {
            HARVEST_CHARGES_LEFT.put(uuid, left);
        }
    }

    /**
     * 效果添加时触发，为丰收效果初始化充能次数。
     *
     * @param event 效果添加事件
     */
    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        MobEffectInstance instance = event.getEffectInstance();
        if (instance.getEffect() != KSFEffects.HARVEST.get()) {
            return;
        }
        HARVEST_CHARGES_LEFT.put(event.getEntity().getUUID(),
                HARVEST_CHARGES_PER_LEVEL * (instance.getAmplifier() + 1));
    }

    /**
     * 效果被移除时触发，清理丰收效果的充能记录。
     *
     * @param event 效果移除事件
     */
    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        MobEffectInstance instance = event.getEffectInstance();
        if (instance != null && instance.getEffect() == KSFEffects.HARVEST.get()) {
            HARVEST_CHARGES_LEFT.remove(event.getEntity().getUUID());
        }
    }

    /**
     * 效果到期时触发，清理丰收效果的充能记录。
     *
     * @param event 效果到期事件
     */
    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        MobEffectInstance instance = event.getEffectInstance();
        if (instance != null && instance.getEffect() == KSFEffects.HARVEST.get()) {
            HARVEST_CHARGES_LEFT.remove(event.getEntity().getUUID());
        }
    }

    /**
     * 计算丰收效果当前的充能次数。
     *
     * @param entity 持有者
     * @return 按效果等级计算的剩余次数
     */
    private static int harvestCharges(LivingEntity entity) {
        MobEffectInstance instance = entity.getEffect(KSFEffects.HARVEST.get());
        int amplifier = instance == null ? 0 : instance.getAmplifier();
        return HARVEST_CHARGES_PER_LEVEL * (amplifier + 1);
    }

    /**
     * 花径方块产生掉落时触发。
     * <p>
     * 取消花径方块的掉落并停止追踪，避免花开随行效果刷取野花。
     *
     * @param event 方块掉落事件
     */
    @SubscribeEvent
    public static void onWalkFlowerDrops(BlockEvent.BreakEvent event) {
        BlockPos pos = event.getPos();
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }
        boolean trail = FlowerPathEffect.isTrailBlock(server, pos);
        if (!trail) {
            Player breaker = event.getPlayer();
            if (breaker == null
                    || !breaker.hasEffect(KSFEffects.FLOWER_PATH.get())
                    || FlowerPathEffect.isSheetItem(breaker.getMainHandItem())) {
                return;
            }
            Block held = event.getState().getBlock();
            if (held == Blocks.AIR || held != FlowerPathEffect.wildflowers()) {
                return;
            }
        }
        FlowerPathEffect.untrackTrail(server, pos);
        event.setCanceled(true);
        server.removeBlock(pos, false);
    }

    /**
     * 维度卸载时触发。
     * <p>
     * 清理该维度的花径追踪数据。
     *
     * @param event 维度卸载事件
     */
    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel server) {
            FlowerPathEffect.clearTrail(server.dimension());
        }
    }

    /**
     * 开始使用物品时触发。
     * <p>
     * 嗅探者之魂效果下瞄准可挖掘地面时进入刷子挖掘会话。
     *
     * @param event 物品使用开始事件
     */
    @SubscribeEvent
    public static void onBrushUseStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof Player player)
                || event.getItem() != player.getMainHandItem()
                || !event.getItem().is(Items.BRUSH)
                || !player.hasEffect(KSFEffects.SNIFFER_SOUL.get())) {
            return;
        }
        HitResult hit = brushAim(player);
        if (hit.getType() != HitResult.Type.BLOCK
                || !(hit instanceof BlockHitResult blockHit)
                || !isSnifferGround(player.level().getBlockState(blockHit.getBlockPos()))) {
            return;
        }
        if (player.level().isClientSide) {
            return;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        BRUSH_TARGET.put(player.getUUID(), blockHit.getBlockPos());
        serverPlayer.serverLevel().playSound(null, blockHit.getBlockPos(), SoundEvents.SNIFFER_DIGGING,
                SoundSource.BLOCKS, 1.0f, 1.0f);
        event.setDuration(BRUSH_DIG_TICKS);
    }

    /**
     * 使用物品每 tick 触发。
     * <p>
     * 校验挖掘条件，失效时中断刷子挖掘会话。
     *
     * @param event 物品使用 tick 事件
     */
    @SubscribeEvent
    public static void onBrushUseTick(LivingEntityUseItemEvent.Tick event) {
        ServerPlayer player = digSessionPlayer(event);
        if (player == null) {
            return;
        }
        UUID uuid = player.getUUID();
        HitResult hit = brushAim(player);
        if (!player.hasEffect(KSFEffects.SNIFFER_SOUL.get())
                || !player.getMainHandItem().is(Items.BRUSH)
                || hit.getType() != HitResult.Type.BLOCK
                || !(hit instanceof BlockHitResult blockHit)
                || !isSnifferGround(player.level().getBlockState(blockHit.getBlockPos()))) {
            clearBrushSession(player, false);
            event.setCanceled(true);
            return;
        }
        BRUSH_TARGET.put(uuid, blockHit.getBlockPos());
    }

    /**
     * 完成使用物品时触发。
     * <p>
     * 消耗刷子耐久、播放特效并发放一次考古战利品。
     *
     * @param event 物品使用完成事件
     */
    @SubscribeEvent
    public static void onBrushUseFinish(LivingEntityUseItemEvent.Finish event) {
        ServerPlayer player = digSessionPlayer(event);
        if (player == null) {
            return;
        }
        UUID uuid = player.getUUID();
        ServerLevel server = player.serverLevel();
        BlockPos pos = BRUSH_TARGET.get(uuid);
        clearBrushSession(player, true);

        player.getMainHandItem().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));

        server.playSound(null, pos, SoundEvents.SNIFFER_DROP_SEED, SoundSource.BLOCKS, 1.0f, 1.0f);
        server.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.5, 0.3, 0.5, 0.1);

        SnifferDig loot = rollSnifferLoot(server, pos, player.getRandom());
        if (!loot.stack().isEmpty()) {
            ItemEntity itemEntity = new ItemEntity(server,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, loot.stack());
            itemEntity.setDefaultPickUpDelay();
            server.addFreshEntity(itemEntity);
        }
        DrinkEvents.shortenEffect(player, KSFEffects.SNIFFER_SOUL.get(), loot.costTicks());
    }

    /**
     * 中断使用物品时触发。
     * <p>
     * 清理未完成的刷子挖掘会话。
     *
     * @param event 物品使用中断事件
     */
    @SubscribeEvent
    public static void onBrushUseStop(LivingEntityUseItemEvent.Stop event) {
        ServerPlayer player = digSessionPlayer(event);
        if (player != null) {
            clearBrushSession(player, false);
        }
    }

    /**
     * 获取玩家视线前方的命中结果。
     *
     * @param player 玩家
     * @return 命中结果
     */
    public static HitResult brushAim(Player player) {
        return ProjectileUtil.getHitResultOnViewVector(
                player, e -> !e.isSpectator() && e.isPickable(), player.getAttributeValue(net.minecraftforge.common.ForgeMod.BLOCK_REACH.get()));
    }

    /**
     * 若事件属于有效的刷子挖掘会话，则返回对应的服务端玩家。
     *
     * @param event 物品使用事件
     * @return 会话玩家，否则返回 null
     */
    public static ServerPlayer digSessionPlayer(LivingEntityUseItemEvent event) {
        if (event.getEntity().level().isClientSide
                || !(event.getEntity() instanceof ServerPlayer player)
                || !event.getItem().is(Items.BRUSH)
                || !BRUSH_TARGET.containsKey(player.getUUID())) {
            return null;
        }
        return player;
    }

    /**
     * 结束刷子挖掘会话，并向周围玩家停止嗅探音效。
     *
     * @param player 服务端玩家
     * @param completed 是否为正常完成
     */
    public static void clearBrushSession(ServerPlayer player, boolean completed) {
        UUID uuid = player.getUUID();
        BlockPos pos = BRUSH_TARGET.remove(uuid);
        if (pos == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        ClientboundStopSoundPacket stop = new ClientboundStopSoundPacket(
                SoundEvents.SNIFFER_DIGGING.getLocation(), SoundSource.BLOCKS);
        for (ServerPlayer listener : level.players()) {
            listener.connection.send(stop);
        }
        if (!completed) {
            level.playSound(null, pos, SoundEvents.SNIFFER_DIGGING_STOP,
                    SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }

    /**
     * 判断方块是否可作为嗅探挖掘地面。
     *
     * @param state 方块状态
     * @return 是否为可挖掘地面
     */
    public static boolean isSnifferGround(BlockState state) {
        if (state.is(Blocks.SUSPICIOUS_SAND) || state.is(Blocks.SUSPICIOUS_GRAVEL)) {
            return false;
        }
        if (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.MUD)
                || state.is(Blocks.MUDDY_MANGROVE_ROOTS)) {
            return true;
        }
        if (state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL)) {
            return true;
        }
        if (paleMossBlock == null) {
            paleMossBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace("pale_moss_block"));
        }
        return state.is(paleMossBlock);
    }

    /**
     * 生成嗅探兽挖掘战利品。
     * <p>
     * 先按稀有概率决定是否走稀有池：稀有池从稀有战利品标签中抽取，
     * 并额外包含稀有纹饰标签池；普通池从普通战利品标签中抽取，
     * 并额外包含普通陶片与染料标签池。返回抽取结果与对应的消耗刻数。
     *
     * @param level  服务端世界
     * @param pos    方块位置
     * @param random 随机源
     * @return 挖掘结果
     */
    public static SnifferDig rollSnifferLoot(ServerLevel level, BlockPos pos, RandomSource random) {
        boolean rare = random.nextFloat() < SNIFFER_RARE_CHANCE;
        ItemStack stack;
        if (rare) {
            stack = rollFromPools(KSFItemTags.SNIFFER_RARE_LOOT,
                    List.of(KSFItemTags.SNIFFER_RARE_TRIMS), random);
        } else {
            stack = rollFromPools(KSFItemTags.SNIFFER_COMMON_LOOT,
                    List.of(KSFItemTags.SNIFFER_COMMON_SHERDS, KSFItemTags.SNIFFER_COMMON_DYES), random);
        }
        return new SnifferDig(stack, rare ? SNIFFER_RARE_COST_TICKS : SNIFFER_COMMON_COST_TICKS);
    }

    /**
     * 从物品标签与若干个随机池标签中抽取一个战利品。
     * <p>
     * 物品标签里的每个物品各占一份权重；每个随机池整体只占一份权重，
     * 命中后再从该池里随机取一个物品。
     *
     * @param itemTag 物品标签
     * @param poolTags 随机池标签
     * @param random 随机源
     * @return 抽中的物品堆，标签全为空时返回空堆
     */
    private static ItemStack rollFromPools(TagKey<Item> itemTag, List<TagKey<Item>> poolTags, RandomSource random) {
        List<Item> items = tagItems(itemTag);
        List<List<Item>> pools = new ArrayList<>();
        for (TagKey<Item> tag : poolTags) {
            List<Item> pool = tagItems(tag);
            if (!pool.isEmpty()) {
                pools.add(pool);
            }
        }
        int total = items.size() + pools.size();
        if (total == 0) {
            return ItemStack.EMPTY;
        }
        int pick = random.nextInt(total);
        if (pick < items.size()) {
            return new ItemStack(items.get(pick));
        }
        List<Item> pool = pools.get(pick - items.size());
        return new ItemStack(pool.get(random.nextInt(pool.size())));
    }

    /**
     * 读取物品标签的全部内容。
     *
     * @param tag 物品标签
     * @return 标签内的物品列表，标签不存在时返回空列表
     */
    private static List<Item> tagItems(TagKey<Item> tag) {
        return BuiltInRegistries.ITEM.getTag(tag)
                .map(named -> named.stream().map(holder -> holder.value()).toList())
                .orElse(List.of());
    }

    /**
     * 玩家退出时触发。
     * <p>
     * 清理该玩家的丰收与刷子挖掘状态。
     *
     * @param event 退出事件
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        HARVEST_CHARGES_LEFT.remove(uuid);
        clearBrushSession((ServerPlayer) event.getEntity(), false);
    }

    /**
     * 嗅探挖掘结果。
     * <p>
     * 记录一次刷子挖掘的掉落物与需要消耗的效果时长。
     */
    record SnifferDig(ItemStack stack, int costTicks) {
    }

    private HarvestEvents() {
    }
}
