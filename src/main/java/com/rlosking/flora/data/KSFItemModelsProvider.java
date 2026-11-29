package com.rlosking.flora.data;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.init.KSFDrinks;
import com.rlosking.flora.init.KSFItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

public class KSFItemModelsProvider extends ItemModelProvider {
    public KSFItemModelsProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, KaleidoscopeFlora.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // ==================== 花 饮 ====================
        teaDrink(KSFDrinks.WHEN_THE_WIND_RISES);
        teaDrink(KSFDrinks.LULLABY);
        teaDrink(KSFDrinks.FIRST_BLOOM);
        teaDrink(KSFDrinks.FIRE_WALTZ);
        teaDrink(KSFDrinks.THE_UNNOTICED);
        teaDrink(KSFDrinks.CRIMSON_HEARTBEAT);
        teaDrink(KSFDrinks.AUTUMN_SERENADE);
        teaDrink(KSFDrinks.ABSOLUTION);
        teaDrink(KSFDrinks.ROSY_STRIDE);
        teaDrink(KSFDrinks.LOVES_ME_NOT);
        teaDrink(KSFDrinks.PRUSSIAN_LEAP);
        teaDrink(KSFDrinks.MAY_KISS);
        teaDrink(KSFDrinks.FLEURS_DU_MAL);
        teaDrink(KSFDrinks.BREATH_OF_ANCIENTS);
        teaDrink(KSFDrinks.THE_SUNWARD);
        teaDrink(KSFDrinks.SPRING_WALTZ);
        teaDrink(KSFDrinks.TENDER_THORNS);
        teaDrink(KSFDrinks.CORONATION);
        teaDrink(KSFDrinks.VORACIOUS_URN);
        teaDrink(KSFDrinks.HANAMI_TALE);
        teaDrink(KSFDrinks.ECHO_OF_THE_END);
        teaDrink(KSFDrinks.VERNAL_AWAKENING);
        if (KSFDrinks.THE_GAZE != null) {
            teaDrink(KSFDrinks.THE_GAZE);
            teaDrink(KSFDrinks.AS_YOU_WISH);
            teaDrink(KSFDrinks.SPRINGTIME_STROLL);
            teaDrink(KSFDrinks.FLEETING_BLOOM);
        }

        // ==================== 茶包 ====================
        teaBag(KSFItems.DANDELION_TEA_BAG);
        teaBag(KSFItems.POPPY_TEA_BAG);
        teaBag(KSFItems.BLUE_ORCHID_TEA_BAG);
        teaBag(KSFItems.ALLIUM_TEA_BAG);
        teaBag(KSFItems.AZURE_BLUET_TEA_BAG);
        teaBag(KSFItems.RED_TULIP_TEA_BAG);
        teaBag(KSFItems.ORANGE_TULIP_TEA_BAG);
        teaBag(KSFItems.WHITE_TULIP_TEA_BAG);
        teaBag(KSFItems.PINK_TULIP_TEA_BAG);
        teaBag(KSFItems.OXEYE_DAISY_TEA_BAG);
        teaBag(KSFItems.CORNFLOWER_TEA_BAG);
        teaBag(KSFItems.LILY_OF_THE_VALLEY_TEA_BAG);
        teaBag(KSFItems.WITHER_ROSE_TEA_BAG);
        teaBag(KSFItems.TORCHFLOWER_TEA_BAG);
        teaBag(KSFItems.SUNFLOWER_TEA_BAG);
        teaBag(KSFItems.LILAC_TEA_BAG);
        teaBag(KSFItems.ROSE_BUSH_TEA_BAG);
        teaBag(KSFItems.PEONY_TEA_BAG);
        teaBag(KSFItems.PITCHER_PLANT_TEA_BAG);
        teaBag(KSFItems.PINK_PETALS_TEA_BAG);
        teaBag(KSFItems.CHORUS_FLOWER_TEA_BAG);
        teaBag(KSFItems.SPORE_BLOSSOM_TEA_BAG);
        if (KSFItems.WILDFLOWERS_TEA_BAG != null) {
            teaBag(KSFItems.WILDFLOWERS_TEA_BAG);
            teaBag(KSFItems.CACTUS_FLOWER_TEA_BAG);
            teaBag(KSFItems.EYEBLOSSOM_TEA_BAG);
            teaBag(KSFItems.GOLDEN_DANDELION_TEA_BAG);
        }

        // ==================== 食 物 ====================
        food(KSFItems.RAW, "food/raw_flower_cake");
        food(KSFItems.FLOWER_CAKE, "food/flower_cake");
        food(KSFItems.PLATE, "food/plate_flower_cake");

        // ==================== 其 他 ====================
        generated("flora_guide", "flora_guide");
    }

    private void teaDrink(ResourceLocation id) {
        generated(id.getPath(), "flower_tea/" + id.getPath());
    }

    private void teaBag(DeferredItem<?> item) {
        String path = item.getId().getPath();
        generated(path, "tea_bag/" + path);
    }

    private void food(DeferredItem<?> item, String texture) {
        generated(item.getId().getPath(), texture);
    }

    private void generated(String modelName, String texture) {
        withExistingParent(modelName, "item/generated")
                .texture("layer0", KaleidoscopeFlora.id("item/" + texture));
    }
}
