package io.github.xfacthd.advtech.client.screen.widget;

import io.github.xfacthd.advtech.common.menu.sync.EnergyStorageSynchronizer;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class EnergyStorageWidget extends NonInteractiveWidget {
    private static final int INNER_WIDTH = 12;
    private static final int INNER_HEIGHT = 60;
    private static final int BORDER = 1;
    private static final int WIDTH = INNER_WIDTH + (BORDER * 2);
    private static final int HEIGHT = INNER_HEIGHT + (BORDER * 2);
    private static final Identifier BACKGROUND = Utils.id("energy_storage_background");
    private static final Identifier BAR = Utils.id("energy_storage_bar");
    public static final String TOOLTIP_AMOUNT = Utils.translationKey("tooltip", "screen.machine.energy_storage.amount");

    private final EnergyStorageSynchronizer energyStorage;

    public EnergyStorageWidget(int x, int y, EnergyStorageSynchronizer energyStorage) {
        super(x, y, WIDTH, HEIGHT);
        this.energyStorage = energyStorage;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int capacity = energyStorage.getCapacity();
        int stored = energyStorage.getStored();

        graphics.blitSprite(GuiPipeline.TEXTURED, BACKGROUND, getX(), getY(), WIDTH, HEIGHT);

        if (stored > 0) {
            float factor = stored / (float) capacity;
            int barHeight = Math.round(INNER_HEIGHT * factor);
            int barY = getBottom() - BORDER - barHeight;
            graphics.blitSprite(GuiPipeline.TEXTURED, BAR, INNER_WIDTH, INNER_HEIGHT, 0, INNER_HEIGHT - barHeight, getX() + BORDER, barY, INNER_WIDTH, barHeight);
        }

        if (isMouseOver(graphics.mouseX(), graphics.mouseY())) {
            Component text = Component.translatable(TOOLTIP_AMOUNT, stored, capacity);
            graphics.setTooltipForNextFrame(text, graphics.mouseX(), graphics.mouseY());
        }
    }
}
