package org.topiinho.itensclumps;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
    protected void addAdditionalSaveData(ValueOutput output) {
        ItemStack stack = getItem();
        int realCount = stack.getCount();
        stack.setCount(Math.min(realCount, 99));

        try {
            super.addAdditionalSaveData(output);
        } finally {
            stack.setCount(realCount);
        }

        output.putInt("ClumpCount", realCount);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getInt("ClumpCount").ifPresent(count -> setItem(getItem().copyWithCount(count)));
    }
}
