package com.futuretech.block;

public enum MachineType {
    CRUSHER("crusher", 100_000, 1_000, 30, 100, false, false),
    ELECTRIC_FURNACE("electric_furnace", 100_000, 1_000, 25, 100, false, false),
    COMPRESSOR("compressor", 150_000, 1_500, 40, 120, false, false),
    BATTERY_CHARGER("battery_charger", 500_000, 5_000, 1_000, 100, false, true),
    TECH_WORKBENCH("tech_workbench", 250_000, 2_000, 60, 140, true, false),
    GEAR_CHARGER("gear_charger", 1_000_000, 10_000, 2_000, 100, false, true);

    private final String id;
    private final int capacity;
    private final int maxReceive;
    private final int fePerTick;
    private final int processTicks;
    private final boolean dualInput;
    private final boolean charger;

    MachineType(String id, int capacity, int maxReceive, int fePerTick,
                int processTicks, boolean dualInput, boolean charger) {
        this.id = id;
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.fePerTick = fePerTick;
        this.processTicks = processTicks;
        this.dualInput = dualInput;
        this.charger = charger;
    }

    public String getId() { return id; }
    public int getCapacity() { return capacity; }
    public int getMaxReceive() { return maxReceive; }
    public int getFePerTick() { return fePerTick; }
    public int getProcessTicks() { return processTicks; }
    public boolean isDualInput() { return dualInput; }
    public boolean isCharger() { return charger; }
}
