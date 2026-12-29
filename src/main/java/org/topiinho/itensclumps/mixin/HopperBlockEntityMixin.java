package org.topiinho.itensclumps.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HopperBlockEntity.class)
public class HopperBlockEntityMixin {
    @Inject(method = "addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/entity/item/ItemEntity;)Z", at = @At("HEAD"), cancellable = true)
    private static void itensClumps$insertOneStack(Container container, ItemEntity entity, CallbackInfoReturnable<Boolean> cir) {
        ItemStack pile = entity.getItem();
        int max = pile.getMaxStackSize();
        if (pile.getCount() <= max) {
            return;
        }

        ItemStack leftover = HopperBlockEntity.addItem(null, container, pile.copyWithCount(max), null);
        int moved = max - leftover.getCount();
        if (moved > 0) {
            entity.setItem(pile.copyWithCount(pile.getCount() - moved));
        }
        cir.setReturnValue(leftover.isEmpty());
    }
}
