package io.github.xfacthd.advtech.common.menu.machine;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.network.ExtendedMenuSupplier;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public final class MachineMenuDefinition<B extends MachineBlockEntity, M extends AbstractMachineMenu<B>> implements MachineMenuProvider, ExtendedMenuSupplier<M> {
    private final Machine machine;
    private final Component title;
    private final Supplier<BlockEntityType<B>> blockEntityType;
    private final Constructor<B, M> constructor;
    private final int width;
    private final int height;
    final int invOffX;
    final int invOffY;
    private final SideConfigHandling sideConfig;

    private MachineMenuDefinition(
            Machine machine,
            Constructor<B, M> constructor,
            int width,
            int height,
            int invOffX,
            int invOffY,
            SideConfigHandling sideConfig
    ) {
        this.machine = machine;
        this.title = Utils.translate("title", "menu." + machine.getSerializedName());
        this.blockEntityType = Lazy.of(() -> ATContent.BE_TYPES_MACHINE.getTyped(machine));
        this.constructor = constructor;
        this.width = width;
        this.height = height;
        this.invOffX = invOffX;
        this.invOffY = invOffY;
        this.sideConfig = sideConfig;
    }

    public Machine getMachine() {
        return machine;
    }

    @Override
    public Component getDisplayName() {
        return title;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public SideConfigHandling getSideConfig() {
        return sideConfig;
    }

    @Override
    public @Nullable M createMenu(int containerId, BlockPos pos, Inventory inventory, Player player) {
        B blockEntity = blockEntityType.get().getBlockEntity(player.level(), pos);
        if (blockEntity != null) {
            return constructor.create(machine, containerId, inventory, blockEntity, null);
        }
        return null;
    }

    @Override
    public M create(int windowId, Inventory inv, RegistryFriendlyByteBuf buffer) {
        return constructor.create(machine, windowId, inv, null, buffer);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        ((M) menu).writeClientboundData(buffer);
    }

    public static <B extends MachineBlockEntity, M extends AbstractMachineMenu<B>> Builder<B, M> builder(Constructor<B, M> constructor) {
        return new Builder<>(constructor);
    }

    public static final class Builder<B extends MachineBlockEntity, M extends AbstractMachineMenu<B>> {
        private final Constructor<B, M> constructor;
        private int width;
        private int height;
        private int invOffX = 8;
        private int invOffY = 8;
        private SideConfigHandling sideConfig = SideConfigHandling.DEFAULT_TAB;

        private Builder(Constructor<B, M> constructor) {
            this.constructor = constructor;
        }

        public Builder<B, M> size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        /// Specify the offset of the player inventory from the bottom-left corner of the screen.
        public Builder<B, M> inventoryOffset(int offX, int offY) {
            this.invOffX = offX;
            this.invOffY = offY;
            return this;
        }

        public Builder<B, M> setSideConfig(SideConfigHandling sideConfig) {
            this.sideConfig = sideConfig;
            return this;
        }

        public MachineMenuDefinition<B, M> build(Machine machine) {
            if (width <= 0 || height <= 0) {
                throw new IllegalStateException("No width or height specified");
            }
            return new MachineMenuDefinition<>(machine, constructor, width, height, invOffX, invOffY, sideConfig);
        }
    }

    @FunctionalInterface
    public interface Constructor<B extends MachineBlockEntity, M extends AbstractMachineMenu<B>> {
        M create(Machine machine, int containerId, Inventory inventory, @Nullable B blockEntity, @Nullable RegistryFriendlyByteBuf buffer);
    }

    public enum SideConfigHandling {
        NONE(false, false),
        SYNC_ONLY(true, false),
        DEFAULT_TAB(true, true),
        ;

        private final boolean sync;
        private final boolean defaultTab;

        SideConfigHandling(boolean sync, boolean defaultTab) {
            this.sync = sync;
            this.defaultTab = defaultTab;
        }

        public boolean isSync() {
            return sync;
        }

        public boolean isDefaultTab() {
            return defaultTab;
        }
    }
}
