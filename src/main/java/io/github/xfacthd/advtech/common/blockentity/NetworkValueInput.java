package io.github.xfacthd.advtech.common.blockentity;

import io.github.xfacthd.advtech.common.util.DelegateValueInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;

public final class NetworkValueInput extends DelegateValueInput {
    private final BaseNetworkedBlockEntity blockEntity;
    private boolean needRenderUpdate = false;

    private NetworkValueInput(BaseNetworkedBlockEntity blockEntity, ValueInput input) {
        super(input);
        this.blockEntity = blockEntity;
    }

    public void requestRenderUpdate() {
        needRenderUpdate = true;
    }

    private void finishUpdateTag() {
        blockEntity.requestModelDataUpdate();
    }

    private void finishUpdatePacket() {
        if (needRenderUpdate) {
            blockEntity.requestModelDataUpdate();

            BlockState state = blockEntity.getBlockState();
            blockEntity.level().sendBlockUpdated(blockEntity.getBlockPos(), state, state, Block.UPDATE_ALL);
        }
    }

    static void handleUpdateTag(BaseNetworkedBlockEntity blockEntity, ValueInput input) {
        NetworkValueInput netInput = new NetworkValueInput(blockEntity, input);
        blockEntity.readFromNetworkPacket(netInput);
        netInput.finishUpdateTag();
    }

    static void handleUpdatePacket(BaseNetworkedBlockEntity blockEntity, ValueInput input) {
        NetworkValueInput netInput = new NetworkValueInput(blockEntity, input);
        blockEntity.readFromNetworkPacket(netInput);
        netInput.finishUpdatePacket();
    }
}
