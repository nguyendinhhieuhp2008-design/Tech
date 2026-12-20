package com.futuretech.blockentity;

import com.futuretech.block.EnergyCableBlock;
import com.futuretech.block.EnergyTier;
import com.futuretech.energy.ModEnergyStorage;
import com.futuretech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class EnergyCableBlockEntity extends BlockEntity {
    private final ModEnergyStorage energyStorage;
    private int tickCounter = 0;

    public EnergyCableBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof EnergyCableBlock c ? c.getTier() : EnergyTier.COPPER_CABLE);
    }

    public EnergyCableBlockEntity(BlockPos pos, BlockState state, EnergyTier tier) {
        super(ModBlockEntities.CABLE.get(), pos, state);
        this.energyStorage = new ModEnergyStorage(tier.getCapacity(), tier.getTransferRate(), tier.getTransferRate(), this::setChanged);
    }

    public ModEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EnergyCableBlockEntity be) {
        if (++be.tickCounter % 2 != 0) return;
        int stored = be.energyStorage.getEnergyStored();
        if (stored <= 0) return;

        for (Direction dir : Direction.values()) {
            BlockPos targetPos = pos.relative(dir);
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, targetPos, dir.getOpposite());
            if (target == null || !target.canReceive()) continue;

            if (level.getBlockEntity(targetPos) instanceof EnergyCableBlockEntity otherCable) {
                int diff = (be.energyStorage.getEnergyStored() - otherCable.energyStorage.getEnergyStored()) / 2;
                if (diff <= 0) continue;
                int extracted = be.energyStorage.extractEnergy(diff, true);
                int accepted = target.receiveEnergy(extracted, false);
                if (accepted > 0) be.energyStorage.extractEnergy(accepted, false);
            } else {
                int extracted = be.energyStorage.extractEnergy(be.energyStorage.getEnergyStored(), true);
                int accepted = target.receiveEnergy(extracted, false);
                if (accepted > 0) be.energyStorage.extractEnergy(accepted, false);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergy(tag.getInt("Energy"));
    }
}
