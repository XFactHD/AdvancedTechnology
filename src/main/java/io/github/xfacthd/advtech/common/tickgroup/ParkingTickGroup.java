package io.github.xfacthd.advtech.common.tickgroup;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;

import java.util.Collection;

public abstract class ParkingTickGroup<E extends ParkingTickGroup.Entry> extends TickGroup<E, ParkingTickGroup.Chunk<E>> {
    public static final long MAX_IDLE_TICKS = 50L;
    public static final Notifier DUMMY_NOTIFIER = new Notifier() {
        @Override
        public void park(Entry entry) { }

        @Override
        public void unpark(Entry entry) { }
    };

    protected ParkingTickGroup() {
        super(Chunk::new);
    }

    protected static final class Chunk<E extends ParkingTickGroup.Entry> extends TickGroup.Chunk<E> implements Notifier {
        private final Long2ObjectMap<E> entries = new Long2ObjectOpenHashMap<>();
        private final Long2ObjectMap<E> tickingEntries = new Long2ObjectOpenHashMap<>();
        private final LongList toPark = new LongArrayList();
        private final LongList toUnpark = new LongArrayList();

        private Chunk(long chunkPos) {
            super(chunkPos);
        }

        public Collection<E> getTickingEntries() {
            return tickingEntries.values();
        }

        @Override
        public void park(Entry entry) {
            toPark.add(entry.getBlockPos().asLong());
        }

        @Override
        public void unpark(Entry entry) {
            toUnpark.add(entry.getBlockPos().asLong());
        }

        @Override
        @SuppressWarnings("ConstantValue")
        void tickMaintenance() {
            for (int i = 0; i < toPark.size(); i++) {
                tickingEntries.remove(toPark.getLong(i));
            }
            toPark.clear();

            for (int i = 0; i < toUnpark.size(); i++) {
                long pos = toUnpark.getLong(i);
                E entry = entries.get(pos);
                if (entry != null) {
                    tickingEntries.put(pos, entry);
                }
            }
            toUnpark.clear();
        }

        @Override
        void add(E entry) {
            entries.put(entry.getBlockPos().asLong(), entry);
            entry.setNotifier(this);
        }

        @Override
        void remove(E entry) {
            long pos = entry.getBlockPos().asLong();
            entries.remove(pos);
            tickingEntries.remove(pos);
            entry.setNotifier(DUMMY_NOTIFIER);
        }

        @Override
        boolean isEmpty() {
            return entries.isEmpty();
        }
    }

    public interface Entry extends TickGroup.Entry {
        void tick(long gameTime);

        void setNotifier(Notifier notifier);
    }

    public interface Notifier {
        void park(Entry entry);

        void unpark(Entry entry);
    }
}
