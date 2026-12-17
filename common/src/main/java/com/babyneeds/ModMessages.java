package com.babyneeds;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Keeps clients told of each animal's stage and pose. The loader carries the packet. */
public class ModMessages {

    /** Tells everyone who can see this animal what stage and pose it is in. */
    public static void syncToTracking(Entity animal) {
        if (animal.level().isClientSide()) return;
        Platform.INSTANCE.sendToTracking(animal, payloadFor(animal));
    }

    /** Catches a player up when an animal enters their tracking range. */
    public static void syncToPlayer(Entity animal, ServerPlayer player) {
        Platform.INSTANCE.sendToPlayer(player, payloadFor(animal));
    }

    private static StageSyncPayload payloadFor(Entity animal) {
        return new StageSyncPayload(animal.getId(),
                AnimalState.stage(animal).index(),
                AnimalState.pose(animal).index(),
                AnimalState.muddiness(animal),
                AnimalState.poseStart(animal));
    }
}
