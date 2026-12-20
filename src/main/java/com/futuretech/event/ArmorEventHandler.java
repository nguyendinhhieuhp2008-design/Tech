package com.futuretech.event;

import com.futuretech.FutureTech;
import com.futuretech.item.TechArmorItem;
import com.futuretech.item.TechArmorTier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = FutureTech.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ArmorEventHandler {
    private static final String TAG_JETPACK = "futuretech_jetpack";

    @Nullable
    private static TechArmorTier getActiveFullSetTier(Player player) {
        TechArmorTier setTier = null;
        for (ItemStack stack : player.getInventory().armor) {
            if (!(stack.getItem() instanceof TechArmorItem armor)) return null;
            if (armor.getEnergy(stack) <= 0) return null;
            if (setTier == null) setTier = armor.getTier();
            else if (setTier != armor.getTier()) return null;
        }
        return setTier;
    }

    private static boolean consumeSetEnergy(Player player, int totalCost) {
        int perPiece = Math.max(1, totalCost / 4);
        for (ItemStack stack : player.getInventory().armor) {
            if (stack.getItem() instanceof TechArmorItem armor) {
                if (!armor.consumeEnergy(stack, perPiece)) return false;
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (player.tickCount % 20 != 0) return;

        TechArmorTier tier = getActiveFullSetTier(player);
        boolean hadJetpack = player.getPersistentData().getBoolean(TAG_JETPACK);

        if (tier == null) {
            if (hadJetpack) {
                player.getPersistentData().putBoolean(TAG_JETPACK, false);
                if (!player.isCreative() && !player.isSpectator()) {
                    player.getAbilities().mayfly = false;
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
            }
            return;
        }

        int cost = tier.getFePerSecond() + (player.getAbilities().flying ? 20 : 0);
        if (!consumeSetEnergy(player, cost)) return;

        if (tier.hasJetpack()) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
            player.getPersistentData().putBoolean(TAG_JETPACK, true);
        }

        if (tier.hasNightVision()) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, false, false, false));
        }
        if (tier.getSpeedAmplifier() >= 0) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, tier.getSpeedAmplifier(), false, false, false));
        }
        if (tier.hasJumpBoost()) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 0, false, false, false));
        }
        if (tier.hasStrength()) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, false, false, false));
        }
        if (tier.hasRegen() && player.getHealth() < player.getMaxHealth()) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0, false, false, false));
        }

        if (tier.hasOreScanner() && player.tickCount % 40 == 0) {
            scanNearestOre(player);
        }
    }

    private static void scanNearestOre(Player player) {
        Level level = player.level();
        BlockPos origin = player.blockPosition();
        BlockPos nearest = null;
        BlockState nearestState = null;
        double bestDistSq = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int r = 8;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.is(Tags.Blocks.ORES)) {
                        double dSq = dx * dx + dy * dy + dz * dz;
                        if (dSq < bestDistSq) {
                            bestDistSq = dSq;
                            nearest = cursor.immutable();
                            nearestState = state;
                        }
                    }
                }
            }
        }

        if (nearest != null && nearestState != null) {
            int dist = (int) Math.round(Math.sqrt(bestDistSq));
            player.displayClientMessage(
                    Component.translatable("message.futuretech.ore_detected",
                                    nearestState.getBlock().getName(), dist, nearest.getX(), nearest.getY(), nearest.getZ())
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        TechArmorTier tier = getActiveFullSetTier(player);
        if (tier == null) return;

        if (tier.isFireImmune() && event.getSource().is(DamageTypeTags.IS_FIRE)) {
            if (consumeSetEnergy(player, 200)) {
                player.clearFire();
                event.setCanceled(true);
                return;
            }
        }
        if (tier.isFallImmune() && event.getSource().is(DamageTypeTags.IS_FALL)) {
            if (consumeSetEnergy(player, 300)) {
                event.setCanceled(true);
                return;
            }
        }
        if (tier.getShieldAbsorption() > 0.0f && event.getAmount() > 0.0f) {
            float absorbed = event.getAmount() * tier.getShieldAbsorption();
            int feCost = Math.max(100, Math.round(absorbed * 250));
            if (consumeSetEnergy(player, feCost)) {
                event.setAmount(event.getAmount() - absorbed);
            }
        }
    }
}
