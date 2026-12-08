package com.babyneeds;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public class ModMessages {
    public static final SimpleChannel INSTANCE = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(BabyNeeds.MODID, "messages"))
            .networkProtocolVersion(1)
            .simpleChannel();

    public static void register() {
        INSTANCE.messageBuilder(StageSyncPayload.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StageSyncPayload::toBytes)
                .decoder(StageSyncPayload::new)
                .consumerMainThread(ModMessages::handleStageSync)
                .add();
    }

    private static void handleStageSync(StageSyncPayload payload, CustomPayloadEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientStageCache.accept(payload));
        context.setPacketHandled(true);
    }

    /** Tells everyone who can see this animal what stage and pose it is in. */
    public static void syncToTracking(Entity animal) {
        if (animal.level().isClientSide()) return;
        INSTANCE.send(payloadFor(animal), PacketDistributor.TRACKING_ENTITY.with(animal));
    }

    /** Catches a player up when an animal enters their tracking range. */
    public static void syncToPlayer(Entity animal, ServerPlayer player) {
        INSTANCE.send(payloadFor(animal), PacketDistributor.PLAYER.with(player));
    }

    private static StageSyncPayload payloadFor(Entity animal) {
        return new StageSyncPayload(animal.getId(),
                AnimalState.stage(animal).index(),
                AnimalState.pose(animal).index(),
                AnimalState.muddiness(animal),
                AnimalState.poseStart(animal));
    }
}
