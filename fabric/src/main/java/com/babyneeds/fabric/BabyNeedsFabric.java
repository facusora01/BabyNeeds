package com.babyneeds.fabric;

import com.babyneeds.AnimalEvents;
import com.babyneeds.BabyNeeds;
import com.babyneeds.Config;
import com.babyneeds.ModBlocks;
import com.babyneeds.ModCommands;
import com.babyneeds.Motherhood;
import com.babyneeds.PastureRegrowth;
import com.babyneeds.WallowEvents;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Fabric entry point. What Fabric API has an event for is wired here; the rest (births, the living
 * tick, loot, attack damage, the saved entity data) comes in through the mixins.
 */
public class BabyNeedsFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(BabyNeeds.MODID, ModConfig.Type.COMMON, (ModConfigSpec) Config.SPEC);

        ResourceKey<Block> grazedDirtId = ResourceKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(BabyNeeds.MODID, ModBlocks.GRAZED_DIRT_ID));
        Block grazedDirt = Registry.register(BuiltInRegistries.BLOCK, grazedDirtId,
                ModBlocks.createGrazedDirt(grazedDirtId));
        ModBlocks.GRAZED_DIRT = () -> grazedDirt;

        PayloadTypeRegistry.playS2C().register(StagePacket.TYPE, StagePacket.CODEC);

        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> AnimalEvents.onEntityJoinLevel(level, entity));
        EntityTrackingEvents.START_TRACKING.register((target, player) -> AnimalEvents.onStartTracking(player, target));

        // Fabric calls this once for the right-click on the entity (no hit result) and once more for
        // the click on a point of it; Forge's EntityInteract is the first one only.
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (hitResult != null) return InteractionResult.PASS;
            AnimalEvents.Interaction interaction =
                    new AnimalEvents.Interaction(player, entity, player.getItemInHand(hand));
            AnimalEvents.onEntityInteract(interaction);
            return interaction.isCanceled() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (AnimalEvents.onCactus(entity, source)) return false;
            Motherhood.onDefenderAttacks(entity, source);
            return true;
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
            if (blocked) return;
            Motherhood.onLivingHurt(entity, source);
            Motherhood.onHerdAlarm(entity, source);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register(AnimalEvents::onPreyKilled);

        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> ModCommands.register(dispatcher));
        ServerTickEvents.END_WORLD_TICK.register(PastureRegrowth::onLevelTick);
        ServerTickEvents.END_SERVER_TICK.register(WallowEvents::onServerTick);
        // ponytail: no block-place hook in Fabric API; the sweep around players every 2 s covers it.
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) ->
                WallowEvents.onBlockChanged(level, pos));
    }
}
