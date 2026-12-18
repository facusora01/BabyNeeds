package com.babyneeds.forge;

import com.babyneeds.ConfigBuilder;
import com.babyneeds.Platform;
import com.babyneeds.StageSyncPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class ForgePlatform implements Platform {

    @Override
    public CompoundTag persistentData(Entity entity) {
        return entity.getPersistentData();
    }

    @Override
    public void sendToTracking(Entity entity, StageSyncPayload payload) {
        ForgeNetwork.INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), payload);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, StageSyncPayload payload) {
        ForgeNetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    @Override
    public FoodProperties foodProperties(ItemStack stack, LivingEntity eater) {
        return stack.getFoodProperties(eater);
    }

    @Override
    public ConfigBuilder configBuilder() {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        return new ConfigBuilder() {
            @Override
            public ConfigBuilder comment(String... lines) {
                builder.comment(lines);
                return this;
            }

            @Override
            public Supplier<Double> defineInRange(String path, double defaultValue, double min, double max) {
                return builder.defineInRange(path, defaultValue, min, max);
            }

            @Override
            public Supplier<Integer> defineInRange(String path, int defaultValue, int min, int max) {
                return builder.defineInRange(path, defaultValue, min, max);
            }

            @Override
            public Value<Boolean> define(String path, boolean defaultValue) {
                ForgeConfigSpec.BooleanValue value = builder.define(path, defaultValue);
                return new Value<>() {
                    @Override
                    public Boolean get() {
                        return value.get();
                    }

                    @Override
                    public void set(Boolean newValue) {
                        value.set(newValue);
                    }
                };
            }

            @Override
            public Object build() {
                return builder.build();
            }
        };
    }
}
