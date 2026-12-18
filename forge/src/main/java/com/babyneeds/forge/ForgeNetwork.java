package com.babyneeds.forge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.ClientStageCache;
import com.babyneeds.StageSyncPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class ForgeNetwork {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BabyNeeds.MODID, "messages"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        INSTANCE.registerMessage(0, StageSyncPayload.class,
                StageSyncPayload::toBytes,
                StageSyncPayload::new,
                (payload, context) -> handleStageSync(payload, context.get()),
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private static void handleStageSync(StageSyncPayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientStageCache.accept(payload)));
        context.setPacketHandled(true);
    }
}
