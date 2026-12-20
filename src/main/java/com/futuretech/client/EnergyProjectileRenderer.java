package com.futuretech.client;

import com.futuretech.FutureTech;
import com.futuretech.entity.EnergyProjectileEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class EnergyProjectileRenderer extends EntityRenderer<EnergyProjectileEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(FutureTech.MODID, "textures/entity/energy_projectile.png");

    public EnergyProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EnergyProjectileEntity entity) {
        return TEXTURE;
    }
}
