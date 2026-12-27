package com.gravedad;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class GrietaBlock extends Block {
    public GrietaBlock(Properties p) { super(p); }

    @Override
    protected void entityInside(BlockState s, Level level, BlockPos pos, Entity e) {
        if (e instanceof ServerPlayer p && !p.isOnPortalCooldown()) {
            p.setPortalCooldown(100);
            Viajes.pedir(p, level.dimension().location().getPath().equals("abismo") ? "orbita" : "abismo");
        }
    }
}
