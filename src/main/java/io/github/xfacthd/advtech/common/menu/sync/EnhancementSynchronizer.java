package io.github.xfacthd.advtech.common.menu.sync;

import com.google.common.collect.Sets;
import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementAccess;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementStorage;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.network.payload.clientbound.ClientboundMenuUpdateEnhancementsPayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;

public sealed interface EnhancementSynchronizer {
    int INSTALL_PROGRESS_ERROR = -1;

    void sendChanges();

    DataSlot getInstallProgress();

    EnhancementAccess asAccess();

    final class Server implements EnhancementSynchronizer {
        private final EnhancementStorage enhancements;
        private final DataSlot installProgress;
        private final ServerPlayer player;
        private final AbstractMachineMenu<?> menu;
        private final Map<Enhancement, Integer> prevEnhancements = new EnumMap<>(Enhancement.class);

        private Server(EnhancementStorage enhancements, DataSlot installProgress, ServerPlayer player, AbstractMachineMenu<?> menu) {
            this.enhancements = enhancements;
            this.installProgress = installProgress;
            this.player = player;
            this.menu = menu;
        }

        @Override
        public void sendChanges() {
            List<ChangedEnhancement> changes = null;
            for (Enhancement enhancement : Sets.union(enhancements.keySet(), prevEnhancements.keySet())) {
                int newCount = enhancements.getCount(enhancement);
                if (newCount == getCount(enhancement)) {
                    continue;
                }

                if (changes == null) {
                    changes = new ArrayList<>();
                }
                changes.add(new ChangedEnhancement(enhancement, newCount));
                if (newCount > 0) {
                    prevEnhancements.put(enhancement, newCount);
                } else {
                    prevEnhancements.remove(enhancement);
                }
            }
            if (changes != null) {
                PacketDistributor.sendToPlayer(player, new ClientboundMenuUpdateEnhancementsPayload(menu.containerId, changes));
            }
        }

        private int getCount(Enhancement enhancement) {
            return Objects.requireNonNullElse(prevEnhancements.get(enhancement), 0);
        }

        @Override
        public DataSlot getInstallProgress() {
            return installProgress;
        }

        @Override
        public EnhancementAccess asAccess() {
            return enhancements;
        }
    }

    final class Client extends EnhancementAccess implements EnhancementSynchronizer {
        private final DataSlot installProgress;

        private Client(Machine machine, DataSlot slotCount, DataSlot installProgress) {
            super(machine, slotCount::get);
            this.installProgress = installProgress;
        }

        @Override
        public void sendChanges() { }

        public void receiveChanges(List<ChangedEnhancement> changes) {
            for (ChangedEnhancement change : changes) {
                if (change.count == 0) {
                    enhancements.remove(change.enhancement);
                } else {
                    enhancements.put(change.enhancement, change.count);
                }
            }
        }

        @Override
        public DataSlot getInstallProgress() {
            return installProgress;
        }

        @Override
        public EnhancementAccess asAccess() {
            return this;
        }

        @Override
        public void add(Enhancement enhancement) {
            throw new UnsupportedOperationException("Cannot modify enhancements on the client");
        }

        @Override
        public void remove(Enhancement enhancement) {
            throw new UnsupportedOperationException("Cannot modify enhancements on the client");
        }
    }

    static @Nullable EnhancementSynchronizer create(
            AbstractMachineMenu<?> menu,
            Machine machine,
            @Nullable MachineBlockEntity blockEntity,
            Player player,
            UnaryOperator<DataSlot> dataSlotAppender
    ) {
        if (!machine.isUpgradeable()) {
            return null;
        }

        DataSlot installProgress = dataSlotAppender.apply(DataSlot.standalone());
        if (player instanceof ServerPlayer serverPlayer) {
            Objects.requireNonNull(blockEntity);
            dataSlotAppender.apply(new ReadOnlyDataSlot(blockEntity::getEnhancementSlotCount));
            return new Server(blockEntity.getEnhancements(), installProgress, serverPlayer, menu);
        } else {
            return new Client(machine, dataSlotAppender.apply(DataSlot.standalone()), installProgress);
        }
    }

    record ChangedEnhancement(Enhancement enhancement, int count) {
        public static final StreamCodec<ByteBuf, ChangedEnhancement> STREAM_CODEC = StreamCodec.composite(
                Enhancement.STREAM_CODEC,
                ChangedEnhancement::enhancement,
                ByteBufCodecs.VAR_INT,
                ChangedEnhancement::count,
                ChangedEnhancement::new
        );
    }
}
