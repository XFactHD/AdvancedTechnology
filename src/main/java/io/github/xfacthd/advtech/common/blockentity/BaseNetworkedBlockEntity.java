package io.github.xfacthd.advtech.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class BaseNetworkedBlockEntity extends BaseBlockEntity {
    protected BaseNetworkedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public final CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        TagValueOutput valueOutput = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        writeToNetworkPacket(valueOutput);
        return valueOutput.buildResult();
    }

    @Override
    public final Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public final void handleUpdateTag(ValueInput input) {
        NetworkValueInput.handleUpdateTag(this, input);
    }

    @Override
    public final void onDataPacket(Connection net, ValueInput input) {
        NetworkValueInput.handleUpdatePacket(this, input);
    }

    protected abstract void writeToNetworkPacket(ValueOutput output);

    protected abstract void readFromNetworkPacket(NetworkValueInput input);
}
