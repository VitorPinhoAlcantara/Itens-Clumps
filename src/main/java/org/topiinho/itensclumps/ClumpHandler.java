package org.topiinho.itensclumps;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@EventBusSubscriber(modid = ItensClumps.MODID)
public class ClumpHandler {

    private static final int LIFETIME = 6000;
    private static final int INFINITE_PICKUP_DELAY = 32767;
    private static final int INFINITE_LIFETIME = -32768;
    private static final int MERGE_INTERVAL = 20;
    private static final int MOVING_MERGE_INTERVAL = 2;
    private static final TagKey<Item> NO_CLUMP = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ItensClumps.MODID, "no_clump"));

    @SubscribeEvent
    public static void onItemJoinLevel(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.getLevel().isClientSide()) {
            return;
        }

        if (!(event.getEntity() instanceof ItemEntity entity) || entity.getClass() != ItemEntity.class || !canClump(entity)) {
            return;
        }

        List<ItemEntity> nearby = findNearby(entity);
        nearby.removeIf(other -> other.tickCount > 0 || other.pickupDelay != entity.pickupDelay);
        if (!nearby.isEmpty() && mergeInto(biggest(nearby), List.of(entity))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity entity) || entity.level().isClientSide()) {
            return;
        }

        if (entity instanceof ClumpItemEntity) {
            speedUpCreateFan(entity);
        }

        if (!isClumpable(entity) || !canClump(entity)) {
            return;
        }

        boolean moved = entity.getX() != entity.xo || entity.getY() != entity.yo || entity.getZ() != entity.zo;
        int interval = moved ? MOVING_MERGE_INTERVAL : MERGE_INTERVAL;
        if ((entity.tickCount + entity.getId()) % interval == 0) {
            mergeAround(entity);
        }
    }

    private static void mergeAround(ItemEntity entity) {
        List<ItemEntity> group = findNearby(entity);
        group.add(entity);
        mergeInto(biggest(group), group);
    }

    private static List<ItemEntity> findNearby(ItemEntity entity) {
        return entity.level().getEntitiesOfClass(
                ItemEntity.class,
                mergeArea(entity).minmax(new AABB(entity.blockPosition())),
                other -> other != entity && canMerge(entity, other) && canReach(entity, other));
    }

    private static ItemEntity biggest(List<ItemEntity> entities) {
        return Collections.max(entities, Comparator.comparingInt(entity -> entity.getItem().getCount()));
    }

    private static boolean mergeInto(ItemEntity target, List<ItemEntity> sources) {
        List<ItemEntity> absorbed = new ArrayList<>();
        long total = target.getItem().getCount();
        int age = target.age;
        int lifespan = target.lifespan;

        for (ItemEntity other : sources) {
            int count = other.getItem().getCount();
            if (other == target || total + count > Integer.MAX_VALUE || !canReach(target, other)) {
                continue;
            }

            total += count;
            age = Math.min(age, other.age);
            lifespan = Math.max(lifespan, other.lifespan);
            absorbed.add(other);
        }

        boolean needsClump = !(target instanceof ClumpItemEntity) && total > target.getItem().getMaxStackSize();
        if (absorbed.isEmpty() && !needsClump) {
            return false;
        }

        ItemEntity result = resize(target, (int) total);
        if (result == null) {
            return false;
        }

        result.age = age;
        result.lifespan = lifespan;
        absorbed.forEach(ItemEntity::discard);
        if (result != target) {
            target.discard();
        }
        return !absorbed.isEmpty();
    }

    private static AABB mergeArea(ItemEntity entity) {
        double radius = Config.MERGE_RADIUS.get();
        return entity.getBoundingBox().inflate(radius, radius - Config.VANILLA_RADIUS, radius);
    }

    private static boolean canReach(ItemEntity entity, ItemEntity other) {
        AABB vanillaArea = entity.getBoundingBox().inflate(Config.VANILLA_RADIUS, 0.0, Config.VANILLA_RADIUS);
        if (vanillaArea.intersects(other.getBoundingBox())) {
            return true;
        }

        if (!entity.blockPosition().equals(other.blockPosition()) && !mergeArea(entity).intersects(other.getBoundingBox())) {
            return false;
        }

        ClipContext ray = new ClipContext(
                entity.getBoundingBox().getCenter(),
                other.getBoundingBox().getCenter(),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                entity);
        return entity.level().clip(ray).getType() == HitResult.Type.MISS;
    }

    private static ItemEntity resize(ItemEntity target, int total) {
        ItemStack stack = target.getItem().copyWithCount(total);
        if (target instanceof ClumpItemEntity || total <= stack.getMaxStackSize()) {
            target.setItem(stack);
            return target;
        }

        ClumpItemEntity clump = new ClumpItemEntity(ModEntityTypes.CLUMP_ENTITY.get(), target.level());
        clump.setPos(target.position());
        clump.setDeltaMovement(target.getDeltaMovement());
        clump.setItem(stack);
        clump.setTarget(target.target);
        clump.pickupDelay = target.pickupDelay;
        return target.level().addFreshEntity(clump) ? clump : null;
    }

    private static boolean canMerge(ItemEntity entity, ItemEntity other) {
        return isClumpable(other)
                && canClump(other)
                && Objects.equals(entity.target, other.target)
                && ItemStack.isSameItemSameComponents(entity.getItem(), other.getItem());
    }

    private static boolean isClumpable(ItemEntity entity) {
        return entity.getClass() == ItemEntity.class || entity.getClass() == ClumpItemEntity.class;
    }

    private static boolean hasModData(ItemEntity entity) {
        return entity.persistentData != null && !entity.persistentData.isEmpty();
    }

    private static boolean canClump(ItemEntity entity) {
        return entity.isAlive()
                && entity.pickupDelay != INFINITE_PICKUP_DELAY
                && entity.age != INFINITE_LIFETIME
                && entity.age < LIFETIME
                && !entity.getItem().isDamaged()
                && !entity.getItem().is(NO_CLUMP)
                && !hasModData(entity);
    }

    private static void speedUpCreateFan(ItemEntity entity) {
        if (!hasModData(entity)) {
            return;
        }

        CompoundTag processing = entity.persistentData.getCompoundOrEmpty("CreateData").getCompoundOrEmpty("Processing");
        String type = processing.getStringOr("Type", "");
        if (type.isEmpty() || type.equals(processing.getStringOr("ClumpScaledType", ""))) {
            return;
        }

        int groups = (entity.getItem().getCount() - 1) / 16 + 1;
        int normalGroups = (entity.getItem().getMaxStackSize() - 1) / 16 + 1;
        if (groups > normalGroups && processing.getIntOr("Time", 0) > 0) {
            processing.putInt("Time", processing.getIntOr("Time", 0) / groups * normalGroups);
        }
        processing.putString("ClumpScaledType", type);
    }
}
