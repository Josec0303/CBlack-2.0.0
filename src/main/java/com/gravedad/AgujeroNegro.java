package com.gravedad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class AgujeroNegro extends Entity {
    private static final int DURACION = 120;
    private int edad;

    public AgujeroNegro(EntityType<? extends AgujeroNegro> t, Level l) {
        super(t, l);
        noPhysics = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel w)) return;
        if (edad == 0) sonar(w, SoundEvents.PORTAL_TRIGGER, 0.6f);
        if (edad % 20 == 0) sonar(w, SoundEvents.BEACON_AMBIENT, 0.5f);
        // dos brazos de particulas en espiral hacia el centro
        for (int brazo = 0; brazo < 2; brazo++)
            for (int i = 0; i < 8; i++) {
                double r = 6 - i * 0.65, ang = edad * 0.3 + i * 0.5 + brazo * Math.PI;
                w.sendParticles(ParticleTypes.REVERSE_PORTAL, getX() + Math.cos(ang) * r, getY() + Math.cos(ang) * r * 0.3,
                        getZ() + Math.sin(ang) * r, 2, 0.05, 0.05, 0.05, 0);
            }
        for (Entity e : w.getEntities(this, getBoundingBox().inflate(10))) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            Vec3 d = position().subtract(e.position());
            e.setDeltaMovement(e.getDeltaMovement().scale(0.9).add(d.normalize().scale(0.18)));
            e.hurtMarked = true;
            if (d.length() < 1.5 && edad % 10 == 0) e.hurt(w.damageSources().magic(), 6);
        }
        // Absorbe bloques poco a poco (no toca bedrock, grietas ni cofres)
        if (edad % 2 == 0) {
            for (int i = 0; i < 12; i++) {
                BlockPos p = blockPosition().offset(random.nextInt(9) - 4, random.nextInt(9) - 4, random.nextInt(9) - 4);
                BlockState s = w.getBlockState(p);
                float dureza = s.getDestroySpeed(w, p);
                if (!s.isAir() && !s.hasBlockEntity() && dureza >= 0 && dureza < 20
                        && p.distSqr(blockPosition()) <= 16) w.destroyBlock(p, false);
            }
        }
        if (++edad >= DURACION) {
            w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            sonar(w, SoundEvents.WARDEN_SONIC_BOOM, 0.7f);
            discard();
        }
    }

    private void sonar(ServerLevel w, SoundEvent s, float tono) {
        w.playSound(null, getX(), getY(), getZ(), s, SoundSource.HOSTILE, 2, tono);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(CompoundTag t) { edad = t.getInt("edad"); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putInt("edad", edad); }
}
