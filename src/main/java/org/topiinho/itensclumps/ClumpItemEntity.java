package org.topiinho.itensclumps;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ClumpItemEntity extends ItemEntity {
    private int syncedCount;

    public ClumpItemEntity(EntityType<? extends ItemEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void setItem(ItemStack stack) {
        super.setItem(stack);
        syncedCount = stack.getCount();
    }

    @Override
    public void tick() {
        ItemStack stack = getItem();
        if (!level().isClientSide() && !stack.isEmpty() && stack.getCount() != syncedCount) {
            setItem(stack.copy());
        }

        super.tick();
    }

    @Override
    public void playerTouch(Player player) {
        int count = getItem().getCount();
        super.playerTouch(player);
        if (!level().isClientSide() && isAlive() && getItem().getCount() < count) {
            player.take(this, 0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        ItemStack stack = getItem();
        int realCount = stack.getCount();
        stack.setCount(Math.min(realCount, 99));

        try {
            super.addAdditionalSaveData(tag);
        } finally {
            stack.setCount(realCount);
        }

        tag.putInt("ClumpCount", realCount);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ClumpCount")) {
            setItem(getItem().copyWithCount(tag.getInt("ClumpCount")));
        }
    }
}
