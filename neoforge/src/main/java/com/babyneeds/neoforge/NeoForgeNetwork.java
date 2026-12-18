package com.babyneeds.neoforge;

import com.babyneeds.BabyNeeds;
import com.babyneeds.ClientStageCache;
import com.babyneeds.StageSyncPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;

public class NeoForgeNetwork {

    /** The stage sync message, wrapped as the payload NeoForge sends. */
    public record StagePacket(StageSyncPayload payload) implements CustomPacketPayload {
        public static final ResourceLocation ID = new ResourceLocation(BabyNeeds.MODID, "stage_sync");

        @Override
        public void write(FriendlyByteBuf buf) {
            payload.toBytes(buf);
        }

        @Override
        public ResourceLocation id() {
            return ID;
        }
    }

    static void register(RegisterPayloadHandlerEvent event) {
        // Optional: a vanilla client, or one without the mod, can still join and just sees vanilla poses.
        event.registrar(BabyNeeds.MODID).versioned("1").optional().play(StagePacket.ID,
                buf -> new StagePacket(new StageSyncPayload(buf)),
                handlers -> handlers.client((packet, context) ->
                        context.workHandler().execute(() -> ClientStageCache.accept(packet.payload()))));
    }
}
