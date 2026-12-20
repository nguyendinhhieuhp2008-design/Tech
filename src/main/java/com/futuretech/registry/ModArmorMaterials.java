package com.futuretech.registry;

import com.futuretech.FutureTech;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, FutureTech.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NANO = register("nano", 3, 7, 5, 3, 1.0f, 0.0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PHOTON = register("photon", 3, 8, 6, 3, 2.0f, 0.05f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PLASMA = register("plasma", 4, 8, 6, 4, 2.5f, 0.1f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CYBERNETIC = register("cybernetic", 4, 8, 6, 4, 2.5f, 0.1f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> QUANTUM = register("quantum", 5, 10, 7, 4, 3.5f, 0.2f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TITAN_EXO = register("titan_exo", 6, 11, 8, 5, 4.5f, 0.3f);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(
            String name, int helmet, int chest, int legs, int boots, float toughness, float knockback) {
        return ARMOR_MATERIALS.register(name, () -> {
            EnumMap<ArmorItem.Type, Integer> defense = Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, boots);
                map.put(ArmorItem.Type.LEGGINGS, legs);
                map.put(ArmorItem.Type.CHESTPLATE, chest);
                map.put(ArmorItem.Type.HELMET, helmet);
                map.put(ArmorItem.Type.BODY, chest);
            });
            return new ArmorMaterial(
                    defense, 15, SoundEvents.ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.of(Items.IRON_INGOT),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(FutureTech.MODID, name))),
                    toughness, knockback
            );
        });
    }
}
