package com.babyneeds;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Moves the mod's saved data to where Minecraft 26.1 looks for it.
 *
 * Up to 1.21.11 a level's data lived in {@code data/} (overworld), {@code DIM-1/data/} (nether) or
 * {@code DIM1/data/} (end), as {@code babyneeds_pasture.dat} and {@code babyneeds_wallow.dat}.
 * From 26.1 it lives in {@code dimensions/<namespace>/<dimension>/data/babyneeds/}. Vanilla moves
 * its own files when it upgrades a world, but not a mod's, so without this every grazed field and
 * every wallow would be forgotten on the first load.
 *
 * It runs as each level loads, before anything reads the data, and only moves a file when the new
 * one does not exist yet: a world that has already been migrated is left alone.
 */
public final class LegacyDataFiles {

    private LegacyDataFiles() {
    }

    /** As each server level loads. */
    public static void onLevelLoad(ServerLevel level) {
        Path root = level.getServer().getWorldPath(LevelResource.ROOT);
        Identifier dim = level.dimension().identifier();
        Path oldFolder = level.dimension() == Level.OVERWORLD ? root.resolve("data")
                : level.dimension() == Level.NETHER ? root.resolve("DIM-1").resolve("data")
                : level.dimension() == Level.END ? root.resolve("DIM1").resolve("data")
                : root.resolve("dimensions").resolve(dim.getNamespace()).resolve(dim.getPath()).resolve("data");
        Path newFolder = root.resolve("dimensions").resolve(dim.getNamespace()).resolve(dim.getPath())
                .resolve("data").resolve(BabyNeeds.MODID);

        move(oldFolder.resolve("babyneeds_pasture.dat"), newFolder.resolve("pasture.dat"));
        move(oldFolder.resolve("babyneeds_wallow.dat"), newFolder.resolve("wallow.dat"));
    }

    private static void move(Path from, Path to) {
        if (!Files.exists(from) || Files.exists(to)) return;
        try {
            Files.createDirectories(to.getParent());
            Files.move(from, to);
            BabyNeeds.LOGGER.info("Moved {} to {}", from, to);
        } catch (IOException failure) {
            BabyNeeds.LOGGER.error("Could not move {} to {}; that data will start empty", from, to, failure);
        }
    }
}
