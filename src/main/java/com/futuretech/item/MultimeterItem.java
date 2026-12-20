package com.futuretech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class MultimeterItem extends Item {
    public MultimeterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide && ctx.getPlayer() != null) {
            IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, ctx.getClickedPos(), ctx.getClickedFace());
            if (storage != null) {
                int stored = storage.getEnergyStored();
                int max = storage.getMaxEnergyStored();
                int pct = max > 0 ? (int) ((stored * 100L) / max) : 0;
                String io = (storage.canReceive() ? "IN " : "") + (storage.canExtract() ? "OUT" : "");
                ctx.getPlayer().displayClientMessage(
                        Component.translatable("message.futuretech.multimeter", stored, max, pct, io.trim())
                                .withStyle(ChatFormatting.GREEN),
                        true
                );
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
