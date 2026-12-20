package com.futuretech.event;

import com.futuretech.FutureTech;
import com.futuretech.block.GeneratorType;
import com.futuretech.blockentity.GeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = FutureTech.MODID, bus = EventBusSubscriber.Bus.GAME)
public class LightningEventHandler {
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide() || !(event.getEntity() instanceof LightningBolt bolt)) return;

        BlockPos boltPos = bolt.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -3; dy <= 0; dy++) {
                    cursor.set(boltPos.getX() + dx, boltPos.getY() + dy, boltPos.getZ() + dz);
                    if (level.getBlockEntity(cursor) instanceof GeneratorBlockEntity be
                            && be.getGeneratorType() == GeneratorType.LIGHTNING) {
                        boolean hasRod = level.getBlockState(cursor.above()).is(Blocks.LIGHTNING_ROD);
                        be.onLightningStrike(hasRod);
                    }
                }
            }
        }
    }
}
