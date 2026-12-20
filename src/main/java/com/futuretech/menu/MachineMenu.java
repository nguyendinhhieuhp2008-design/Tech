package com.futuretech.menu;

import com.futuretech.block.MachineType;
import com.futuretech.blockentity.MachineBlockEntity;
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

public class MachineMenu extends AbstractContainerMenu {
    private final MachineBlockEntity blockEntity;
    private final ContainerData data;

    public MachineMenu(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(containerId, inv, getBlockEntity(inv, buf), new SimpleContainerData(8));
    }

    public MachineMenu(int containerId, Inventory inv, MachineBlockEntity be, ContainerData data) {
        super(ModMenuTypes.MACHINE_MENU.get(), containerId);
        this.blockEntity = be;
        this.data = data;

        int inputAY = be.getMachineType().isDualInput() ? 24 : 35;
        this.addSlot(new SlotItemHandler(be.getInventory(), MachineBlockEntity.SLOT_INPUT_A, 56, inputAY));

        this.addSlot(new SlotItemHandler(be.getInventory(), MachineBlockEntity.SLOT_INPUT_B, 56, 46) {
            @Override
            public boolean isActive() { return be.getMachineType().isDualInput(); }
            @Override
            public boolean mayPlace(ItemStack stack) { return be.getMachineType().isDualInput(); }
        });

        this.addSlot(new SlotItemHandler(be.getInventory(), MachineBlockEntity.SLOT_OUTPUT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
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

    private static MachineBlockEntity getBlockEntity(Inventory inv, RegistryFriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        BlockEntity be = inv.player.level().getBlockEntity(pos);
        if (be instanceof MachineBlockEntity m) return m;
        throw new IllegalStateException("MachineBlockEntity not found at " + pos);
    }

    public int getEnergyStored() { return (data.get(1) << 16) | (data.get(0) & 0xFFFF); }
    public int getMaxEnergyStored() { return (data.get(3) << 16) | (data.get(2) & 0xFFFF); }
    public int getEnergyPercent() {
        int max = getMaxEnergyStored();
        return max > 0 ? (int) ((getEnergyStored() * 100L) / max) : 0;
    }
    public int getProgress() { return data.get(4); }
    public int getMaxProgress() { return Math.max(1, data.get(5)); }
    public int getFePerTick() { return data.get(7); }

    public MachineType getMachineType() {
        int idx = data.get(6);
        MachineType[] values = MachineType.values();
        return (idx >= 0 && idx < values.length) ? values[idx] : blockEntity.getMachineType();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < 3) {
                if (!this.moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
            } else {
                int endInput = blockEntity.getMachineType().isDualInput() ? 2 : 1;
                if (!this.moveItemStackTo(stack, 0, endInput, false)) return ItemStack.EMPTY;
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
