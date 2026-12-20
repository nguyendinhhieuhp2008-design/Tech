package com.futuretech;

import com.futuretech.energy.ItemEnergyStorage;
import com.futuretech.item.BatteryBlockItem;
import com.futuretech.item.TechArmorItem;
import com.futuretech.item.TechMeleeWeaponItem;
import com.futuretech.item.TechRangedWeaponItem;
import com.futuretech.item.WeaponType;
import com.futuretech.registry.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(FutureTech.MODID)
public class FutureTech {
    public static final String MODID = "futuretech";

    public FutureTech(IEventBus modEventBus) {
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Pin & Cap dien
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.BATTERY.get(),
                (be, side) -> be.getEnergyStorage()
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.CABLE.get(),
                (be, side) -> be.getEnergyStorage()
        );

        // May phat dien
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.GENERATOR.get(),
                (be, side) -> be.getEnergyStorage()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.GENERATOR.get(),
                (be, side) -> be.getGeneratorType().usesFuelSlot() ? be.getInventory() : null
        );

        // May moc
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.MACHINE.get(),
                (be, side) -> be.getEnergyStorage()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.MACHINE.get(),
                (be, side) -> be.getInventory()
        );

        // Item Pin cam tay
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> {
                    BatteryBlockItem item = (BatteryBlockItem) stack.getItem();
                    return new ItemEnergyStorage(stack, item.getTier().getCapacity(), item.getTier().getTransferRate());
                },
                ModItems.BASIC_BATTERY.get(),
                ModItems.ADVANCED_BATTERY.get(),
                ModItems.QUANTUM_BATTERY.get()
        );

        // 24 mon Giap cong nghe
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> {
                    TechArmorItem armor = (TechArmorItem) stack.getItem();
                    return new ItemEnergyStorage(stack, armor.getTier().getCapacity(), armor.getTier().getTransferRate());
                },
                ModItems.NANO_HELMET.get(), ModItems.NANO_CHESTPLATE.get(), ModItems.NANO_LEGGINGS.get(), ModItems.NANO_BOOTS.get(),
                ModItems.PHOTON_HELMET.get(), ModItems.PHOTON_CHESTPLATE.get(), ModItems.PHOTON_LEGGINGS.get(), ModItems.PHOTON_BOOTS.get(),
                ModItems.PLASMA_HELMET.get(), ModItems.PLASMA_CHESTPLATE.get(), ModItems.PLASMA_LEGGINGS.get(), ModItems.PLASMA_BOOTS.get(),
                ModItems.CYBERNETIC_HELMET.get(), ModItems.CYBERNETIC_CHESTPLATE.get(), ModItems.CYBERNETIC_LEGGINGS.get(), ModItems.CYBERNETIC_BOOTS.get(),
                ModItems.QUANTUM_HELMET.get(), ModItems.QUANTUM_CHESTPLATE.get(), ModItems.QUANTUM_LEGGINGS.get(), ModItems.QUANTUM_BOOTS.get(),
                ModItems.TITAN_EXO_HELMET.get(), ModItems.TITAN_EXO_CHESTPLATE.get(), ModItems.TITAN_EXO_LEGGINGS.get(), ModItems.TITAN_EXO_BOOTS.get()
        );

        // 16 Vu khi tuong lai
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> {
                    WeaponType wt = stack.getItem() instanceof TechMeleeWeaponItem m
                            ? m.getWeaponType()
                            : ((TechRangedWeaponItem) stack.getItem()).getWeaponType();
                    return new ItemEnergyStorage(stack, wt.getCapacity(), wt.getTransferRate());
                },
                ModItems.LASER_SWORD.get(), ModItems.PLASMA_SWORD.get(), ModItems.VIBRO_BLADE.get(), ModItems.SHOCK_GAUNTLET.get(),
                ModItems.LASER_PISTOL.get(), ModItems.PLASMA_GUN.get(), ModItems.RAY_GUN.get(), ModItems.PULSE_RIFLE.get(),
                ModItems.RAILGUN.get(), ModItems.QUANTUM_SNIPER.get(), ModItems.FREEZE_GUN.get(), ModItems.LIGHTNING_GUN.get(),
                ModItems.SHOULDER_CANNON.get(), ModItems.EMP_GRENADE.get(), ModItems.PLASMA_GRENADE.get(), ModItems.ENERGY_BOW.get()
        );
    }
}
