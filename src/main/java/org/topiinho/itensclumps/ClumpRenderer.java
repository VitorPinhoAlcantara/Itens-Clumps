package org.topiinho.itensclumps;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ClumpRenderer extends ItemEntityRenderer {
    private static final double LABEL_DISTANCE = 12.0;

    public ClumpRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected boolean shouldShowName(ItemEntity entity, double distanceToCameraSq) {
        return distanceToCameraSq <= LABEL_DISTANCE * LABEL_DISTANCE && isVisible(entity);
    }

    @Override
    protected Component getNameTag(ItemEntity entity) {
        return Component.literal("x" + entity.getItem().getCount());
    }

    private boolean isVisible(ItemEntity entity) {
        Vec3 camera = entityRenderDispatcher.camera.position();
        Vec3 pile = entity.getBoundingBox().getCenter();
        ClipContext ray = new ClipContext(camera, pile, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity);
        return entity.level().clip(ray).getType() == HitResult.Type.MISS;
    }
}
