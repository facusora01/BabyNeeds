package com.babyneeds.forge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.ClientStageCache;
import com.babyneeds.StageSyncPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

public class ForgeNetwork {
    public static final SimpleChannel INSTANCE = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(BabyNeeds.MODID, "messages"))
            .networkProtocolVersion(1)
            .simpleChannel();

    public static void register() {
        INSTANCE.messageBuilder(StageSyncPayload.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StageSyncPayload::toBytes)
                .decoder(StageSyncPayload::new)
                .consumerMainThread(ForgeNetwork::handleStageSync)
                .add();
    }

    private static void handleStageSync(StageSyncPayload payload, CustomPayloadEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientStageCache.accept(payload));
        context.setPacketHandled(true);
    }
}
