package com.futuretech.registry;

import com.futuretech.FutureTech;
import com.futuretech.block.*;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FutureTech.MODID);

    private static BlockBehaviour.Properties machineProps() {
        return BlockBehaviour.Properties.of().strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }
    private static BlockBehaviour.Properties cableProps() {
        return BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.METAL).noOcclusion();
    }
    private static BlockBehaviour.Properties solarProps() {
        return BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.GLASS).noOcclusion().requiresCorrectToolForDrops();
    }
    private static BlockBehaviour.Properties oreProps(float strength) {
        return BlockBehaviour.Properties.of().strength(strength).sound(SoundType.STONE).requiresCorrectToolForDrops();
    }

    // Pin & Cap
    public static final DeferredBlock<BatteryBlock> BASIC_BATTERY = BLOCKS.register("basic_battery", () -> new BatteryBlock(machineProps(), EnergyTier.BASIC));
    public static final DeferredBlock<BatteryBlock> ADVANCED_BATTERY = BLOCKS.register("advanced_battery", () -> new BatteryBlock(machineProps(), EnergyTier.ADVANCED));
    public static final DeferredBlock<BatteryBlock> QUANTUM_BATTERY = BLOCKS.register("quantum_battery", () -> new BatteryBlock(machineProps(), EnergyTier.QUANTUM));

    public static final DeferredBlock<EnergyCableBlock> COPPER_CABLE = BLOCKS.register("copper_cable", () -> new EnergyCableBlock(cableProps(), EnergyTier.COPPER_CABLE));
    public static final DeferredBlock<EnergyCableBlock> GOLD_CABLE = BLOCKS.register("gold_cable", () -> new EnergyCableBlock(cableProps(), EnergyTier.GOLD_CABLE));
    public static final DeferredBlock<EnergyCableBlock> QUANTUM_CABLE = BLOCKS.register("quantum_cable", () -> new EnergyCableBlock(cableProps(), EnergyTier.QUANTUM_CABLE));

    // 13 May phat dien
    public static final DeferredBlock<GeneratorBlock> FUEL_GENERATOR = BLOCKS.register("fuel_generator", () -> new GeneratorBlock(machineProps(), GeneratorType.FUEL));
    public static final DeferredBlock<GeneratorBlock> BASIC_SOLAR_PANEL = BLOCKS.register("basic_solar_panel", () -> new GeneratorBlock(solarProps(), GeneratorType.BASIC_SOLAR));
    public static final DeferredBlock<GeneratorBlock> ADVANCED_SOLAR_PANEL = BLOCKS.register("advanced_solar_panel", () -> new GeneratorBlock(solarProps(), GeneratorType.ADVANCED_SOLAR));
    public static final DeferredBlock<GeneratorBlock> QUANTUM_SOLAR_PANEL = BLOCKS.register("quantum_solar_panel", () -> new GeneratorBlock(solarProps(), GeneratorType.QUANTUM_SOLAR));
    public static final DeferredBlock<GeneratorBlock> WIND_TURBINE = BLOCKS.register("wind_turbine", () -> new GeneratorBlock(machineProps(), GeneratorType.WIND));
    public static final DeferredBlock<GeneratorBlock> HYDRO_GENERATOR = BLOCKS.register("hydro_generator", () -> new GeneratorBlock(machineProps(), GeneratorType.HYDRO));
    public static final DeferredBlock<GeneratorBlock> GEOTHERMAL_GENERATOR = BLOCKS.register("geothermal_generator", () -> new GeneratorBlock(machineProps(), GeneratorType.GEOTHERMAL));
    public static final DeferredBlock<GeneratorBlock> FUSION_REACTOR = BLOCKS.register("fusion_reactor", () -> new GeneratorBlock(machineProps().strength(6.0f), GeneratorType.FUSION));
    public static final DeferredBlock<GeneratorBlock> BIO_GENERATOR = BLOCKS.register("bio_generator", () -> new GeneratorBlock(machineProps(), GeneratorType.BIO));
    public static final DeferredBlock<GeneratorBlock> REDSTONE_GENERATOR = BLOCKS.register("redstone_generator", () -> new GeneratorBlock(machineProps(), GeneratorType.REDSTONE));
    public static final DeferredBlock<GeneratorBlock> LIGHTNING_GENERATOR = BLOCKS.register("lightning_generator", () -> new GeneratorBlock(machineProps(), GeneratorType.LIGHTNING));
    public static final DeferredBlock<GeneratorBlock> KINETIC_GENERATOR = BLOCKS.register("kinetic_generator", () -> new GeneratorBlock(machineProps(), GeneratorType.KINETIC));
    public static final DeferredBlock<GeneratorBlock> VOID_REACTOR = BLOCKS.register("void_reactor", () -> new GeneratorBlock(machineProps().strength(10.0f).lightLevel(s -> 7), GeneratorType.VOID));

    // 6 May moc
    public static final DeferredBlock<MachineBlock> CRUSHER = BLOCKS.register("crusher", () -> new MachineBlock(machineProps(), MachineType.CRUSHER));
    public static final DeferredBlock<MachineBlock> ELECTRIC_FURNACE = BLOCKS.register("electric_furnace", () -> new MachineBlock(machineProps(), MachineType.ELECTRIC_FURNACE));
    public static final DeferredBlock<MachineBlock> COMPRESSOR = BLOCKS.register("compressor", () -> new MachineBlock(machineProps(), MachineType.COMPRESSOR));
    public static final DeferredBlock<MachineBlock> BATTERY_CHARGER = BLOCKS.register("battery_charger", () -> new MachineBlock(machineProps(), MachineType.BATTERY_CHARGER));
    public static final DeferredBlock<MachineBlock> TECH_WORKBENCH = BLOCKS.register("tech_workbench", () -> new MachineBlock(machineProps(), MachineType.TECH_WORKBENCH));
    public static final DeferredBlock<MachineBlock> GEAR_CHARGER = BLOCKS.register("gear_charger", () -> new MachineBlock(machineProps(), MachineType.GEAR_CHARGER));

    // Quang moi
    public static final DeferredBlock<DropExperienceBlock> TITANIUM_ORE = BLOCKS.register("titanium_ore", () -> new DropExperienceBlock(UniformInt.of(2, 5), oreProps(3.5f)));
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_TITANIUM_ORE = BLOCKS.register("deepslate_titanium_ore", () -> new DropExperienceBlock(UniformInt.of(2, 5), oreProps(4.5f).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<DropExperienceBlock> URANIUM_ORE = BLOCKS.register("uranium_ore", () -> new DropExperienceBlock(UniformInt.of(3, 6), oreProps(4.0f)));
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_URANIUM_ORE = BLOCKS.register("deepslate_uranium_ore", () -> new DropExperienceBlock(UniformInt.of(3, 6), oreProps(5.0f).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<DropExperienceBlock> QUANTUM_ORE = BLOCKS.register("quantum_ore", () -> new DropExperienceBlock(UniformInt.of(4, 8), oreProps(5.5f).sound(SoundType.DEEPSLATE).lightLevel(s -> 5)));
}
