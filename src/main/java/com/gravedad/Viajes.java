package com.gravedad;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

public class Viajes {
    private static final Map<ServerPlayer, String> PENDIENTES = new HashMap<>();

    public static void pedir(ServerPlayer p, String destino) { PENDIENTES.put(p, destino); }

    public static void tick(MinecraftServer server) {
        PENDIENTES.forEach((p, destino) -> viajar(server, p, destino));
        PENDIENTES.clear();
    }

    private static void viajar(MinecraftServer server, ServerPlayer p, String destino) {
        ServerLevel w;
        Vec3 pos;
        if (destino.equals("tierra")) {
            w = server.overworld();
            BlockPos s = w.getSharedSpawnPos();
            w.getChunk(s);
            pos = Vec3.atBottomCenterOf(w.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, s));
        } else {
            w = server.getLevel(ResourceKey.create(Registries.DIMENSION, Gravedad.id(destino)));
            if (w == null) return;
            if (destino.equals("orbita")) {
                crearLuna(w);
                pos = new Vec3(0.5, 101, 0.5);
            } else {
                w.getChunk(0, 0);
                for (BlockPos b : BlockPos.betweenClosed(-2, 64, -2, 6, 67, 2))
                    if (!w.getBlockState(b).is(Gravedad.GRIETA)) w.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
                w.setBlockAndUpdate(new BlockPos(4, 64, 0), Gravedad.GRIETA.defaultBlockState());
                pos = new Vec3(0.5, 64, 0.5);
            }
        }
        p.setPortalCooldown(100);
        p.resetFallDistance();
        p.changeDimension(new DimensionTransition(w, pos, Vec3.ZERO, p.getYRot(), p.getXRot(), DimensionTransition.DO_NOTHING));
    }

    // Isla lunar con crateres y la grieta a 9 bloques
    private static void crearLuna(ServerLevel w) {
        BlockPos grieta = new BlockPos(9, 101, 0);
        if (w.getBlockState(grieta).is(Gravedad.GRIETA)) return;
        for (int x = -14; x <= 14; x++)
            for (int z = -14; z <= 14; z++) {
                int d = x * x + z * z;
                if (d > 196) continue;
                int fondo = 100 - (int) Math.sqrt(196 - d) / 2;
                int techo = (x + 6) * (x + 6) + (z - 5) * (z - 5) < 12 ? 99 : 100;
                for (int y = fondo; y <= techo; y++)
                    w.setBlockAndUpdate(new BlockPos(x, y, z), Gravedad.ROCA_LUNAR.defaultBlockState());
            }
        w.setBlockAndUpdate(grieta, Gravedad.GRIETA.defaultBlockState());
    }
}
