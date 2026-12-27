package com.gravedad;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class CoheteItem extends Item {
    public CoheteItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) {
            boolean enTierra = level.dimension() == Level.OVERWORLD;
            Viajes.pedir(sp, enTierra ? "orbita" : "tierra");
            sp.getCooldowns().addCooldown(this, 100);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
