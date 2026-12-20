package com.futuretech.item;

public enum TechArmorTier {
    NANO("nano", 200_000, 2_000, 10, 0.0f, false, true, 0, true, false, false, false, false, false),
    PHOTON("photon", 500_000, 5_000, 20, 0.0f, true, true, 1, false, false, true, false, false, false),
    PLASMA("plasma", 1_000_000, 10_000, 30, 0.50f, false, false, -1, false, true, false, false, false, true),
    CYBERNETIC("cybernetic", 1_500_000, 15_000, 35, 0.25f, false, true, 1, false, false, false, false, true, false),
    QUANTUM("quantum", 2_500_000, 25_000, 50, 0.75f, true, true, 1, false, true, true, true, false, false),
    TITAN_EXO("titan_exo", 5_000_000, 50_000, 80, 0.90f, true, true, 2, true, true, true, true, true, true);

    private final String id;
    private final int capacity;
    private final int transferRate;
    private final int fePerSecond;
    private final float shieldAbsorption;
    private final boolean jetpack;
    private final boolean nightVision;
    private final int speedAmplifier;
    private final boolean jumpBoost;
    private final boolean fireImmune;
    private final boolean fallImmune;
    private final boolean regen;
    private final boolean oreScanner;
    private final boolean strength;

    TechArmorTier(String id, int capacity, int transferRate, int fePerSecond, float shieldAbsorption,
                  boolean jetpack, boolean nightVision, int speedAmplifier, boolean jumpBoost,
                  boolean fireImmune, boolean fallImmune, boolean regen, boolean oreScanner, boolean strength) {
        this.id = id;
        this.capacity = capacity;
        this.transferRate = transferRate;
        this.fePerSecond = fePerSecond;
        this.shieldAbsorption = shieldAbsorption;
        this.jetpack = jetpack;
        this.nightVision = nightVision;
        this.speedAmplifier = speedAmplifier;
        this.jumpBoost = jumpBoost;
        this.fireImmune = fireImmune;
        this.fallImmune = fallImmune;
        this.regen = regen;
        this.oreScanner = oreScanner;
        this.strength = strength;
    }

    public String getId() { return id; }
    public int getCapacity() { return capacity; }
    public int getTransferRate() { return transferRate; }
    public int getFePerSecond() { return fePerSecond; }
    public float getShieldAbsorption() { return shieldAbsorption; }
    public boolean hasJetpack() { return jetpack; }
    public boolean hasNightVision() { return nightVision; }
    public int getSpeedAmplifier() { return speedAmplifier; }
    public boolean hasJumpBoost() { return jumpBoost; }
    public boolean isFireImmune() { return fireImmune; }
    public boolean isFallImmune() { return fallImmune; }
    public boolean hasRegen() { return regen; }
    public boolean hasOreScanner() { return oreScanner; }
    public boolean hasStrength() { return strength; }
}
