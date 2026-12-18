package com.babyneeds.forge;

import com.babyneeds.AnimalEvents;
import com.babyneeds.BabyNeeds;
import com.babyneeds.ModCommands;
import com.babyneeds.Motherhood;
import com.babyneeds.PastureRegrowth;
import com.babyneeds.StageSize;
import com.babyneeds.WallowEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hands Forge's game events to the mod's common code. */
@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {

    @SubscribeEvent
    static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        AnimalEvents.onEntityJoinLevel(event.getLevel(), event.getEntity());
    }

    @SubscribeEvent
    static void onSize(EntityEvent.Size event) {
        float scale = StageSize.scaleOf(event.getEntity());
        if (scale != 1.0f) {
            event.setNewSize(event.getNewSize().scale(scale), true);
        }
    }

    @SubscribeEvent
    static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (AnimalEvents.onBabySpawn(event.getParentA(), event.getParentB(), event.getChild())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onStartTracking(PlayerEvent.StartTracking event) {
        AnimalEvents.onStartTracking(event.getEntity(), event.getTarget());
    }

    @SubscribeEvent
    static void onLivingTick(LivingEvent.LivingTickEvent event) {
        AnimalEvents.onLivingTick(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void onLivingDrops(LivingDropsEvent event) {
        AnimalEvents.onLivingDrops(event.getEntity(), event.getSource(), event.getDrops());
    }

    @SubscribeEvent
    static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        AnimalEvents.Interaction interaction =
                new AnimalEvents.Interaction(event.getEntity(), event.getTarget(), event.getItemStack());
        AnimalEvents.onEntityInteract(interaction);
        if (interaction.isCanceled()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    static void onLivingAttack(LivingAttackEvent event) {
        if (AnimalEvents.onCactus(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
            return;
        }
        Motherhood.onDefenderAttacks(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    static void onLivingDeath(LivingDeathEvent event) {
        AnimalEvents.onPreyKilled(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    static void onLivingHurt(LivingHurtEvent event) {
        Motherhood.onLivingHurt(event.getEntity(), event.getSource());
        Motherhood.onHerdAlarm(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
            PastureRegrowth.onLevelTick(level);
        }
    }

    @SubscribeEvent
    static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            WallowEvents.onServerTick(event.getServer());
        }
    }

    @SubscribeEvent
    static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        WallowEvents.onBlockChanged(event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    static void onBlockBroken(BlockEvent.BreakEvent event) {
        WallowEvents.onBlockChanged(event.getLevel(), event.getPos());
    }
}
