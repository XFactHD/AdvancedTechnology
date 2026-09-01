package io.github.xfacthd.advtech.client.render.item.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import io.github.xfacthd.advtech.client.render.block.debug.CreativeItemSourceBlockEntityRenderer;
import io.github.xfacthd.advtech.common.ATContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public final class CreativeItemSourceBlockItemRenderer implements SpecialModelRenderer<ItemStackRenderState> {
    private static final CreativeItemSourceBlockItemRenderer INSTANCE = new CreativeItemSourceBlockItemRenderer();

    private CreativeItemSourceBlockItemRenderer() { }

    @Override
    public void submit(
            @Nullable ItemStackRenderState argument,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int lightCoords,
            int overlayCoords,
            boolean hasFoil,
            int outlineColor
    ) {
        if (argument != null) {
            CreativeItemSourceBlockEntityRenderer.submitContents(argument, 0F, poseStack, collector);
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) { }

    @Override
    public @Nullable ItemStackRenderState extractArgument(ItemStack stack) {
        ItemResource resource = stack.get(ATContent.DC_TYPE_ITEM_RESOURCE);
        if (resource != null && !resource.isEmpty()) {
            ItemStackRenderState renderState = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(renderState, resource.toStack(), ItemDisplayContext.GROUND, null, null, 0);
            return renderState;
        }
        return null;
    }

    public static final class Unbaked implements SpecialModelRenderer.Unbaked<ItemStackRenderState> {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public SpecialModelRenderer<ItemStackRenderState> bake(BakingContext context) {
            return CreativeItemSourceBlockItemRenderer.INSTANCE;
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
