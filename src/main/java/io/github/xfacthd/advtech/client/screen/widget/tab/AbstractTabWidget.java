package io.github.xfacthd.advtech.client.screen.widget.tab;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.xfacthd.advtech.client.screen.widget.NonInteractiveWidget;
import io.github.xfacthd.advtech.common.menu.slot.ToggleableSlot;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class AbstractTabWidget extends NonInteractiveWidget {
    protected static final int HEADER_SIZE = 24;
    private static final int ICON_SIZE = 16;
    protected static final int PADDING = (HEADER_SIZE - ICON_SIZE) / 2;
    protected static final int LINE_HEIGHT = 10;
    private static final int TITLE_Y_OFFSET = (HEADER_SIZE - LINE_HEIGHT) / 2;
    private static final Identifier BACKGROUND = Utils.id("tab/background");

    protected final TabGroup owner;
    private final TabIcon icon;
    private final Component title;
    private final int openWidth;
    private final int openHeight;
    protected final Font font;
    private final Rect2i area = new Rect2i(0, 0, HEADER_SIZE, HEADER_SIZE);
    private final List<StateListener> stateListeners = new ArrayList<>();
    private boolean open = false;

    protected AbstractTabWidget(TabGroup owner, TabIcon icon, Component title, int openWidth, int openHeight) {
        super(0, 0, HEADER_SIZE, HEADER_SIZE);
        this.owner = owner;
        this.icon = icon;
        this.title = title;
        this.openWidth = openWidth;
        this.openHeight = openHeight;
        this.font = Minecraft.getInstance().font;
    }

    protected void registerElements(Consumer<AbstractWidget> widgetRegistrar) { }

    protected void repositionElements() { }

    protected final Slot addSlot(Slot slot) {
        if (slot instanceof ToggleableSlot toggleable) {
            addStateListener(toggleable::setActive);
            return slot;
        } else {
            throw new IllegalArgumentException("Not a toggleable slot: " + slot);
        }
    }

    protected final void addStateListener(StateListener listener) {
        stateListeners.add(listener);
    }

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, getX(), getY(), getWidth(), getHeight());

        int iconX = switch (owner.side) {
            case LEFT -> getRight() - PADDING - ICON_SIZE;
            case RIGHT -> getX() + PADDING;
        };
        icon.extract(graphics, iconX, getY() + PADDING);

        if (open) {
            int titleX = switch (owner.side) {
                case LEFT -> getX() + PADDING;
                case RIGHT -> getX() + HEADER_SIZE;
            };
            graphics.text(font, title, titleX, getY() + TITLE_Y_OFFSET, 0xFF404040, false);

            extractContentRenderState(graphics, mouseX, mouseY, partialTick);
        } else if (isMouseOver(mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(title, mouseX, mouseY);
        }
    }

    protected abstract void extractContentRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick);

    public final boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!isMouseOver(event.x(), event.y())) {
            return false;
        }
        if (onClickIcon(event)) {
            return true;
        }
        return open && onClickContent(event, doubleClick);
    }

    private boolean onClickIcon(MouseButtonEvent event) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || event.y() < getY() || event.y() >= getY() + HEADER_SIZE) {
            return false;
        }

        int x = switch (owner.side) {
            case LEFT -> getRight() - HEADER_SIZE;
            case RIGHT -> getX();
        };
        if (event.x() >= x && event.x() < x + HEADER_SIZE) {
            setOpen(!open);
            playButtonClickSound();
            return true;
        }
        return false;
    }

    protected boolean onClickContent(MouseButtonEvent event, boolean doubleClick) {
        return false;
    }

    public final void setOpen(boolean open) {
        if (open != this.open) {
            this.open = open;
            updateState();
            owner.onTabStateChanged(this, open);
        }
    }

    private void updateState() {
        if (open) {
            setSize(openWidth, openHeight);
        } else {
            setSize(HEADER_SIZE, HEADER_SIZE);
        }
        for (StateListener listener : stateListeners) {
            listener.onStateChanged(open);
        }
    }

    final void registerElementsInternal(Consumer<AbstractWidget> widgetRegistrar) {
        registerElements(widgetRegistrar.andThen(widget ->
                addStateListener(open -> widget.visible = open)
        ));
        updateState();
    }

    public final Rect2i getArea() {
        return area;
    }

    @Override
    public final void setX(int x) {
        super.setX(x);
        area.setX(x);
        repositionElements();
    }

    @Override
    public final void setY(int y) {
        super.setY(y);
        area.setY(y);
        repositionElements();
    }

    @Override
    public final void setWidth(int width) {
        super.setWidth(width);
        area.setWidth(width);
    }

    @Override
    public final void setHeight(int height) {
        super.setHeight(height);
        area.setHeight(height);
    }

    public final void setSize(int width, int height) {
        setWidth(width);
        setHeight(height);
    }

    @FunctionalInterface
    protected interface StateListener {
        void onStateChanged(boolean open);
    }

    protected sealed interface TabIcon {
        void extract(GuiGraphicsExtractor graphics, int x, int y);

        record Sprite(Identifier sprite) implements TabIcon {
            @Override
            public void extract(GuiGraphicsExtractor graphics, int x, int y) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, ICON_SIZE, ICON_SIZE);
            }
        }

        record Item(ItemStack stack) implements TabIcon {
            @Override
            public void extract(GuiGraphicsExtractor graphics, int x, int y) {
                graphics.fakeItem(stack, x, y);
            }
        }
    }
}
