package io.github.xfacthd.advtech.common.blockentity.debug;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.BaseNetworkedBlockEntity;
import io.github.xfacthd.advtech.common.blockentity.NetworkValueInput;
import io.github.xfacthd.advtech.common.capability.resource.CreativeResourceHandler;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;

public final class CreativeResourceSourceBlockEntity<T extends Resource> extends BaseNetworkedBlockEntity {
    private final Codec<T> codec;
    private final T emptyResource;
    private final DataComponentType<T> componentType;
    private final CreativeResourceHandler<T> resourceHandler;

    private CreativeResourceSourceBlockEntity(BlockEntityType<?> type, Codec<T> codec, T emptyResource, DataComponentType<T> componentType, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.codec = codec;
        this.resourceHandler = new CreativeResourceHandler<>(emptyResource);
        this.emptyResource = emptyResource;
        this.componentType = componentType;
    }

    public T getResource() {
        return resourceHandler.getResource(0);
    }

    public void setResource(T resource) {
        resourceHandler.setResource(resource);
        setChangedWithoutSignalUpdate();
        level().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    public void clearResource() {
        setResource(emptyResource);
    }

    public ResourceHandler<T> getResourceHandler() {
        return resourceHandler;
    }

    @Override
    protected void readFromNetworkPacket(NetworkValueInput input) {
        input.read("resource", codec).ifPresentOrElse(resourceHandler::setResource, this::clearResource);
    }

    @Override
    protected void writeToNetworkPacket(ValueOutput output) {
        output.store("resource", codec, getResource());
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        Utils.ifPresent(components.get(componentType), this::setResource);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        T resource = getResource();
        if (!resource.isEmpty()) {
            components.set(componentType, resource);
        }
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard("resource");
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read("resource", codec).ifPresent(resourceHandler::setResource);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        T resource = getResource();
        if (!resource.isEmpty()) {
            output.store("resource", codec, resource);
        }
    }

    public static CreativeResourceSourceBlockEntity<ItemResource> item(BlockPos pos, BlockState state) {
        return new CreativeResourceSourceBlockEntity<>(ATContent.BE_TYPE_CREATIVE_ITEM_SOURCE.value(), ItemResource.CODEC, ItemResource.EMPTY, ATContent.DC_TYPE_ITEM_RESOURCE.value(), pos, state);
    }

    public static CreativeResourceSourceBlockEntity<FluidResource> fluid(BlockPos pos, BlockState state) {
        return new CreativeResourceSourceBlockEntity<>(ATContent.BE_TYPE_CREATIVE_FLUID_SOURCE.value(), FluidResource.CODEC, FluidResource.EMPTY, ATContent.DC_TYPE_FLUID_RESOURCE.value(), pos, state);
    }
}
