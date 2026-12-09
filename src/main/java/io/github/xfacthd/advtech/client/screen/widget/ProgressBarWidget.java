package io.github.xfacthd.advtech.client.screen.widget;

import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.menu.sync.ProgressSynchronizer;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Locale;
import java.util.Objects;

public final class ProgressBarWidget extends NonInteractiveWidget {
    private static final int WIDTH = 22;
    private static final int HEIGHT = 16;
    private static final Identifier TEXTURE = Utils.id("progress_bar");

    private final ProgressSynchronizer progressSync;

    public ProgressBarWidget(int x, int y, AbstractMachineMenu<?> menu) {
        super(x, y, WIDTH, HEIGHT);
        this.progressSync = Objects.requireNonNull(menu.getProgress());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        float progress = progressSync.getProgress();
        if (progress > 0F) {
            int width = Math.round(WIDTH * progress);
            graphics.blitSprite(GuiPipeline.TEXTURED, TEXTURE, WIDTH, HEIGHT, 0, 0, getX(), getY(), width, getHeight());
        }
        if (isMouseOver(graphics.mouseX(), graphics.mouseY())) {
            String text = String.format(Locale.ROOT, "%d%%", Math.round(progress * 100F));
            graphics.setTooltipForNextFrame(Component.literal(text), graphics.mouseX(), graphics.mouseY());
        }
    }
}
