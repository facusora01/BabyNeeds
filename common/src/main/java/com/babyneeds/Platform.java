package com.babyneeds;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.ServiceLoader;

/**
 * The few things the mod needs from the loader it runs on. Each loader module ships one
 * implementation, found through {@code META-INF/services}.
 */
public interface Platform {
    Platform INSTANCE = ServiceLoader.load(Platform.class, Platform.class.getClassLoader())
            .findFirst().orElseThrow(() -> new IllegalStateException("No BabyNeeds platform found"));

    /** A tag stored with the entity that survives saving, where the mod keeps its state. */
    CompoundTag persistentData(Entity entity);

    /** A builder for the mod's config file, in the loader's own config system. */
    ConfigBuilder configBuilder();

    void sendToTracking(Entity entity, StageSyncPayload payload);

    void sendToPlayer(ServerPlayer player, StageSyncPayload payload);
}
