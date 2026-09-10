package io.github.xfacthd.advtech.common.tickgroup;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public abstract class TickGroup<E extends TickGroup.Entry> {
    private static final AtomicInteger TYPE_COUNTER = new AtomicInteger();
    public static final long PARKABLE_MAX_IDLE_TICKS = 50L;

    private final Long2ObjectMap<Chunk<E>> chunks = new Long2ObjectOpenHashMap<>();

    protected TickGroup() { }

    final void tick(Level level, long gameTime) {
        for (Chunk<E> chunk : chunks.values()) {
            if (!chunk.isEmpty() && level.shouldTickBlocksAt(chunk.chunkPos)) {
                tickChunk(chunk, gameTime);
            }
        }
    }

    final void add(E entry) {
        chunks.computeIfAbsent(ChunkPos.pack(entry.getBlockPos()), Chunk::new).add(entry);
    }

    @SuppressWarnings("ConstantValue")
    final void remove(E entry) {
        long chunkPos = ChunkPos.pack(entry.getBlockPos());
        Chunk<E> chunk = chunks.get(chunkPos);
        if (chunk != null && chunk.remove(entry)) {
            chunks.remove(chunkPos);
        }
    }

    protected abstract void tickChunk(Chunk<E> chunk, long gameTime);

    protected abstract String getProfilerKey();

    protected abstract Type<E> type();

    protected static final class Chunk<E extends Entry> implements Iterable<E> {
        private final Long2ObjectMap<E> entries = new Long2ObjectOpenHashMap<>();
        final long chunkPos;

        Chunk(long chunkPos) {
            this.chunkPos = chunkPos;
        }

        @Override
        public Iterator<E> iterator() {
            return entries.values().iterator();
        }

        void add(E entry) {
            entries.put(entry.getBlockPos().asLong(), entry);
        }

        boolean remove(E entry) {
            entries.remove(entry.getBlockPos().asLong());
            return entries.isEmpty();
        }

        boolean isEmpty() {
            return entries.isEmpty();
        }
    }

    public interface Entry {
        boolean tick();

        Level getHostLevel();

        BlockPos getBlockPos();

        Type<?> getGroupType();
    }

    public interface ParkableEntry extends Entry {
        boolean isParked();

        void parkIfNeeded(boolean success, long gameTime);
    }

    public static final class Type<E extends Entry> {
        final int index;
        final Supplier<TickGroup<E>> factory;

        public Type(Supplier<TickGroup<E>> factory) {
            this.index = TYPE_COUNTER.getAndIncrement();
            this.factory = factory;
        }
    }
}
