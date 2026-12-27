package com.gravedad;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CanonItem extends Item {
    public CanonItem(Properties p) { super(p); }

    // Clic derecho: empuja. Agachado + clic derecho: atrae.
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (level instanceof ServerLevel w) {
            Vec3 ojo = player.getEyePosition(), mira = player.getLookAngle();
            boolean atraer = player.isShiftKeyDown();
            for (Entity e : w.getEntities(player, player.getBoundingBox().inflate(16))) {
                Vec3 d = e.getBoundingBox().getCenter().subtract(ojo);
                if (d.length() > 16 || d.normalize().dot(mira) < 0.85 || !player.hasLineOfSight(e)) continue;
                e.setDeltaMovement(mira.scale(atraer ? -1.4 : 2.2).add(0, 0.3, 0));
                e.hurtMarked = true;
            }
            for (int i = 1; i <= 16; i++) {
                Vec3 p = ojo.add(mira.scale(i));
                w.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y, p.z, 4, 0.1, 0.1, 0.1, 0.01);
            }
            player.getCooldowns().addCooldown(this, 20);
            s.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
}
