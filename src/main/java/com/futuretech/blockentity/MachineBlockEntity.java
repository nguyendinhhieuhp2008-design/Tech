package com.futuretech.blockentity;

import com.futuretech.block.MachineBlock;
import com.futuretech.block.MachineType;
import com.futuretech.energy.ModEnergyStorage;
import com.futuretech.menu.MachineMenu;
import com.futuretech.registry.ModBlockEntities;
import com.futuretech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class MachineBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_INPUT_A = 0;
    public static final int SLOT_INPUT_B = 1;
    public static final int SLOT_OUTPUT = 2;

    private final MachineType type;
    private final ModEnergyStorage energyStorage;
    private final ItemStackHandler inventory;

    private int progress = 0;
    private int maxProgress;
    private int tickCounter = 0;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int energy = energyStorage.getEnergyStored();
            int max = energyStorage.getMaxEnergyStored();
            return switch (index) {
                case 0 -> energy & 0xFFFF;
                case 1 -> (energy >>> 16) & 0xFFFF;
                case 2 -> max & 0xFFFF;
                case 3 -> (max >>> 16) & 0xFFFF;
                case 4 -> progress;
                case 5 -> maxProgress;
                case 6 -> type.ordinal();
                case 7 -> type.getFePerTick();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() { return 8; }
    };

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof MachineBlock mb ? mb.getType() : MachineType.CRUSHER);
    }

    public MachineBlockEntity(BlockPos pos, BlockState state, MachineType type) {
        super(ModBlockEntities.MACHINE.get(), pos, state);
        this.type = type;
        this.maxProgress = type.getProcessTicks();
        this.energyStorage = new ModEnergyStorage(type.getCapacity(), type.getMaxReceive(), 0, this::setChanged);
        this.inventory = new ItemStackHandler(3) {
            @Override
            protected void onContentsChanged(int slot) { setChanged(); }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (slot == SLOT_OUTPUT) return false;
                if (slot == SLOT_INPUT_B) return type.isDualInput();
                if (type.isCharger()) return stack.getCapability(Capabilities.EnergyStorage.ITEM) != null;
                return true;
            }
        };
    }

    public MachineType getMachineType() { return type; }
    public ModEnergyStorage getEnergyStorage() { return energyStorage; }
    public ItemStackHandler getInventory() { return inventory; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity be) {
        if (be.tickCounter++ % 2 != 0) return;

        if (be.type.isCharger()) {
            be.tickCharger(level, pos);
        } else {
            be.tickProcessor(level);
        }
    }

    private void tickCharger(Level level, BlockPos pos) {
        ItemStack stack = inventory.getStackInSlot(SLOT_INPUT_A);
        if (!stack.isEmpty()) {
            IEnergyStorage itemEnergy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
            if (itemEnergy != null && itemEnergy.canReceive()) {
                int max = itemEnergy.getMaxEnergyStored();
                int cur = itemEnergy.getEnergyStored();
                this.maxProgress = 100;
                this.progress = max > 0 ? (int) ((cur * 100L) / max) : 0;

                if (cur < max && energyStorage.getEnergyStored() > 0) {
                    int rate = Math.min(type.getFePerTick() * 2, energyStorage.getEnergyStored());
                    int accepted = itemEnergy.receiveEnergy(rate, false);
                    if (accepted > 0) {
                        energyStorage.setEnergy(energyStorage.getEnergyStored() - accepted);
                        setChanged();
                    }
                }
                if (itemEnergy.getEnergyStored() >= max && inventory.getStackInSlot(SLOT_OUTPUT).isEmpty()) {
                    inventory.setStackInSlot(SLOT_OUTPUT, stack.copy());
                    inventory.setStackInSlot(SLOT_INPUT_A, ItemStack.EMPTY);
                    this.progress = 0;
                    setChanged();
                }
            }
        } else {
            this.progress = 0;
        }

        if (type == MachineType.GEAR_CHARGER && (tickCounter - 1) % 10 == 0 && energyStorage.getEnergyStored() > 0) {
            List<Player> players = level.getEntitiesOfClass(Player.class, new AABB(pos.above()));
            for (Player player : players) {
                for (ItemStack armor : player.getInventory().armor) {
                    chargeItemStack(armor, type.getFePerTick() * 5);
                }
                chargeItemStack(player.getMainHandItem(), type.getFePerTick() * 5);
                chargeItemStack(player.getOffhandItem(), type.getFePerTick() * 5);
            }
        }
    }

    private void chargeItemStack(ItemStack stack, int maxRate) {
        if (stack.isEmpty() || energyStorage.getEnergyStored() <= 0) return;
        IEnergyStorage itemEnergy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (itemEnergy != null && itemEnergy.canReceive() && itemEnergy.getEnergyStored() < itemEnergy.getMaxEnergyStored()) {
            int available = Math.min(maxRate, energyStorage.getEnergyStored());
            int accepted = itemEnergy.receiveEnergy(available, false);
            if (accepted > 0) {
                energyStorage.setEnergy(energyStorage.getEnergyStored() - accepted);
                setChanged();
            }
        }
    }

    private void tickProcessor(Level level) {
        ItemStack result = getRecipeResult(level);
        if (result.isEmpty() || !canInsertOutput(result)) {
            if (progress > 0) {
                progress = 0;
                setChanged();
            }
            return;
        }

        int cost = type.getFePerTick() * 2;
        if (energyStorage.getEnergyStored() < cost) return;

        energyStorage.setEnergy(energyStorage.getEnergyStored() - cost);
        progress += 2;
        if (progress >= maxProgress) {
            progress = 0;
            inventory.getStackInSlot(SLOT_INPUT_A).shrink(1);
            if (type.isDualInput()) {
                inventory.getStackInSlot(SLOT_INPUT_B).shrink(1);
            }
            ItemStack out = inventory.getStackInSlot(SLOT_OUTPUT);
            if (out.isEmpty()) {
                inventory.setStackInSlot(SLOT_OUTPUT, result.copy());
            } else {
                out.grow(result.getCount());
            }
        }
        setChanged();
    }

    private boolean canInsertOutput(ItemStack result) {
        ItemStack out = inventory.getStackInSlot(SLOT_OUTPUT);
        if (out.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(out, result)
                && out.getCount() + result.getCount() <= out.getMaxStackSize();
    }

    private ItemStack getRecipeResult(Level level) {
        ItemStack inA = inventory.getStackInSlot(SLOT_INPUT_A);
        if (inA.isEmpty()) return ItemStack.EMPTY;
        Item a = inA.getItem();

        return switch (type) {
            case CRUSHER -> {
                if (a == Items.RAW_IRON || a == Items.IRON_ORE || a == Items.DEEPSLATE_IRON_ORE)
                    yield new ItemStack(ModItems.IRON_DUST.get(), 2);
                if (a == Items.RAW_GOLD || a == Items.GOLD_ORE || a == Items.DEEPSLATE_GOLD_ORE)
                    yield new ItemStack(ModItems.GOLD_DUST.get(), 2);
                if (a == Items.RAW_COPPER || a == Items.COPPER_ORE || a == Items.DEEPSLATE_COPPER_ORE)
                    yield new ItemStack(ModItems.COPPER_DUST.get(), 2);
                if (a == Items.COBBLESTONE) yield new ItemStack(Items.SAND, 1);
                if (a == Items.GRAVEL) yield new ItemStack(Items.FLINT, 1);
                if (a == Items.BONE) yield new ItemStack(Items.BONE_MEAL, 5);
                yield ItemStack.EMPTY;
            }
            case ELECTRIC_FURNACE -> {
                Optional<RecipeHolder<SmeltingRecipe>> recipe =
                        level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(inA), level);
                yield recipe.map(r -> r.value().assemble(new SingleRecipeInput(inA), level.registryAccess()))
                        .orElse(ItemStack.EMPTY);
            }
            case COMPRESSOR -> {
                if (a == Items.IRON_INGOT) yield new ItemStack(ModItems.IRON_PLATE.get(), 1);
                if (a == Items.GOLD_INGOT) yield new ItemStack(ModItems.GOLD_PLATE.get(), 1);
                if (a == Items.COPPER_INGOT) yield new ItemStack(ModItems.COPPER_PLATE.get(), 1);
                if (a == Items.COAL_BLOCK) yield new ItemStack(Items.DIAMOND, 1);
                if (a == Items.SAND) yield new ItemStack(Items.SANDSTONE, 1);
                yield ItemStack.EMPTY;
            }
            case TECH_WORKBENCH -> {
                ItemStack inB = inventory.getStackInSlot(SLOT_INPUT_B);
                if (inB.isEmpty()) yield ItemStack.EMPTY;
                Item b = inB.getItem();
                if (matchesPair(a, b, ModItems.COPPER_PLATE.get(), Items.REDSTONE))
                    yield new ItemStack(ModItems.BASIC_CIRCUIT.get(), 1);
                if (matchesPair(a, b, ModItems.GOLD_PLATE.get(), Items.DIAMOND))
                    yield new ItemStack(ModItems.ADVANCED_CIRCUIT.get(), 1);
                if (matchesPair(a, b, ModItems.IRON_PLATE.get(), ModItems.BASIC_CIRCUIT.get()))
                    yield new ItemStack(ModItems.BASIC_BATTERY.get(), 1);
                yield ItemStack.EMPTY;
            }
            default -> ItemStack.EMPTY;
        };
    }

    private boolean matchesPair(Item a, Item b, Item first, Item second) {
        return (a == first && b == second) || (a == second && b == first);
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MachineMenu(containerId, playerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energyStorage.getEnergyStored());
        tag.putInt("Progress", progress);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergy(tag.getInt("Energy"));
        progress = tag.getInt("Progress");
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }
}
