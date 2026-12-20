package com.futuretech.menu;

import com.futuretech.block.GeneratorType;
import com.futuretech.blockentity.GeneratorBlockEntity;
import com.futuretech.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

public class GeneratorMenu extends AbstractContainerMenu {
    private final GeneratorBlockEntity blockEntity;
    private final ContainerData data;

    public GeneratorMenu(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(containerId, inv, getBlockEntity(inv, buf), new SimpleContainerData(9));
    }

    public GeneratorMenu(int containerId, Inventory inv, GeneratorBlockEntity be, ContainerData data) {
        super(ModMenuTypes.GENERATOR_MENU.get(), containerId);
        this.blockEntity = be;
        this.data = data;

        this.addSlot(new SlotItemHandler(be.getInventory(), 0, 80, 35) {
            @Override
            public boolean isActive() { return be.getGeneratorType().usesFuelSlot(); }
            @Override
            public boolean mayPlace(ItemStack stack) { return be.getGeneratorType().usesFuelSlot() && super.mayPlace(stack); }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }

        this.addDataSlots(data);
    }

    private static GeneratorBlockEntity getBlockEntity(Inventory inv, RegistryFriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        BlockEntity be = inv.player.level().getBlockEntity(pos);
        if (be instanceof GeneratorBlockEntity gen) return gen;
        throw new IllegalStateException("GeneratorBlockEntity not found at " + pos);
    }

    public int getEnergyStored() { return (data.get(1) << 16) | (data.get(0) & 0xFFFF); }
    public int getMaxEnergyStored() { return (data.get(3) << 16) | (data.get(2) & 0xFFFF); }
    public int getEnergyPercent() {
        int max = getMaxEnergyStored();
        return max > 0 ? (int) ((getEnergyStored() * 100L) / max) : 0;
    }
    public int getBurnProgress() { return data.get(4); }
    public int getOutputPerTick() { return (data.get(6) << 16) | (data.get(5) & 0xFFFF); }
    public int getHeat() { return data.get(7); }
    public int getHeatPercent() { return getHeat() / 10; }

    public GeneratorType getGeneratorType() {
        int idx = data.get(8);
        GeneratorType[] values = GeneratorType.values();
        return (idx >= 0 && idx < values.length) ? values[idx] : blockEntity.getGeneratorType();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!blockEntity.getGeneratorType().usesFuelSlot()) return ItemStack.EMPTY;
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(stack, 1, 37, true)) return ItemStack.EMPTY;
            } else {
                if (blockEntity.canAcceptFuel(stack)) {
                    if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
                } else {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity.getLevel() == null) return false;
        return AbstractContainerMenu.stillValid(
                ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
                player,
                blockEntity.getBlockState().getBlock()
        );
    }
}
