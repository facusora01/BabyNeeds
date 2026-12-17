package com.babyneeds;

import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Per-level memory of bare ground: when the turf came off a block, and how much the herd has stood
 * on it since. Without this, "overgrazed" could only mean "eaten right now"; with it, soil loss
 * takes sustained pressure on the same spot, which is what the player can actually avoid by
 * rotating animals or giving them room.
 *
 * A plot is forgotten as soon as grass grows back over it or the soil is finally lost, so the map
 * only ever holds ground that is currently bare and being walked on.
 */
public class PastureData extends SavedData {

    private static final String FILE_ID = "babyneeds_pasture";
    /** Hard ceiling so a very large or very old world cannot grow this without bound. */
    private static final int MAX_PLOTS = 4096;
    private static final long STALE_TICKS = 48000L; // two in-game days untouched

    private static class Plot {
        long bareSince;
        int tramples;
        long lastTouched;
        int roots;
        long lastRooted;

        Plot(long bareSince, int tramples, long lastTouched) {
            this.bareSince = bareSince;
            this.tramples = tramples;
            this.lastTouched = lastTouched;
        }
    }

    private final Map<Long, Plot> plots = new HashMap<>();

    // Stored as the same compound it always was, so worlds saved before 1.21.5 load unchanged.
    private static final SavedDataType<PastureData> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(BabyNeeds.MODID, "pasture"), PastureData::new,
            CompoundTag.CODEC.xmap(PastureData::load, PastureData::save), null);

    public static PastureData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    /** The turf just came off this block: the recovery clock starts now. */
    public void markBare(BlockPos pos, long gameTime) {
        plots.put(pos.asLong(), new Plot(gameTime, 0, gameTime));
        prune(gameTime);
        setDirty();
    }

    /** An animal is standing here. Returns how many times that has been recorded on this block. */
    public int trample(BlockPos pos, long gameTime) {
        Plot plot = plots.get(pos.asLong());
        if (plot == null) {
            // Bare ground the mod did not see being grazed (a dirt path, a player's dig, an old
            // world). It still counts, its clock simply starts the first time it is walked on.
            plot = new Plot(gameTime, 0, gameTime);
            plots.put(pos.asLong(), plot);
            prune(gameTime);
        }
        plot.tramples++;
        plot.lastTouched = gameTime;
        setDirty();
        return plot.tramples;
    }

    /**
     * A pig just worked this patch over. Returns how many times it had already been rooted since it
     * last recovered, which is what decides whether there is anything left in it.
     */
    public int root(BlockPos pos, long gameTime, int recoveryTicks) {
        Plot plot = plots.computeIfAbsent(pos.asLong(), key -> new Plot(gameTime, 0, gameTime));
        if (gameTime - plot.lastRooted > recoveryTicks) {
            // Left alone long enough for the ground to come back: the patch is fresh again.
            plot.roots = 0;
        }

        int before = plot.roots;
        plot.roots++;
        plot.lastRooted = gameTime;
        plot.lastTouched = gameTime;
        prune(gameTime);
        setDirty();
        return before;
    }

    /**
     * How often this patch has been rooted since it last recovered, without touching anything. The
     * counterpart to {@link #root}, for deciding whether a patch is worth walking to at all.
     */
    public int rootsAt(BlockPos pos, long gameTime, int recoveryTicks) {
        Plot plot = plots.get(pos.asLong());
        if (plot == null) return 0;
        if (gameTime - plot.lastRooted > recoveryTicks) return 0;
        return plot.roots;
    }

    /** Ticks this block has been bare, or 0 if it is not being tracked. */
    public long bareTicks(BlockPos pos, long gameTime) {
        Plot plot = plots.get(pos.asLong());
        return plot == null ? 0L : Math.max(0L, gameTime - plot.bareSince);
    }

    /**
     * Every block the pasture is still keeping a clock on, as packed positions. Handed out as a
     * copy because the caller walks it while the world is being changed underneath.
     */
    public long[] trackedPositions() {
        long[] out = new long[plots.size()];
        int i = 0;
        for (Long key : plots.keySet()) {
            out[i++] = key;
        }
        return out;
    }

    /** Grass grew back, or the soil was lost: either way there is nothing left to track. */
    public void forget(BlockPos pos) {
        if (plots.remove(pos.asLong()) != null) {
            setDirty();
        }
    }

    private void prune(long gameTime) {
        plots.entrySet().removeIf(entry -> gameTime - entry.getValue().lastTouched > STALE_TICKS);
        if (plots.size() <= MAX_PLOTS) return;

        // Still over the ceiling: drop the least recently visited ground first, since that is the
        // pasture the herd has already abandoned.
        List<Map.Entry<Long, Plot>> byAge = new ArrayList<>(plots.entrySet());
        byAge.sort((a, b) -> Long.compare(a.getValue().lastTouched, b.getValue().lastTouched));
        int excess = plots.size() - MAX_PLOTS;
        for (int i = 0; i < excess; i++) {
            plots.remove(byAge.get(i).getKey());
        }
    }

    // ------------------------------------------------------------------ persistence

    private static PastureData load(CompoundTag tag) {
        PastureData data = new PastureData();
        ListTag list = tag.getListOrEmpty("Plots");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompoundOrEmpty(i);
            Plot plot = new Plot(
                    entry.getLongOr("Since", 0L),
                    entry.getIntOr("Tramples", 0),
                    entry.getLongOr("Touched", 0L));
            plot.roots = entry.getIntOr("Roots", 0);
            plot.lastRooted = entry.getLongOr("Rooted", 0L);
            data.plots.put(entry.getLongOr("Pos", 0L), plot);
        }
        return data;
    }

    private CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        plots.forEach((pos, plot) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Pos", pos);
            entry.putLong("Since", plot.bareSince);
            entry.putInt("Tramples", plot.tramples);
            entry.putLong("Touched", plot.lastTouched);
            entry.putInt("Roots", plot.roots);
            entry.putLong("Rooted", plot.lastRooted);
            list.add(entry);
        });
        tag.put("Plots", list);
        return tag;
    }
}
