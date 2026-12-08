package com.babyneeds;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

/**
 * Since 1.21.2 a renderer draws from a snapshot of the entity, not the entity, and the snapshot has
 * no id to find this mod's state by. A mixin adds the entity to every snapshot as it is taken.
 */
public interface PosedState {

    Entity babyneeds$entity();

    void babyneeds$setEntity(Entity entity);

    /** The entity this snapshot was taken from, or null if it did not come from one. */
    static Entity entityOf(EntityRenderState state) {
        return ((PosedState) state).babyneeds$entity();
    }
}
