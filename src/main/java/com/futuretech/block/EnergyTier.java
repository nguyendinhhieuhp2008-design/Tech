package com.futuretech.block;

public enum EnergyTier {
    BASIC(100_000, 1_000),
    ADVANCED(1_000_000, 10_000),
    QUANTUM(10_000_000, 100_000),

    COPPER_CABLE(2_000, 512),
    GOLD_CABLE(16_000, 4_096),
    QUANTUM_CABLE(256_000, 65_536);

    private final int capacity;
    private final int transferRate;

    EnergyTier(int capacity, int transferRate) {
        this.capacity = capacity;
        this.transferRate = transferRate;
    }

    public int getCapacity() { return capacity; }
    public int getTransferRate() { return transferRate; }
}
