package com.futuretech.registry;

import com.futuretech.FutureTech;
import com.futuretech.entity.EnergyProjectileEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, FutureTech.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<EnergyProjectileEntity>> ENERGY_PROJECTILE =
            ENTITIES.register("energy_projectile", () -> EntityType.Builder.<EnergyProjectileEntity>of(
                            EnergyProjectileEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("energy_projectile"));
}
