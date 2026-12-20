package com.futuretech.energy;

import com.futuretech.registry.ModDataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class ItemEnergyStorage implements IEnergyStorage {
    private final ItemStack stack;
    private final int capacity;
    private final int maxTransfer;

    public ItemEnergyStorage(ItemStack stack, int capacity, int maxTransfer) {
        this.stack = stack;
        this.capacity = capacity;
        this.maxTransfer = maxTransfer;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        if (!canReceive() || toReceive <= 0) return 0;
        int current = getEnergyStored();
        int received = Math.min(capacity - current, Math.min(maxTransfer, toReceive));
        if (!simulate && received > 0) {
            stack.set(ModDataComponents.ENERGY.get(), current + received);
        }
        return received;
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        if (!canExtract() || toExtract <= 0) return 0;
        int current = getEnergyStored();
        int extracted = Math.min(current, Math.min(maxTransfer, toExtract));
        if (!simulate && extracted > 0) {
            stack.set(ModDataComponents.ENERGY.get(), current - extracted);
        }
        return extracted;
    }

    @Override
    public int getEnergyStored() {
        return stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
    }

    @Override
    public int getMaxEnergyStored() {
        return capacity;
    }

    @Override
    public boolean canExtract() {
        return maxTransfer > 0;
    }

    @Override
    public boolean canReceive() {
        return maxTransfer > 0;
    }
}
