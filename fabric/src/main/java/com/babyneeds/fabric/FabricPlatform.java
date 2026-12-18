package com.babyneeds.fabric;

import com.babyneeds.ConfigBuilder;
import com.babyneeds.Platform;
import com.babyneeds.StageSyncPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.function.Supplier;

public class FabricPlatform implements Platform {

    @Override
    public CompoundTag persistentData(Entity entity) {
        return ((DataHolder) entity).babyneeds$data();
    }

    @Override
    public void sendToTracking(Entity entity, StageSyncPayload payload) {
        StagePacket packet = new StagePacket(payload);
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            send(player, packet);
        }
    }

    @Override
    public void sendToPlayer(ServerPlayer player, StageSyncPayload payload) {
        send(player, new StagePacket(payload));
    }

    /** A player without the mod has no use for it, and would be kicked for an unknown packet. */
    private static void send(ServerPlayer player, StagePacket packet) {
        if (ServerPlayNetworking.canSend(player, StagePacket.TYPE)) {
            ServerPlayNetworking.send(player, packet);
        }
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
