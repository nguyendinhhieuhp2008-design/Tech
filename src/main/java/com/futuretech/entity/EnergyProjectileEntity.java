package com.futuretech.entity;

import com.futuretech.item.WeaponType;
import com.futuretech.registry.ModEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public class EnergyProjectileEntity extends ThrowableProjectile {
    private static final EntityDataAccessor<Integer> WEAPON_ORDINAL =
            SynchedEntityData.defineId(EnergyProjectileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> OVERCHARGED =
            SynchedEntityData.defineId(EnergyProjectileEntity.class, EntityDataSerializers.BOOLEAN);

    private int lifeTicks = 0;

    public EnergyProjectileEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public EnergyProjectileEntity(Level level, LivingEntity shooter, WeaponType weaponType, boolean overcharged) {
        super(ModEntities.ENERGY_PROJECTILE.get(), shooter, level);
        this.entityData.set(WEAPON_ORDINAL, weaponType.ordinal());
        this.entityData.set(OVERCHARGED, overcharged);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(WEAPON_ORDINAL, WeaponType.LASER_PISTOL.ordinal());
        builder.define(OVERCHARGED, false);
    }

    public WeaponType getWeaponType() {
        int idx = this.entityData.get(WEAPON_ORDINAL);
        WeaponType[] vals = WeaponType.values();
        return (idx >= 0 && idx < vals.length) ? vals[idx] : WeaponType.LASER_PISTOL;
    }

    public boolean isOvercharged() {
        return this.entityData.get(OVERCHARGED);
    }

    @Override
    protected double getDefaultGravity() {
        return getWeaponType().isLobbed() ? 0.04 : 0.0;
    }

    @Override
    public void tick() {
        super.tick();
        if (++lifeTicks > 60) {
            discard();
            return;
        }
        if (level().isClientSide()) {
            int c = getWeaponType().getColor();
            float r = ((c >> 16) & 0xFF) / 255.0f;
            float g = ((c >> 8) & 0xFF) / 255.0f;
            float b = (c & 0xFF) / 255.0f;
            float size = isOvercharged() ? 1.4f : 1.0f;
            level().addParticle(new DustParticleOptions(new Vector3f(r, g, b), size),
                    getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide()) return;

        Entity target = result.getEntity();
        WeaponType type = getWeaponType();
        float dmg = type.getBaseDamage() * (isOvercharged() ? 1.5f : 1.0f);

        if (type.getSpecial() == WeaponType.Special.ARMOR_PIERCE) {
            target.hurt(damageSources().indirectMagic(this, getOwner()), dmg);
        } else {
            target.hurt(damageSources().thrown(this, getOwner()), dmg);
        }

        if (target instanceof LivingEntity living) {
            applySpecialToTarget(living, type, dmg);
        }

        if (type.getSpecial() != WeaponType.Special.PIERCE) {
            triggerAreaEffect(type, result.getLocation(), dmg);
            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!level().isClientSide()) {
            WeaponType type = getWeaponType();
            float dmg = type.getBaseDamage() * (isOvercharged() ? 1.5f : 1.0f);
            triggerAreaEffect(type, result.getLocation(), dmg);
            discard();
        }
    }

    private void applySpecialToTarget(LivingEntity target, WeaponType type, float dmg) {
        switch (type.getSpecial()) {
            case FIRE -> target.igniteForSeconds(5);
            case FREEZE -> {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
                target.setTicksFrozen(target.getTicksRequiredToFreeze() + 80);
            }
            case CHAIN_LIGHTNING -> {
                List<LivingEntity> nearby = level().getEntitiesOfClass(LivingEntity.class,
                        new AABB(target.blockPosition()).inflate(6.0),
                        e -> e != target && e != getOwner() && e.isAlive());
                int chains = 0;
                for (LivingEntity next : nearby) {
                    if (chains++ >= 4) break;
                    next.hurt(damageSources().lightningBolt(), dmg * 0.65f);
                }
                level().playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT,
                        SoundSource.PLAYERS, 0.4f, 1.8f);
            }
            default -> {}
        }
    }

    private void triggerAreaEffect(WeaponType type, Vec3 pos, float dmg) {
        switch (type.getSpecial()) {
            case EXPLODE -> level().explode(this, pos.x, pos.y, pos.z,
                    isOvercharged() ? 3.0f : 2.0f, Level.ExplosionInteraction.NONE);
            case PLASMA_EXPLODE -> {
                level().explode(this, pos.x, pos.y, pos.z, 2.2f, Level.ExplosionInteraction.NONE);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class,
                        new AABB(pos.x - 4, pos.y - 4, pos.z - 4, pos.x + 4, pos.y + 4, pos.z + 4))) {
                    if (e != getOwner()) {
                        e.igniteForSeconds(6);
                        e.hurt(damageSources().onFire(), dmg * 0.5f);
                    }
                }
            }
            case EMP -> {
                level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE,
                        SoundSource.PLAYERS, 0.5f, 1.8f);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class,
                        new AABB(pos.x - 5, pos.y - 5, pos.z - 5, pos.x + 5, pos.y + 5, pos.z + 5))) {
                    if (e != getOwner()) {
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 2));
                        e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 2));
                        e.hurt(damageSources().indirectMagic(this, getOwner()), dmg);
                    }
                }
            }
            default -> {}
        }
    }
}
