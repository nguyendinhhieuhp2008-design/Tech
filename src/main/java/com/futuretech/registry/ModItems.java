package com.futuretech.registry;

import com.futuretech.FutureTech;
import com.futuretech.item.*;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FutureTech.MODID);

    // Pin, Cap & Multimeter
    public static final DeferredItem<BatteryBlockItem> BASIC_BATTERY = ITEMS.register("basic_battery", () -> new BatteryBlockItem(ModBlocks.BASIC_BATTERY.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BatteryBlockItem> ADVANCED_BATTERY = ITEMS.register("advanced_battery", () -> new BatteryBlockItem(ModBlocks.ADVANCED_BATTERY.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BatteryBlockItem> QUANTUM_BATTERY = ITEMS.register("quantum_battery", () -> new BatteryBlockItem(ModBlocks.QUANTUM_BATTERY.get(), new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BlockItem> COPPER_CABLE = ITEMS.registerSimpleBlockItem("copper_cable", ModBlocks.COPPER_CABLE);
    public static final DeferredItem<BlockItem> GOLD_CABLE = ITEMS.registerSimpleBlockItem("gold_cable", ModBlocks.GOLD_CABLE);
    public static final DeferredItem<BlockItem> QUANTUM_CABLE = ITEMS.registerSimpleBlockItem("quantum_cable", ModBlocks.QUANTUM_CABLE);
    public static final DeferredItem<MultimeterItem> MULTIMETER = ITEMS.register("multimeter", () -> new MultimeterItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<GuideBookItem> GUIDE_BOOK = ITEMS.register("guide_book", () -> new GuideBookItem(new Item.Properties()));

    // 13 May phat dien
    public static final DeferredItem<BlockItem> FUEL_GENERATOR = ITEMS.registerSimpleBlockItem("fuel_generator", ModBlocks.FUEL_GENERATOR);
    public static final DeferredItem<BlockItem> BASIC_SOLAR_PANEL = ITEMS.registerSimpleBlockItem("basic_solar_panel", ModBlocks.BASIC_SOLAR_PANEL);
    public static final DeferredItem<BlockItem> ADVANCED_SOLAR_PANEL = ITEMS.registerSimpleBlockItem("advanced_solar_panel", ModBlocks.ADVANCED_SOLAR_PANEL);
    public static final DeferredItem<BlockItem> QUANTUM_SOLAR_PANEL = ITEMS.registerSimpleBlockItem("quantum_solar_panel", ModBlocks.QUANTUM_SOLAR_PANEL);
    public static final DeferredItem<BlockItem> WIND_TURBINE = ITEMS.registerSimpleBlockItem("wind_turbine", ModBlocks.WIND_TURBINE);
    public static final DeferredItem<BlockItem> HYDRO_GENERATOR = ITEMS.registerSimpleBlockItem("hydro_generator", ModBlocks.HYDRO_GENERATOR);
    public static final DeferredItem<BlockItem> GEOTHERMAL_GENERATOR = ITEMS.registerSimpleBlockItem("geothermal_generator", ModBlocks.GEOTHERMAL_GENERATOR);
    public static final DeferredItem<BlockItem> FUSION_REACTOR = ITEMS.registerSimpleBlockItem("fusion_reactor", ModBlocks.FUSION_REACTOR);
    public static final DeferredItem<BlockItem> BIO_GENERATOR = ITEMS.registerSimpleBlockItem("bio_generator", ModBlocks.BIO_GENERATOR);
    public static final DeferredItem<BlockItem> REDSTONE_GENERATOR = ITEMS.registerSimpleBlockItem("redstone_generator", ModBlocks.REDSTONE_GENERATOR);
    public static final DeferredItem<BlockItem> LIGHTNING_GENERATOR = ITEMS.registerSimpleBlockItem("lightning_generator", ModBlocks.LIGHTNING_GENERATOR);
    public static final DeferredItem<BlockItem> KINETIC_GENERATOR = ITEMS.registerSimpleBlockItem("kinetic_generator", ModBlocks.KINETIC_GENERATOR);
    public static final DeferredItem<BlockItem> VOID_REACTOR = ITEMS.registerSimpleBlockItem("void_reactor", ModBlocks.VOID_REACTOR);

    // 6 May moc
    public static final DeferredItem<BlockItem> CRUSHER = ITEMS.registerSimpleBlockItem("crusher", ModBlocks.CRUSHER);
    public static final DeferredItem<BlockItem> ELECTRIC_FURNACE = ITEMS.registerSimpleBlockItem("electric_furnace", ModBlocks.ELECTRIC_FURNACE);
    public static final DeferredItem<BlockItem> COMPRESSOR = ITEMS.registerSimpleBlockItem("compressor", ModBlocks.COMPRESSOR);
    public static final DeferredItem<BlockItem> BATTERY_CHARGER = ITEMS.registerSimpleBlockItem("battery_charger", ModBlocks.BATTERY_CHARGER);
    public static final DeferredItem<BlockItem> TECH_WORKBENCH = ITEMS.registerSimpleBlockItem("tech_workbench", ModBlocks.TECH_WORKBENCH);
    public static final DeferredItem<BlockItem> GEAR_CHARGER = ITEMS.registerSimpleBlockItem("gear_charger", ModBlocks.GEAR_CHARGER);

    // Vat lieu trung gian & Quang
    public static final DeferredItem<Item> IRON_DUST = ITEMS.registerSimpleItem("iron_dust");
    public static final DeferredItem<Item> GOLD_DUST = ITEMS.registerSimpleItem("gold_dust");
    public static final DeferredItem<Item> COPPER_DUST = ITEMS.registerSimpleItem("copper_dust");
    public static final DeferredItem<Item> IRON_PLATE = ITEMS.registerSimpleItem("iron_plate");
    public static final DeferredItem<Item> GOLD_PLATE = ITEMS.registerSimpleItem("gold_plate");
    public static final DeferredItem<Item> COPPER_PLATE = ITEMS.registerSimpleItem("copper_plate");
    public static final DeferredItem<Item> BASIC_CIRCUIT = ITEMS.registerSimpleItem("basic_circuit");
    public static final DeferredItem<Item> ADVANCED_CIRCUIT = ITEMS.registerSimpleItem("advanced_circuit");

    public static final DeferredItem<BlockItem> TITANIUM_ORE = ITEMS.registerSimpleBlockItem("titanium_ore", ModBlocks.TITANIUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TITANIUM_ORE = ITEMS.registerSimpleBlockItem("deepslate_titanium_ore", ModBlocks.DEEPSLATE_TITANIUM_ORE);
    public static final DeferredItem<BlockItem> URANIUM_ORE = ITEMS.registerSimpleBlockItem("uranium_ore", ModBlocks.URANIUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_URANIUM_ORE = ITEMS.registerSimpleBlockItem("deepslate_uranium_ore", ModBlocks.DEEPSLATE_URANIUM_ORE);
    public static final DeferredItem<BlockItem> QUANTUM_ORE = ITEMS.registerSimpleBlockItem("quantum_ore", ModBlocks.QUANTUM_ORE);

    public static final DeferredItem<Item> RAW_TITANIUM = ITEMS.registerSimpleItem("raw_titanium");
    public static final DeferredItem<Item> TITANIUM_INGOT = ITEMS.registerSimpleItem("titanium_ingot");
    public static final DeferredItem<Item> RAW_URANIUM = ITEMS.registerSimpleItem("raw_uranium");
    public static final DeferredItem<Item> URANIUM_INGOT = ITEMS.registerSimpleItem("uranium_ingot");
    public static final DeferredItem<Item> QUANTUM_SHARD = ITEMS.registerSimpleItem("quantum_shard");
    public static final DeferredItem<Item> QUANTUM_INGOT = ITEMS.registerSimpleItem("quantum_ingot");

    // 24 mon Giap cong nghe
    private static DeferredItem<TechArmorItem> registerArmor(
            String name, DeferredHolder<ArmorMaterial, ArmorMaterial> mat, ArmorItem.Type type, TechArmorTier tier) {
        return ITEMS.register(name, () -> new TechArmorItem(mat, type, tier, new Item.Properties()));
    }

    public static final DeferredItem<TechArmorItem> NANO_HELMET = registerArmor("nano_helmet", ModArmorMaterials.NANO, ArmorItem.Type.HELMET, TechArmorTier.NANO);
    public static final DeferredItem<TechArmorItem> NANO_CHESTPLATE = registerArmor("nano_chestplate", ModArmorMaterials.NANO, ArmorItem.Type.CHESTPLATE, TechArmorTier.NANO);
    public static final DeferredItem<TechArmorItem> NANO_LEGGINGS = registerArmor("nano_leggings", ModArmorMaterials.NANO, ArmorItem.Type.LEGGINGS, TechArmorTier.NANO);
    public static final DeferredItem<TechArmorItem> NANO_BOOTS = registerArmor("nano_boots", ModArmorMaterials.NANO, ArmorItem.Type.BOOTS, TechArmorTier.NANO);

    public static final DeferredItem<TechArmorItem> PHOTON_HELMET = registerArmor("photon_helmet", ModArmorMaterials.PHOTON, ArmorItem.Type.HELMET, TechArmorTier.PHOTON);
    public static final DeferredItem<TechArmorItem> PHOTON_CHESTPLATE = registerArmor("photon_chestplate", ModArmorMaterials.PHOTON, ArmorItem.Type.CHESTPLATE, TechArmorTier.PHOTON);
    public static final DeferredItem<TechArmorItem> PHOTON_LEGGINGS = registerArmor("photon_leggings", ModArmorMaterials.PHOTON, ArmorItem.Type.LEGGINGS, TechArmorTier.PHOTON);
    public static final DeferredItem<TechArmorItem> PHOTON_BOOTS = registerArmor("photon_boots", ModArmorMaterials.PHOTON, ArmorItem.Type.BOOTS, TechArmorTier.PHOTON);

    public static final DeferredItem<TechArmorItem> PLASMA_HELMET = registerArmor("plasma_helmet", ModArmorMaterials.PLASMA, ArmorItem.Type.HELMET, TechArmorTier.PLASMA);
    public static final DeferredItem<TechArmorItem> PLASMA_CHESTPLATE = registerArmor("plasma_chestplate", ModArmorMaterials.PLASMA, ArmorItem.Type.CHESTPLATE, TechArmorTier.PLASMA);
    public static final DeferredItem<TechArmorItem> PLASMA_LEGGINGS = registerArmor("plasma_leggings", ModArmorMaterials.PLASMA, ArmorItem.Type.LEGGINGS, TechArmorTier.PLASMA);
    public static final DeferredItem<TechArmorItem> PLASMA_BOOTS = registerArmor("plasma_boots", ModArmorMaterials.PLASMA, ArmorItem.Type.BOOTS, TechArmorTier.PLASMA);

    public static final DeferredItem<TechArmorItem> CYBERNETIC_HELMET = registerArmor("cybernetic_helmet", ModArmorMaterials.CYBERNETIC, ArmorItem.Type.HELMET, TechArmorTier.CYBERNETIC);
    public static final DeferredItem<TechArmorItem> CYBERNETIC_CHESTPLATE = registerArmor("cybernetic_chestplate", ModArmorMaterials.CYBERNETIC, ArmorItem.Type.CHESTPLATE, TechArmorTier.CYBERNETIC);
    public static final DeferredItem<TechArmorItem> CYBERNETIC_LEGGINGS = registerArmor("cybernetic_leggings", ModArmorMaterials.CYBERNETIC, ArmorItem.Type.LEGGINGS, TechArmorTier.CYBERNETIC);
    public static final DeferredItem<TechArmorItem> CYBERNETIC_BOOTS = registerArmor("cybernetic_boots", ModArmorMaterials.CYBERNETIC, ArmorItem.Type.BOOTS, TechArmorTier.CYBERNETIC);

    public static final DeferredItem<TechArmorItem> QUANTUM_HELMET = registerArmor("quantum_helmet", ModArmorMaterials.QUANTUM, ArmorItem.Type.HELMET, TechArmorTier.QUANTUM);
    public static final DeferredItem<TechArmorItem> QUANTUM_CHESTPLATE = registerArmor("quantum_chestplate", ModArmorMaterials.QUANTUM, ArmorItem.Type.CHESTPLATE, TechArmorTier.QUANTUM);
    public static final DeferredItem<TechArmorItem> QUANTUM_LEGGINGS = registerArmor("quantum_leggings", ModArmorMaterials.QUANTUM, ArmorItem.Type.LEGGINGS, TechArmorTier.QUANTUM);
    public static final DeferredItem<TechArmorItem> QUANTUM_BOOTS = registerArmor("quantum_boots", ModArmorMaterials.QUANTUM, ArmorItem.Type.BOOTS, TechArmorTier.QUANTUM);

    public static final DeferredItem<TechArmorItem> TITAN_EXO_HELMET = registerArmor("titan_exo_helmet", ModArmorMaterials.TITAN_EXO, ArmorItem.Type.HELMET, TechArmorTier.TITAN_EXO);
    public static final DeferredItem<TechArmorItem> TITAN_EXO_CHESTPLATE = registerArmor("titan_exo_chestplate", ModArmorMaterials.TITAN_EXO, ArmorItem.Type.CHESTPLATE, TechArmorTier.TITAN_EXO);
    public static final DeferredItem<TechArmorItem> TITAN_EXO_LEGGINGS = registerArmor("titan_exo_leggings", ModArmorMaterials.TITAN_EXO, ArmorItem.Type.LEGGINGS, TechArmorTier.TITAN_EXO);
    public static final DeferredItem<TechArmorItem> TITAN_EXO_BOOTS = registerArmor("titan_exo_boots", ModArmorMaterials.TITAN_EXO, ArmorItem.Type.BOOTS, TechArmorTier.TITAN_EXO);

    // 16 Vu khi tuong lai
    public static final DeferredItem<TechMeleeWeaponItem> LASER_SWORD = ITEMS.register("laser_sword", () -> new TechMeleeWeaponItem(WeaponType.LASER_SWORD, new Item.Properties()));
    public static final DeferredItem<TechMeleeWeaponItem> PLASMA_SWORD = ITEMS.register("plasma_sword", () -> new TechMeleeWeaponItem(WeaponType.PLASMA_SWORD, new Item.Properties()));
    public static final DeferredItem<TechMeleeWeaponItem> VIBRO_BLADE = ITEMS.register("vibro_blade", () -> new TechMeleeWeaponItem(WeaponType.VIBRO_BLADE, new Item.Properties()));
    public static final DeferredItem<TechMeleeWeaponItem> SHOCK_GAUNTLET = ITEMS.register("shock_gauntlet", () -> new TechMeleeWeaponItem(WeaponType.SHOCK_GAUNTLET, new Item.Properties()));

    public static final DeferredItem<TechRangedWeaponItem> LASER_PISTOL = ITEMS.register("laser_pistol", () -> new TechRangedWeaponItem(WeaponType.LASER_PISTOL, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> PLASMA_GUN = ITEMS.register("plasma_gun", () -> new TechRangedWeaponItem(WeaponType.PLASMA_GUN, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> RAY_GUN = ITEMS.register("ray_gun", () -> new TechRangedWeaponItem(WeaponType.RAY_GUN, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> PULSE_RIFLE = ITEMS.register("pulse_rifle", () -> new TechRangedWeaponItem(WeaponType.PULSE_RIFLE, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> RAILGUN = ITEMS.register("railgun", () -> new TechRangedWeaponItem(WeaponType.RAILGUN, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> QUANTUM_SNIPER = ITEMS.register("quantum_sniper", () -> new TechRangedWeaponItem(WeaponType.QUANTUM_SNIPER, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> FREEZE_GUN = ITEMS.register("freeze_gun", () -> new TechRangedWeaponItem(WeaponType.FREEZE_GUN, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> LIGHTNING_GUN = ITEMS.register("lightning_gun", () -> new TechRangedWeaponItem(WeaponType.LIGHTNING_GUN, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> SHOULDER_CANNON = ITEMS.register("shoulder_cannon", () -> new TechRangedWeaponItem(WeaponType.SHOULDER_CANNON, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> EMP_GRENADE = ITEMS.register("emp_grenade", () -> new TechRangedWeaponItem(WeaponType.EMP_GRENADE, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> PLASMA_GRENADE = ITEMS.register("plasma_grenade", () -> new TechRangedWeaponItem(WeaponType.PLASMA_GRENADE, new Item.Properties()));
    public static final DeferredItem<TechRangedWeaponItem> ENERGY_BOW = ITEMS.register("energy_bow", () -> new TechRangedWeaponItem(WeaponType.ENERGY_BOW, new Item.Properties()));
}
