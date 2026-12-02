package com.rlosking.flora.init;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.item.FlowerCakeItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public interface KSFItems {
    DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, KaleidoscopeFlora.MODID);

    // ==================== 花茶包 ====================
    /** 蒲公英花茶包 */
    RegistryObject<Item> DANDELION_TEA_BAG = ITEMS.register("dandelion_tea_bag", () -> new Item(new Item.Properties()));
    /** 虞美人花茶包 */
    RegistryObject<Item> POPPY_TEA_BAG = ITEMS.register("poppy_tea_bag", () -> new Item(new Item.Properties()));
    /** 兰花花茶包 */
    RegistryObject<Item> BLUE_ORCHID_TEA_BAG = ITEMS.register("blue_orchid_tea_bag", () -> new Item(new Item.Properties()));
    /** 绒球葱花茶包 */
    RegistryObject<Item> ALLIUM_TEA_BAG = ITEMS.register("allium_tea_bag", () -> new Item(new Item.Properties()));
    /** 蓝花美耳草花茶包 */
    RegistryObject<Item> AZURE_BLUET_TEA_BAG = ITEMS.register("azure_bluet_tea_bag", () -> new Item(new Item.Properties()));
    /** 红色郁金香花茶包 */
    RegistryObject<Item> RED_TULIP_TEA_BAG = ITEMS.register("red_tulip_tea_bag", () -> new Item(new Item.Properties()));
    /** 橙色郁金香花茶包 */
    RegistryObject<Item> ORANGE_TULIP_TEA_BAG = ITEMS.register("orange_tulip_tea_bag", () -> new Item(new Item.Properties()));
    /** 白色郁金香花茶包 */
    RegistryObject<Item> WHITE_TULIP_TEA_BAG = ITEMS.register("white_tulip_tea_bag", () -> new Item(new Item.Properties()));
    /** 粉色郁金香花茶包 */
    RegistryObject<Item> PINK_TULIP_TEA_BAG = ITEMS.register("pink_tulip_tea_bag", () -> new Item(new Item.Properties()));
    /** 滨菊花茶包 */
    RegistryObject<Item> OXEYE_DAISY_TEA_BAG = ITEMS.register("oxeye_daisy_tea_bag", () -> new Item(new Item.Properties()));
    /** 矢车菊花茶包 */
    RegistryObject<Item> CORNFLOWER_TEA_BAG = ITEMS.register("cornflower_tea_bag", () -> new Item(new Item.Properties()));
    /** 铃兰花茶包 */
    RegistryObject<Item> LILY_OF_THE_VALLEY_TEA_BAG = ITEMS.register("lily_of_the_valley_tea_bag", () -> new Item(new Item.Properties()));
    /** 凋灵玫瑰花茶包 */
    RegistryObject<Item> WITHER_ROSE_TEA_BAG = ITEMS.register("wither_rose_tea_bag", () -> new Item(new Item.Properties()));
    /** 火把花花茶包 */
    RegistryObject<Item> TORCHFLOWER_TEA_BAG = ITEMS.register("torchflower_tea_bag", () -> new Item(new Item.Properties()));
    /** 向日葵花茶包 */
    RegistryObject<Item> SUNFLOWER_TEA_BAG = ITEMS.register("sunflower_tea_bag", () -> new Item(new Item.Properties()));
    /** 丁香花茶包 */
    RegistryObject<Item> LILAC_TEA_BAG = ITEMS.register("lilac_tea_bag", () -> new Item(new Item.Properties()));
    /** 玫瑰丛花茶包 */
    RegistryObject<Item> ROSE_BUSH_TEA_BAG = ITEMS.register("rose_bush_tea_bag", () -> new Item(new Item.Properties()));
    /** 牡丹花茶包 */
    RegistryObject<Item> PEONY_TEA_BAG = ITEMS.register("peony_tea_bag", () -> new Item(new Item.Properties()));
    /** 瓶子草花茶包 */
    RegistryObject<Item> PITCHER_PLANT_TEA_BAG = ITEMS.register("pitcher_plant_tea_bag", () -> new Item(new Item.Properties()));
    /** 粉红色花瓣花茶包 */
    RegistryObject<Item> PINK_PETALS_TEA_BAG = ITEMS.register("pink_petals_tea_bag", () -> new Item(new Item.Properties()));
    /** 紫颂花花茶包 */
    RegistryObject<Item> CHORUS_FLOWER_TEA_BAG = ITEMS.register("chorus_flower_tea_bag", () -> new Item(new Item.Properties()));
    /** 孢子花花茶包 */
    RegistryObject<Item> SPORE_BLOSSOM_TEA_BAG = ITEMS.register("spore_blossom_tea_bag", () -> new Item(new Item.Properties()));


    // ==================== 联动 - 花茶包 ====================
    // VanillaBackport
    /** 野花花茶包 */
    RegistryObject<Item> WILDFLOWERS_TEA_BAG = backportTeaBag("wildflowers");
    /** 仙人掌花花茶包 */
    RegistryObject<Item> CACTUS_FLOWER_TEA_BAG = backportTeaBag("cactus_flower");
    /** 眼眸花花茶包 */
    RegistryObject<Item> EYEBLOSSOM_TEA_BAG = backportTeaBag("eyeblossom");
    /** 金蒲公英花茶包 */
    RegistryObject<Item> GOLDEN_DANDELION_TEA_BAG = backportTeaBag("golden_dandelion");


    // ==================== 鲜花饼 ====================
    /** 生鲜花饼 */
    RegistryObject<Item> RAW = ITEMS.register("raw_flower_cake", () -> new Item(new Item.Properties().stacksTo(16)));
    /** 鲜花饼 */
    RegistryObject<FlowerCakeItem> FLOWER_CAKE = ITEMS.register("flower_cake", () -> new FlowerCakeItem(new Item.Properties().food(cakeFood())));
    /** 一盘鲜花饼 */
    RegistryObject<BlockItem> PLATE = ITEMS.register("plate_flower_cake",
            () -> new BlockItem(KSFBlocks.PLATE_FLOWER_CAKE.get(), new Item.Properties().stacksTo(16)));


    private static RegistryObject<Item> backportTeaBag(String flower) {
        if (!ModList.get().isLoaded("vanillabackport")) {
            return null;
        }
        return ITEMS.register(flower + "_tea_bag", () -> new Item(new Item.Properties()));
    }

    private static FoodProperties cakeFood() {
        return new FoodProperties.Builder()
                .nutrition(6)
                .saturationMod(0.6F)
                .alwaysEat()
                .build();
    }

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        KaleidoscopeFlora.LOGGER.info("Flower tea bags registered (VanillaBackport: {})",
                ModList.get().isLoaded("vanillabackport"));
    }
}
