package com.futuretech.registry;

import com.futuretech.FutureTech;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FutureTech.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FUTURE_TECH_TAB =
            CREATIVE_TABS.register("futuretech_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.futuretech"))
                    .icon(() -> new ItemStack(ModItems.QUANTUM_BATTERY.get()))
                    .displayItems((params, output) -> {
                        ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                    })
                    .build());
}
