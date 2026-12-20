package com.futuretech.item;

import com.futuretech.entity.EnergyProjectileEntity;
import com.futuretech.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class TechRangedWeaponItem extends Item {
    private final WeaponType weaponType;

    public TechRangedWeaponItem(WeaponType weaponType, Properties properties) {
        super(properties.stacksTo(1));
        this.weaponType = weaponType;
    }

    public WeaponType getWeaponType() { return weaponType; }

    private int getEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
    }

    private boolean isOvercharged(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.WEAPON_MODE.get(), 0) == 1;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);

        if (player.isShiftKeyDown()) {
            int nextMode = isOvercharged(stack) ? 0 : 1;
            stack.set(ModDataComponents.WEAPON_MODE.get(), nextMode);
            player.displayClientMessage(Component.translatable(
                    nextMode == 1 ? "message.futuretech.mode_overcharge" : "message.futuretech.mode_standard")
                    .withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.success(stack);
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        boolean over = isOvercharged(stack);
        int cost = weaponType.getFePerUse() * (over ? 2 : 1);
        int cur = getEnergy(stack);
        if (cur < cost && !player.isCreative()) {
            player.displayClientMessage(Component.translatable("message.futuretech.no_energy")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        if (!player.isCreative()) {
            stack.set(ModDataComponents.ENERGY.get(), cur - cost);
        }

        EnergyProjectileEntity proj = new EnergyProjectileEntity(level, player, weaponType, over);
        proj.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                weaponType.getProjectileSpeed(), over ? 0.5F : 1.0F);
        level.addFreshEntity(proj);

        level.playSound(null, player.blockPosition(),
                weaponType.isLobbed() ? SoundEvents.SNOWBALL_THROW : SoundEvents.BLAZE_SHOOT,
                SoundSource.PLAYERS, 0.5f, over ? 0.8f : 1.5f);
        player.getCooldowns().addCooldown(this, weaponType.getCooldownTicks());

        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getEnergy(stack) / weaponType.getCapacity());
    }

    @Override
    public int getBarColor(ItemStack stack) { return weaponType.getColor(); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int energy = getEnergy(stack);
        int pct = (int) ((energy * 100L) / weaponType.getCapacity());
        tooltip.add(Component.translatable("tooltip.futuretech.energy", energy, weaponType.getCapacity(), pct)
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable(isOvercharged(stack)
                ? "tooltip.futuretech.mode_overcharge" : "tooltip.futuretech.mode_standard")
                .withStyle(ChatFormatting.YELLOW));
    }
}
