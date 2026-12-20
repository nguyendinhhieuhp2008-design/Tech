package com.futuretech.item;

import com.futuretech.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Consumer;

public class TechArmorItem extends ArmorItem {
    private final TechArmorTier tier;

    public TechArmorItem(Holder<ArmorMaterial> material, Type type, TechArmorTier tier, Properties properties) {
        super(material, type, properties.stacksTo(1));
        this.tier = tier;
    }

    public TechArmorTier getTier() { return tier; }

    public int getEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
    }

    public boolean consumeEnergy(ItemStack stack, int amount) {
        int current = getEnergy(stack);
        if (current < amount) return false;
        stack.set(ModDataComponents.ENERGY.get(), current - amount);
        return true;
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<Item> onBroken) {
        if (consumeEnergy(stack, amount * 100)) return 0;
        return super.damageItem(stack, amount, entity, onBroken);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getEnergy(stack) / tier.getCapacity());
    }

    @Override
    public int getBarColor(ItemStack stack) { return 0x00E5FF; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int energy = getEnergy(stack);
        int pct = (int) ((energy * 100L) / tier.getCapacity());
        tooltip.add(Component.translatable("tooltip.futuretech.energy", energy, tier.getCapacity(), pct)
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.futuretech.armor." + tier.getId())
                .withStyle(ChatFormatting.GRAY));
    }
}
