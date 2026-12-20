package com.futuretech.blockentity;

import com.futuretech.block.BatteryBlock;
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

public class BatteryBlockEntity extends BlockEntity {
    private final ModEnergyStorage energyStorage;
    private int tickCounter = 0;

    public BatteryBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof BatteryBlock b ? b.getTier() : EnergyTier.BASIC);
    }

    public BatteryBlockEntity(BlockPos pos, BlockState state, EnergyTier tier) {
        super(ModBlockEntities.BATTERY.get(), pos, state);
        this.energyStorage = new ModEnergyStorage(tier.getCapacity(), tier.getTransferRate(), tier.getTransferRate(), this::setChanged);
    }

    public ModEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BatteryBlockEntity be) {
        if (++be.tickCounter % 2 != 0) return;
        if (be.energyStorage.getEnergyStored() <= 0) return;

        for (Direction dir : Direction.values()) {
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(dir), dir.getOpposite());
            if (target != null && target.canReceive()) {
                int toSend = be.energyStorage.extractEnergy(be.energyStorage.getMaxEnergyStored(), true);
                int accepted = target.receiveEnergy(toSend, false);
                if (accepted > 0) {
                    be.energyStorage.extractEnergy(accepted, false);
                }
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
