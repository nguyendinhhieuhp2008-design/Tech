package com.futuretech.item;

import com.futuretech.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TechMeleeWeaponItem extends Item {
    private final WeaponType weaponType;

    public TechMeleeWeaponItem(WeaponType weaponType, Properties properties) {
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

    private boolean consumeEnergy(ItemStack stack, int amount) {
        int cur = getEnergy(stack);
        if (cur < amount) return false;
        stack.set(ModDataComponents.ENERGY.get(), cur - amount);
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean over = isOvercharged(stack);
        int cost = weaponType.getFePerUse() * (over ? 2 : 1);
        if (consumeEnergy(stack, cost)) {
            float dmg = weaponType.getBaseDamage() * (over ? 1.5f : 1.0f);
            if (weaponType.getSpecial() == WeaponType.Special.ARMOR_PIERCE) {
                target.hurt(attacker.damageSources().magic(), dmg);
            } else {
                target.hurt(attacker.damageSources().mobAttack(attacker), dmg);
            }
            if (weaponType.getSpecial() == WeaponType.Special.FIRE) {
                target.igniteForSeconds(5);
            } else if (weaponType.getSpecial() == WeaponType.Special.SHOCKWAVE) {
                Vec3 push = target.position().subtract(attacker.position()).normalize().scale(1.5);
                target.push(push.x, 0.5, push.z);
            }
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                int nextMode = isOvercharged(stack) ? 0 : 1;
                stack.set(ModDataComponents.WEAPON_MODE.get(), nextMode);
                player.displayClientMessage(Component.translatable(
                        nextMode == 1 ? "message.futuretech.mode_overcharge" : "message.futuretech.mode_standard")
                        .withStyle(ChatFormatting.GOLD), true);
                return InteractionResultHolder.success(stack);
            }

            if (weaponType == WeaponType.SHOCK_GAUNTLET && !player.getCooldowns().isOnCooldown(this)) {
                int cost = weaponType.getFePerUse() * 2;
                if (consumeEnergy(stack, cost)) {
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                            new AABB(player.blockPosition()).inflate(4.5), ent -> ent != player)) {
                        e.hurt(player.damageSources().playerAttack(player), weaponType.getBaseDamage());
                        Vec3 push = e.position().subtract(player.position()).normalize().scale(1.8);
                        e.push(push.x, 0.6, push.z);
                    }
                    level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(),
                            SoundSource.PLAYERS, 0.6f, 1.6f);
                    player.getCooldowns().addCooldown(this, weaponType.getCooldownTicks());
                    return InteractionResultHolder.success(stack);
                } else {
                    player.displayClientMessage(Component.translatable("message.futuretech.no_energy")
                            .withStyle(ChatFormatting.RED), true);
                }
            }
        }
        return InteractionResultHolder.pass(stack);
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
