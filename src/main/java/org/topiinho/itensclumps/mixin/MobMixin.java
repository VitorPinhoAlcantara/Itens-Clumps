package org.topiinho.itensclumps.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public class MobMixin {
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V"))
    private void itensClumps$pickUpOneStack(Mob mob, ServerLevel level, ItemEntity entity, Operation<Void> original) {
        if (entity.tickCount == 0) {
            return;
        }

        ItemStack pile = entity.getItem();
        int max = pile.getMaxStackSize();
        if (pile.getCount() <= max) {
            original.call(mob, level, entity);
            return;
        }

        ItemEntity piece = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), pile.copyWithCount(max));
        piece.setTarget(entity.getTarget());
        original.call(mob, level, piece);
        int moved = max - (piece.isRemoved() ? 0 : piece.getItem().getCount());
        if (moved > 0) {
            entity.setItem(pile.copyWithCount(pile.getCount() - moved));
        }
    }
}
