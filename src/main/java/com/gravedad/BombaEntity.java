package com.gravedad;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class BombaEntity extends ThrowableItemProjectile {
    public BombaEntity(EntityType<? extends BombaEntity> t, Level l) { super(t, l); }

    @Override
    protected Item getDefaultItem() { return Gravedad.BOMBA; }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) {
            AgujeroNegro a = new AgujeroNegro(Gravedad.AGUJERO_TIPO, level());
            a.setPos(getX(), getY() + 1, getZ());
            level().addFreshEntity(a);
            discard();
        }
    }
}
