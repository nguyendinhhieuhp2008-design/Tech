package com.futuretech.block;

public enum GeneratorType {
    FUEL("fuel_generator", 100_000, 1_000, 40, true, false, false),
    BASIC_SOLAR("basic_solar_panel", 50_000, 500, 20, false, false, true),
    ADVANCED_SOLAR("advanced_solar_panel", 250_000, 2_000, 120, false, false, true),
    QUANTUM_SOLAR("quantum_solar_panel", 1_000_000, 10_000, 600, false, false, true),
    WIND("wind_turbine", 200_000, 2_000, 60, false, false, false),
    HYDRO("hydro_generator", 200_000, 2_000, 50, false, false, false),
    GEOTHERMAL("geothermal_generator", 250_000, 2_000, 120, false, false, false),
    FUSION("fusion_reactor", 5_000_000, 50_000, 2_500, true, true, false),
    BIO("bio_generator", 80_000, 1_000, 35, true, false, false),
    REDSTONE("redstone_generator", 300_000, 3_000, 150, true, false, false),
    LIGHTNING("lightning_generator", 2_000_000, 20_000, 10, false, false, false),
    KINETIC("kinetic_generator", 50_000, 1_000, 0, false, false, false),
    VOID("void_reactor", 50_000_000, 500_000, 10_000, true, false, false);

    private final String id;
    private final int capacity;
    private final int maxExtract;
    private final int baseOutputPerTick;
    private final boolean usesFuelSlot;
    private final boolean hasHeat;
    private final boolean solar;

    GeneratorType(String id, int capacity, int maxExtract, int baseOutputPerTick,
                  boolean usesFuelSlot, boolean hasHeat, boolean solar) {
        this.id = id;
        this.capacity = capacity;
        this.maxExtract = maxExtract;
        this.baseOutputPerTick = baseOutputPerTick;
        this.usesFuelSlot = usesFuelSlot;
        this.hasHeat = hasHeat;
        this.solar = solar;
    }

    public String getId() { return id; }
    public int getCapacity() { return capacity; }
    public int getMaxExtract() { return maxExtract; }
    public int getBaseOutputPerTick() { return baseOutputPerTick; }
    public boolean usesFuelSlot() { return usesFuelSlot; }
    public boolean hasHeat() { return hasHeat; }
    public boolean isSolar() { return solar; }
}
