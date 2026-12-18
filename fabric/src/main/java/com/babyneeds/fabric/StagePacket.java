package com.babyneeds.fabric;

import com.babyneeds.BabyNeeds;
import com.babyneeds.StageSyncPayload;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** The stage sync message, wrapped as the packet Fabric sends. */
public record StagePacket(StageSyncPayload payload) implements FabricPacket {
    public static final PacketType<StagePacket> TYPE = PacketType.create(
            new ResourceLocation(BabyNeeds.MODID, "stage_sync"),
            buf -> new StagePacket(new StageSyncPayload(buf)));

    @Override
    public void write(FriendlyByteBuf buf) {
        payload.toBytes(buf);
    }

    @Override
    public PacketType<StagePacket> getType() {
        return TYPE;
    }
}
