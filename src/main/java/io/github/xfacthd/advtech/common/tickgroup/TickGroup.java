package io.github.xfacthd.advtech.common.tickgroup;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongFunction;
import java.util.function.Supplier;

// TODO: IntervalTickGroup (used by scanning blocks like planter, harvester, fertilizer)
public abstract class TickGroup<E extends TickGroup.Entry, C extends TickGroup.Chunk<E>> {
    private static final AtomicInteger TYPE_COUNTER = new AtomicInteger();

    private final Long2ObjectMap<C> chunks = new Long2ObjectOpenHashMap<>();
    private final LongFunction<C> chunkFactory;

    protected TickGroup(LongFunction<C> chunkFactory) {
        this.chunkFactory = chunkFactory;
    }

    final void tickMaintenance() {
        for (ObjectIterator<C> iterator = chunks.values().iterator(); iterator.hasNext(); ) {
            C chunk = iterator.next();
            if (chunk.isEmpty()) {
                iterator.remove();
            } else {
                chunk.tickMaintenance();
            }
        }
    }

    final void tickEntries(Level level, long gameTime) {
        for (C chunk : chunks.values()) {
            if (level.shouldTickBlocksAt(chunk.chunkPos)) {
                tickChunk(chunk, gameTime);
            }
        }
    }

    final void add(E entry) {
        chunks.computeIfAbsent(ChunkPos.pack(entry.getBlockPos()), chunkFactory).add(entry);
    }

    @SuppressWarnings("ConstantValue")
    final void remove(E entry) {
        C chunk = chunks.get(ChunkPos.pack(entry.getBlockPos()));
        if (chunk != null) {
            chunk.remove(entry);
        }
    }

    protected abstract void tickChunk(C chunk, long gameTime);

    protected abstract String getProfilerKey();

    protected abstract Type<E> type();

    protected static abstract class Chunk<E extends Entry> {
        final long chunkPos;

        Chunk(long chunkPos) {
            this.chunkPos = chunkPos;
        }

        abstract void tickMaintenance();

        abstract void add(E entry);

        abstract void remove(E entry);

        abstract boolean isEmpty();
    }

    public interface Entry {
        Level getHostLevel();

        BlockPos getBlockPos();

        Type<?> getGroupType();
    }

    public static final class Type<E extends Entry> {
        final int index;
        final Supplier<TickGroup<E, ?>> factory;

        public Type(Supplier<TickGroup<E, ?>> factory) {
            this.index = TYPE_COUNTER.getAndIncrement();
            this.factory = factory;
        }
    }
}
