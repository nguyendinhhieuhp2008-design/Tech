package com.futuretech.item;

public enum WeaponType {
    LASER_SWORD("laser_sword", true, 100_000, 1_000, 200, 10.0f, 0, 0.0f, 0x00E5FF, Special.NONE),
    PLASMA_SWORD("plasma_sword", true, 250_000, 2_500, 400, 13.0f, 0, 0.0f, 0xFF6D00, Special.FIRE),
    VIBRO_BLADE("vibro_blade", true, 500_000, 5_000, 600, 16.0f, 0, 0.0f, 0xE040FB, Special.ARMOR_PIERCE),
    SHOCK_GAUNTLET("shock_gauntlet", true, 300_000, 3_000, 500, 11.0f, 20, 0.0f, 0xFFEA00, Special.SHOCKWAVE),

    LASER_PISTOL("laser_pistol", false, 100_000, 1_000, 300, 8.0f, 6, 2.4f, 0xFF1744, Special.NONE),
    PLASMA_GUN("plasma_gun", false, 250_000, 2_500, 800, 14.0f, 15, 2.0f, 0xFF9100, Special.FIRE),
    RAY_GUN("ray_gun", false, 300_000, 3_000, 600, 12.0f, 10, 2.8f, 0x00E676, Special.PIERCE),
    PULSE_RIFLE("pulse_rifle", false, 200_000, 2_000, 250, 7.0f, 4, 2.5f, 0x00B0FF, Special.NONE),
    RAILGUN("railgun", false, 1_000_000, 10_000, 2_500, 24.0f, 35, 3.8f, 0x651FFF, Special.ARMOR_PIERCE),
    QUANTUM_SNIPER("quantum_sniper", false, 2_000_000, 20_000, 4_000, 32.0f, 45, 4.2f, 0xD500F9, Special.ARMOR_PIERCE),
    FREEZE_GUN("freeze_gun", false, 250_000, 2_500, 500, 6.0f, 12, 2.0f, 0x80D8FF, Special.FREEZE),
    LIGHTNING_GUN("lightning_gun", false, 600_000, 6_000, 1_200, 10.0f, 20, 2.6f, 0xFFFF00, Special.CHAIN_LIGHTNING),
    SHOULDER_CANNON("shoulder_cannon", false, 2_500_000, 25_000, 5_000, 28.0f, 50, 2.2f, 0xFF3D00, Special.EXPLODE),
    EMP_GRENADE("emp_grenade", false, 300_000, 3_000, 1_000, 4.0f, 25, 1.3f, 0x18FFFF, Special.EMP),
    PLASMA_GRENADE("plasma_grenade", false, 400_000, 4_000, 1_500, 18.0f, 30, 1.3f, 0xFF6E40, Special.PLASMA_EXPLODE),
    ENERGY_BOW("energy_bow", false, 300_000, 3_000, 400, 16.0f, 12, 3.0f, 0x1DE9B6, Special.NONE);

    public enum Special {
        NONE, FIRE, ARMOR_PIERCE, SHOCKWAVE, PIERCE, FREEZE, CHAIN_LIGHTNING, EXPLODE, EMP, PLASMA_EXPLODE
    }

    private final String id;
    private final boolean melee;
    private final int capacity;
    private final int transferRate;
    private final int fePerUse;
    private final float baseDamage;
    private final int cooldownTicks;
    private final float projectileSpeed;
    private final int color;
    private final Special special;

    WeaponType(String id, boolean melee, int capacity, int transferRate, int fePerUse,
               float baseDamage, int cooldownTicks, float projectileSpeed, int color, Special special) {
        this.id = id;
        this.melee = melee;
        this.capacity = capacity;
        this.transferRate = transferRate;
        this.fePerUse = fePerUse;
        this.baseDamage = baseDamage;
        this.cooldownTicks = cooldownTicks;
        this.projectileSpeed = projectileSpeed;
        this.color = color;
        this.special = special;
    }

    public String getId() { return id; }
    public boolean isMelee() { return melee; }
    public int getCapacity() { return capacity; }
    public int getTransferRate() { return transferRate; }
    public int getFePerUse() { return fePerUse; }
    public float getBaseDamage() { return baseDamage; }
    public int getCooldownTicks() { return cooldownTicks; }
    public float getProjectileSpeed() { return projectileSpeed; }
    public int getColor() { return color; }
    public Special getSpecial() { return special; }
    public boolean isLobbed() { return this == EMP_GRENADE || this == PLASMA_GRENADE; }
}
