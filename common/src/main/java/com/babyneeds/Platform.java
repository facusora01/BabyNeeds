package com.babyneeds;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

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

    /** What the food is worth. Forge and NeoForge let an item answer per stack and per eater. */
    @Nullable
    default FoodProperties foodProperties(ItemStack stack, LivingEntity eater) {
        return stack.getItem().getFoodProperties();
    }
}
