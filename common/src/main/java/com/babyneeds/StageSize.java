package com.babyneeds;

import net.minecraft.world.entity.Entity;

/**
 * Makes the hitbox grow with the animal. Vanilla only knows baby and adult; the four stages are
 * drawn at four sizes, and without this a calf drawn at sixty percent still had the full baby box
 * around it - clicks landed on air and the animal fit through gaps it looked too big for.
 *
 * Both sides have to agree on the box or the client predicts collisions the server does not have,
 * so each reads the stage from where it lives: persistent data on the server, the synced cache on
 * the client. Whenever the stage changes, the side that learns of it refreshes the dimensions.
 */
public final class StageSize {

    private StageSize() {
    }

    /** How much to scale this entity's box by; 1 for anything the mod does not resize. */
    public static float scaleOf(Entity entity) {
        if (!AnimalState.isSupported(entity) || Config.UNINSTALL_MODE.get()) return 1.0f;

        GrowthStage stage = entity.level().isClientSide()
                ? ClientStageCache.stageOf(entity.getId())
                // Asked from the constructor too, before there is any data to read.
                : AnimalState.isInitialized(entity) ? AnimalState.stage(entity) : null;
        return stage == null ? 1.0f : stage.renderScale();
    }
}
