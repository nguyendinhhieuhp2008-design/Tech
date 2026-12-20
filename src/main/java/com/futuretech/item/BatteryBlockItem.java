package com.futuretech.item;

import com.futuretech.block.BatteryBlock;
import com.futuretech.block.EnergyTier;
import com.futuretech.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class BatteryBlockItem extends BlockItem {
    private final EnergyTier tier;

    public BatteryBlockItem(BatteryBlock block, Properties properties) {
        super(block, properties);
        this.tier = block.getTier();
    }

    public EnergyTier getTier() { return tier; }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) {
        int energy = stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
        return Math.round(13.0F * energy / tier.getCapacity());
    }

    @Override
    public int getBarColor(ItemStack stack) { return 0x00E5FF; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int energy = stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
        int pct = (int) ((energy * 100L) / tier.getCapacity());
        tooltip.add(Component.translatable("tooltip.futuretech.energy", energy, tier.getCapacity(), pct)
                .withStyle(ChatFormatting.AQUA));
    }
}
