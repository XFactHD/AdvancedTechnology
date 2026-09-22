package io.github.xfacthd.advtech.client.screen.widget;

import io.github.xfacthd.advtech.common.menu.sync.FluidStorageSynchronizer;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FluidTankWidget extends NonInteractiveWidget {
    private static final int INNER_WIDTH = 16;
    private static final int INNER_HEIGHT = 59;
    private static final int BORDER = 1;
    private static final int WIDTH = INNER_WIDTH + (BORDER * 2);
    private static final int HEIGHT = INNER_HEIGHT + (BORDER * 2);
    private static final int SPRITE_SIZE = 16;
    private static final Identifier BACKGROUND = Utils.id("fluid_tank_background");
    private static final Identifier OVERLAY = Utils.id("fluid_tank_overlay");
    public static final String TOOLTIP_AMOUNT = Utils.translationKey("tooltip", "screen.machine.fluid_tank.amount");

    private final FluidStorageSynchronizer fluidStorage;
    private final int slot;
    private final Map<FluidResource, FluidSprite> spriteCache = new HashMap<>();

    public FluidTankWidget(int x, int y, FluidStorageSynchronizer fluidStorage, int slot) {
        super(x, y, WIDTH, HEIGHT);
        this.fluidStorage = fluidStorage;
        this.slot = slot;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        FluidStorageSynchronizer.SlotContent content = fluidStorage.getSlot(slot);
        int capacity = content.capacity();
        int stored = content.amount();

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, getX(), getY(), WIDTH, HEIGHT);

        if (stored > 0) {
            float factor = stored / (float) capacity;
            int barHeight = Math.round(HEIGHT * factor);
            int y = getBottom() - BORDER;
            for (int h = 0; h < barHeight; h += SPRITE_SIZE) {
                FluidSprite sprite = spriteCache.computeIfAbsent(content.resource(), FluidTankWidget::getContentSprite);
                int tileHeight = Math.min(barHeight - h, SPRITE_SIZE);
                y -= tileHeight;
                blitFluidTile(graphics, sprite, getX() + BORDER, y, tileHeight);
            }
        }

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, OVERLAY, getX(), getY(), WIDTH, HEIGHT);

        if (isMouseOver(mouseX, mouseY)) {
            Component lineOne = content.resource().getHoverName();
            Component lineTwo = Component.translatable(TOOLTIP_AMOUNT, stored, capacity);
            graphics.setTooltipForNextFrame(List.of(lineOne.getVisualOrderText(), lineTwo.getVisualOrderText()), mouseX, mouseY);
        }
    }

    private static void blitFluidTile(GuiGraphicsExtractor graphics, FluidSprite sprite, int x, int y, int height) {
        float v = sprite.sprite.getV((SPRITE_SIZE - height) / (float) SPRITE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, sprite.sprite.atlasLocation(), x, y, sprite.sprite.getU0(), v, SPRITE_SIZE, height, SPRITE_SIZE, height, sprite.tintColor);
    }

    private static FluidSprite getContentSprite(FluidResource resource) {
        FluidModel fluidModel = Minecraft.getInstance()
                .getModelManager()
                .getFluidStateModelSet()
                .get(resource.getFluid().defaultFluidState());

        int tintColor;
        FluidTintSource tintSource = fluidModel.fluidTintSource();
        if (tintSource != null) {
            tintColor = tintSource.colorAsStack(resource.toStack(1));
        } else {
            tintColor = -1;
        }

        return new FluidSprite(fluidModel.stillMaterial().sprite(), tintColor);
    }

    private record FluidSprite(TextureAtlasSprite sprite, int tintColor) { }
}
