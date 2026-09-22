package io.github.xfacthd.advtech.common.menu.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.common.extensions.IMenuProviderExtension;
import org.jspecify.annotations.Nullable;

public sealed interface MachineMenuProvider extends IMenuProviderExtension permits MachineMenuDefinition {
    Component getDisplayName();

    @Nullable AbstractMachineMenu<?> createMenu(int containerId, BlockPos pos, Inventory inventory, Player player);

    default MenuProvider bind(BlockPos pos) {
        return new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return MachineMenuProvider.this.getDisplayName();
            }

            @Override
            public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
                return MachineMenuProvider.this.createMenu(containerId, pos, inventory, player);
            }

            @Override
            public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                MachineMenuProvider.this.writeClientSideData(menu, buffer);
            }
        };
    }
}
