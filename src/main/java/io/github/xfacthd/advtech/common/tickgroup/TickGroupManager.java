package io.github.xfacthd.advtech.common.tickgroup;

import io.github.xfacthd.advtech.common.tickgroup.impl.ElectricFurnaceTickGroup;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.Map;

public final class TickGroupManager {
    private static final TickGroup.Type<?>[] TYPES = new TickGroup.Type[] {
            ElectricFurnaceTickGroup.TYPE
    };
    private static final Map<ResourceKey<Level>, TickGroup<?, ?>[]> GROUPS_BY_LEVEL = new Reference2ObjectOpenHashMap<>();
    private static final TickGroup<?, ?>[] NO_GROUPS = new TickGroup[0];

    @SuppressWarnings("unchecked")
    public static <E extends TickGroup.Entry> void add(E entry) {
        TickGroup<?, ?>[] groups = GROUPS_BY_LEVEL.get(entry.getHostLevel().dimension());
        if (groups != null) {
            ((TickGroup<E, ?>) groups[entry.getGroupType().index]).add(entry);
        }
    }

    @SuppressWarnings("unchecked")
    public static <E extends TickGroup.Entry> void remove(E entry) {
        TickGroup<?, ?>[] groups = GROUPS_BY_LEVEL.get(entry.getHostLevel().dimension());
        if (groups != null) {
            ((TickGroup<E, ?>) groups[entry.getGroupType().index]).remove(entry);
        }
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        ProfilerFiller profiler = Profiler.get();

        Level level = event.getLevel();
        ResourceKey<Level> dimension = level.dimension();
        long gameTime = level.getGameTime();
        TickGroup<?, ?>[] tickGroups = GROUPS_BY_LEVEL.getOrDefault(dimension, NO_GROUPS);

        profiler.push(() -> "advtech:tick_groups maintenance (" + dimension.identifier() + ")");
        for (TickGroup<?, ?> group : tickGroups) {
            profiler.push(group.getProfilerKey());
            group.tickMaintenance();
            profiler.pop();
        }
        profiler.pop();

        profiler.push(() -> "advtech:tick_groups entries (" + dimension.identifier() + ")");
        for (TickGroup<?, ?> group : tickGroups) {
            profiler.push(group.getProfilerKey());
            group.tickEntries(level, gameTime);
            profiler.pop();
        }
        profiler.pop();
    }

    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            TickGroup<?, ?>[] groups = new TickGroup[TYPES.length];
            for (int i = 0; i < TYPES.length; i++) {
                groups[i] = TYPES[i].factory.get();
            }
            GROUPS_BY_LEVEL.put(level.dimension(), groups);
        }
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            GROUPS_BY_LEVEL.remove(level.dimension());
        }
    }

    private TickGroupManager() { }
}
