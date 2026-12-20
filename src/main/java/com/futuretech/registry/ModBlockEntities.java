package com.futuretech.registry;

import com.futuretech.FutureTech;
import com.futuretech.blockentity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FutureTech.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryBlockEntity>> BATTERY =
            BLOCK_ENTITIES.register("battery", () -> BlockEntityType.Builder.of(
                    BatteryBlockEntity::new,
                    ModBlocks.BASIC_BATTERY.get(),
                    ModBlocks.ADVANCED_BATTERY.get(),
                    ModBlocks.QUANTUM_BATTERY.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyCableBlockEntity>> CABLE =
            BLOCK_ENTITIES.register("cable", () -> BlockEntityType.Builder.of(
                    EnergyCableBlockEntity::new,
                    ModBlocks.COPPER_CABLE.get(),
                    ModBlocks.GOLD_CABLE.get(),
                    ModBlocks.QUANTUM_CABLE.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeneratorBlockEntity>> GENERATOR =
            BLOCK_ENTITIES.register("generator", () -> BlockEntityType.Builder.of(
                    GeneratorBlockEntity::new,
                    ModBlocks.FUEL_GENERATOR.get(),
                    ModBlocks.BASIC_SOLAR_PANEL.get(),
                    ModBlocks.ADVANCED_SOLAR_PANEL.get(),
                    ModBlocks.QUANTUM_SOLAR_PANEL.get(),
                    ModBlocks.WIND_TURBINE.get(),
                    ModBlocks.HYDRO_GENERATOR.get(),
                    ModBlocks.GEOTHERMAL_GENERATOR.get(),
                    ModBlocks.FUSION_REACTOR.get(),
                    ModBlocks.BIO_GENERATOR.get(),
                    ModBlocks.REDSTONE_GENERATOR.get(),
                    ModBlocks.LIGHTNING_GENERATOR.get(),
                    ModBlocks.KINETIC_GENERATOR.get(),
                    ModBlocks.VOID_REACTOR.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> MACHINE =
            BLOCK_ENTITIES.register("machine", () -> BlockEntityType.Builder.of(
                    MachineBlockEntity::new,
                    ModBlocks.CRUSHER.get(),
                    ModBlocks.ELECTRIC_FURNACE.get(),
                    ModBlocks.COMPRESSOR.get(),
                    ModBlocks.BATTERY_CHARGER.get(),
                    ModBlocks.TECH_WORKBENCH.get(),
                    ModBlocks.GEAR_CHARGER.get()
            ).build(null));
}
