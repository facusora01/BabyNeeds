package com.babyneeds.neoforge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.ClientStageCache;
import com.babyneeds.StageSyncPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class NeoForgeNetwork {

    /** The stage sync message, wrapped as the payload NeoForge sends. */
    public record StagePacket(StageSyncPayload payload) implements CustomPacketPayload {
        public static final Type<StagePacket> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(BabyNeeds.MODID, "stage_sync"));
        public static final StreamCodec<FriendlyByteBuf, StagePacket> CODEC = StreamCodec.of(
                (buf, packet) -> packet.payload().toBytes(buf),
                buf -> new StagePacket(new StageSyncPayload(buf)));

        @Override
        public Type<StagePacket> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        // Optional: a vanilla client, or one without the mod, can still join and just sees vanilla poses.
        event.registrar("1").optional().playToClient(StagePacket.TYPE, StagePacket.CODEC,
                (packet, context) -> ClientStageCache.accept(packet.payload()));
    }
}
