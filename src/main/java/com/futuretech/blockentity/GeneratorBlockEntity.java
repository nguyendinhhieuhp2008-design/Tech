package com.futuretech.blockentity;

import com.futuretech.block.GeneratorBlock;
import com.futuretech.block.GeneratorType;
import com.futuretech.energy.ModEnergyStorage;
import com.futuretech.menu.GeneratorMenu;
import com.futuretech.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GeneratorBlockEntity extends BlockEntity implements MenuProvider {
    private final GeneratorType type;
    private final ModEnergyStorage energyStorage;
    private final ItemStackHandler inventory;

    private int burnTime = 0;
    private int maxBurnTime = 0;
    private int heat = 0;
    private int currentOutput = 0;
    private int cachedEnvOutput = 0;
    private int cachedCooling = 0;
    private int burstDisplayTicks = 0;
    private int kineticCooldown = 0;
    private int recentKineticFE = 0;
    private int tickCounter = 0;
    private boolean warnedOverheat = false;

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
                case 4 -> maxBurnTime > 0 ? Math.min(1000, (burnTime * 1000) / maxBurnTime) : 0;
                case 5 -> currentOutput & 0xFFFF;
                case 6 -> (currentOutput >>> 16) & 0xFFFF;
                case 7 -> heat;
                case 8 -> type.ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() { return 9; }
    };

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof GeneratorBlock gb ? gb.getType() : GeneratorType.FUEL);
    }

    public GeneratorBlockEntity(BlockPos pos, BlockState state, GeneratorType type) {
        super(ModBlockEntities.GENERATOR.get(), pos, state);
        this.type = type;
        this.energyStorage = new ModEnergyStorage(type.getCapacity(), 0, type.getMaxExtract(), this::setChanged);
        this.inventory = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) { setChanged(); }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return type.usesFuelSlot() && canAcceptFuel(stack);
            }
        };
    }

    public GeneratorType getGeneratorType() { return type; }
    public ModEnergyStorage getEnergyStorage() { return energyStorage; }
    public ItemStackHandler getInventory() { return inventory; }

    public boolean canAcceptFuel(ItemStack stack) {
        return getBurnTicksFor(stack) > 0;
    }

    private int getBurnTicksFor(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Item item = stack.getItem();
        return switch (type) {
            case FUEL -> stack.getBurnTime(RecipeType.SMELTING);
            case BIO -> {
                FoodProperties food = stack.get(DataComponents.FOOD);
                if (food != null) yield Math.max(100, food.nutrition() * 80);
                if (ComposterBlock.COMPOSTABLES.containsKey(item)) {
                    yield Math.max(60, Math.round(ComposterBlock.COMPOSTABLES.getFloat(item) * 300));
                }
                yield 0;
            }
            case REDSTONE -> {
                if (item == Items.REDSTONE) yield 200;
                if (item == Items.REDSTONE_BLOCK) yield 1800;
                yield 0;
            }
            case FUSION -> {
                if (item == Items.ENDER_EYE) yield 200;
                if (item == Items.ECHO_SHARD) yield 400;
                if (item == Items.END_CRYSTAL) yield 1200;
                if (item == Items.HEART_OF_THE_SEA) yield 2000;
                yield 0;
            }
            case VOID -> {
                if (item == Items.ECHO_SHARD) yield 600;
                if (item == Items.DRAGON_BREATH) yield 800;
                if (item == Items.NETHERITE_INGOT) yield 1000;
                if (item == Items.END_CRYSTAL) yield 1500;
                if (item == Items.NETHER_STAR) yield 6000;
                yield 0;
            }
            default -> 0;
        };
    }

    private int generateEnergy(int amount) {
        if (amount <= 0) return 0;
        int current = energyStorage.getEnergyStored();
        int max = energyStorage.getMaxEnergyStored();
        int toAdd = Math.min(amount, max - current);
        if (toAdd > 0) energyStorage.setEnergy(current + toAdd);
        return toAdd;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GeneratorBlockEntity be) {
        if (be.tickCounter++ % 2 != 0) return;
        boolean doEnvCheck = ((be.tickCounter - 1) % 20 == 0);

        if (be.kineticCooldown > 0) be.kineticCooldown = Math.max(0, be.kineticCooldown - 2);
        if (be.burstDisplayTicks > 0) be.burstDisplayTicks = Math.max(0, be.burstDisplayTicks - 2);

        switch (be.type) {
            case FUEL, BIO, REDSTONE, VOID -> be.tickFuelGenerator();
            case FUSION -> be.tickFusionReactor(level, pos, doEnvCheck);
            case BASIC_SOLAR, ADVANCED_SOLAR, QUANTUM_SOLAR -> be.tickSolarPanel(level, pos, doEnvCheck);
            case WIND -> be.tickWindTurbine(level, pos, doEnvCheck);
            case HYDRO -> be.tickHydroGenerator(level, pos, doEnvCheck);
            case GEOTHERMAL -> be.tickGeothermalGenerator(level, pos, doEnvCheck);
            case LIGHTNING -> be.tickLightningPassive(level, pos, doEnvCheck);
            case KINETIC -> be.tickKineticNearby(level, pos);
        }

        be.pushEnergyToNeighbors(level, pos);
    }

    private void tickFuelGenerator() {
        boolean hasSpace = energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored();
        if (burnTime <= 0 && hasSpace) consumeNextFuel();
        if (burnTime > 0 && hasSpace) {
            burnTime = Math.max(0, burnTime - 2);
            generateEnergy(type.getBaseOutputPerTick() * 2);
            currentOutput = type.getBaseOutputPerTick();
            setChanged();
        } else {
            currentOutput = 0;
        }
    }

    private void tickFusionReactor(Level level, BlockPos pos, boolean doEnvCheck) {
        if (doEnvCheck) {
            int cooling = 0;
            for (Direction dir : Direction.values()) {
                BlockPos np = pos.relative(dir);
                BlockState ns = level.getBlockState(np);
                if (ns.is(Blocks.BLUE_ICE)) cooling += 5;
                else if (ns.is(Blocks.PACKED_ICE)) cooling += 3;
                else if (ns.is(Blocks.ICE)) cooling += 2;
                else if (level.getFluidState(np).is(FluidTags.WATER)) cooling += 1;
            }
            cachedCooling = cooling;
        }

        boolean hasSpace = energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored();
        if (burnTime <= 0 && hasSpace) consumeNextFuel();

        if (burnTime > 0 && hasSpace) {
            burnTime = Math.max(0, burnTime - 2);
            generateEnergy(type.getBaseOutputPerTick() * 2);
            currentOutput = type.getBaseOutputPerTick();

            int heatDelta = 3 - cachedCooling;
            heat = Mth.clamp(heat + heatDelta, 0, 1000);
            setChanged();

            if (heat >= 800 && !warnedOverheat) {
                warnedOverheat = true;
                for (Player p : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(10))) {
                    p.displayClientMessage(
                            Component.translatable("message.futuretech.fusion_overheat").withStyle(ChatFormatting.RED),
                            true
                    );
                }
            }
            if (heat >= 1000) {
                heat = 0;
                burnTime = 0;
                maxBurnTime = 0;
                warnedOverheat = false;
                setChanged();
                level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        2.5F, Level.ExplosionInteraction.BLOCK);
            }
        } else {
            currentOutput = 0;
            if (heat > 0) {
                heat = Math.max(0, heat - (2 + cachedCooling));
                setChanged();
            }
            if (heat < 600) warnedOverheat = false;
        }
    }

    private void consumeNextFuel() {
        ItemStack stack = inventory.getStackInSlot(0);
        int ticks = getBurnTicksFor(stack);
        if (ticks > 0) {
            ItemStack remainder = stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
            stack.shrink(1);
            if (stack.isEmpty() && !remainder.isEmpty()) {
                inventory.setStackInSlot(0, remainder);
            }
            burnTime = ticks;
            maxBurnTime = ticks;
            setChanged();
        }
    }

    private void tickSolarPanel(Level level, BlockPos pos, boolean doEnvCheck) {
        if (doEnvCheck) {
            boolean active = level.dimensionType().hasSkyLight()
                    && level.isDay()
                    && !level.isRaining()
                    && !level.isThundering()
                    && level.canSeeSky(pos.above());
            cachedEnvOutput = active ? type.getBaseOutputPerTick() : 0;
        }
        applyEnvOutput();
    }

    private void tickWindTurbine(Level level, BlockPos pos, boolean doEnvCheck) {
        if (doEnvCheck) {
            boolean unobstructed = level.getBlockState(pos.above()).isAir();
            if (!unobstructed) {
                cachedEnvOutput = 0;
            } else {
                double heightFactor = Mth.clamp((pos.getY() - 32) / 160.0, 0.15, 2.5);
                double weather = level.isThundering() ? 1.5 : (level.isRaining() ? 1.25 : 1.0);
                cachedEnvOutput = (int) Math.round(type.getBaseOutputPerTick() * heightFactor * weather);
            }
        }
        applyEnvOutput();
    }

    private void tickHydroGenerator(Level level, BlockPos pos, boolean doEnvCheck) {
        if (doEnvCheck) {
            int out = 0;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                FluidState fs = level.getFluidState(pos.relative(dir));
                if (fs.is(FluidTags.WATER) && !fs.isSource()) {
                    out += type.getBaseOutputPerTick();
                }
            }
            cachedEnvOutput = out;
        }
        applyEnvOutput();
    }

    private void tickGeothermalGenerator(Level level, BlockPos pos, boolean doEnvCheck) {
        if (doEnvCheck) {
            FluidState below = level.getFluidState(pos.below());
            int out = 0;
            if (below.is(FluidTags.LAVA)) {
                out = below.isSource() ? type.getBaseOutputPerTick() : (type.getBaseOutputPerTick() / 2);
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    if (level.getFluidState(pos.relative(dir)).is(FluidTags.LAVA)) {
                        out += 20;
                    }
                }
            }
            cachedEnvOutput = out;
        }
        applyEnvOutput();
    }

    private void tickLightningPassive(Level level, BlockPos pos, boolean doEnvCheck) {
        if (doEnvCheck) {
            boolean storm = level.isThundering() && level.canSeeSky(pos.above());
            cachedEnvOutput = storm ? type.getBaseOutputPerTick() : 0;
        }
        if (burstDisplayTicks > 0) {
            if (cachedEnvOutput > 0) generateEnergy(cachedEnvOutput * 2);
        } else {
            applyEnvOutput();
        }
    }

    private void tickKineticNearby(Level level, BlockPos pos) {
        if ((tickCounter - 1) % 10 == 0) {
            List<Player> players = level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(2.5, 1.5, 2.5));
            for (Player p : players) {
                double dx = p.getX() - p.xo;
                double dz = p.getZ() - p.zo;
                double dy = p.getY() - p.yo;
                if (p.isSprinting() || Math.abs(dy) > 0.08) {
                    addKineticBurst(200);
                    break;
                } else if (dx * dx + dz * dz > 0.002) {
                    addKineticBurst(80);
                    break;
                }
            }
        }
        if (recentKineticFE > 0) {
            currentOutput = recentKineticFE;
            recentKineticFE = 0;
        } else {
            currentOutput = 0;
        }
    }

    private void applyEnvOutput() {
        if (cachedEnvOutput > 0 && energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored()) {
            generateEnergy(cachedEnvOutput * 2);
            currentOutput = cachedEnvOutput;
        } else {
            currentOutput = 0;
        }
    }

    private void addKineticBurst(int fe) {
        int added = generateEnergy(fe);
        if (added > 0) recentKineticFE += added;
    }

    public void onPlayerStep(Player player) {
        if (kineticCooldown > 0) return;
        double hSpeed = player.getDeltaMovement().horizontalDistanceSqr();
        if (player.isSprinting() || hSpeed > 0.002) {
            kineticCooldown = 6;
            addKineticBurst(player.isSprinting() ? 150 : 60);
        }
    }

    public void onPlayerJump(Player player) {
        if (kineticCooldown > 0) return;
        kineticCooldown = 8;
        addKineticBurst(250);
    }

    public void onManualCrank(Player player) {
        if (kineticCooldown > 0) return;
        kineticCooldown = 6;
        int added = generateEnergy(150);
        recentKineticFE += added;
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.35F, 1.2F);
        }
        player.displayClientMessage(
                Component.translatable("message.futuretech.kinetic_crank", added).withStyle(ChatFormatting.YELLOW),
                true
        );
    }

    public void onLightningStrike(boolean hasRod) {
        int burst = hasRod ? 500_000 : 250_000;
        int added = generateEnergy(burst);
        currentOutput = burst / 20;
        burstDisplayTicks = 20;
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.6F, 1.5F);
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(12))) {
                p.displayClientMessage(
                        Component.translatable("message.futuretech.lightning_strike", added).withStyle(ChatFormatting.AQUA),
                        true
                );
            }
        }
    }

    private void pushEnergyToNeighbors(Level level, BlockPos pos) {
        if (energyStorage.getEnergyStored() <= 0) return;
        for (Direction dir : Direction.values()) {
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(dir), dir.getOpposite());
            if (target != null && target.canReceive()) {
                int toSend = energyStorage.extractEnergy(type.getMaxExtract(), true);
                int accepted = target.receiveEnergy(toSend, false);
                if (accepted > 0) energyStorage.extractEnergy(accepted, false);
            }
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        ItemStack stack = inventory.getStackInSlot(0);
        if (!stack.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            inventory.setStackInSlot(0, ItemStack.EMPTY);
        }
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new GeneratorMenu(containerId, playerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energyStorage.getEnergyStored());
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
        tag.putInt("Heat", heat);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergy(tag.getInt("Energy"));
        burnTime = tag.getInt("BurnTime");
        maxBurnTime = tag.getInt("MaxBurnTime");
        heat = tag.getInt("Heat");
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }
}
