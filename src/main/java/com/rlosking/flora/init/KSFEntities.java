package com.rlosking.flora.init;

import com.rlosking.flora.KaleidoscopeFlora;
import com.rlosking.flora.entity.ThrownFlowerCake;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public interface KSFEntities {
    DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES, KaleidoscopeFlora.MODID);

    /** 投掷出去的鲜花饼 */
    RegistryObject<EntityType<ThrownFlowerCake>> FLOWER_CAKE = ENTITY_TYPES.register("flower_cake",
            () -> EntityType.Builder.<ThrownFlowerCake>of(ThrownFlowerCake::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("flower_cake"));

    static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
    }
}
