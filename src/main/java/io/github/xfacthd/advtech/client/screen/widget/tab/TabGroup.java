package io.github.xfacthd.advtech.client.screen.widget.tab;

import io.github.xfacthd.advtech.client.screen.machine.AbstractMachineMenuScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class TabGroup implements Iterable<AbstractTabWidget>, Renderable {
    final AbstractMachineMenuScreen<?, ?> owner;
    private final Consumer<AbstractWidget> widgetRegistrar;
    final TabSide side;
    private final List<AbstractTabWidget> tabs = new ArrayList<>();
    private boolean handlingStateChange = false;

    public TabGroup(AbstractMachineMenuScreen<?, ?> owner, Consumer<AbstractWidget> widgetRegistrar, TabSide side) {
        this.owner = owner;
        this.widgetRegistrar = widgetRegistrar;
        this.side = side;
    }

    public void addTab(Function<TabGroup, AbstractTabWidget> factory) {
        AbstractTabWidget tab = factory.apply(this);
        tabs.add(tab);
        tab.registerElementsInternal(widgetRegistrar);
    }

    public void repositionElements() {
        int screenX = owner.getLeftPos();
        int screenWidth = owner.getImageWidth();
        int y = owner.getTopPos();
        for (AbstractTabWidget tab : tabs) {
            int x = side.posFunc.get(screenX, screenWidth, tab.getWidth());
            tab.setPosition(x, y);
            y += tab.getHeight();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        for (AbstractTabWidget tab : tabs) {
            tab.extractRenderState(graphics);
        }
    }

    int relativeX(int x) {
        return x - owner.getLeftPos();
    }

    int relativeY(int y) {
        return y - owner.getTopPos();
    }

    public void collectExtraAreas(Consumer<Rect2i> consumer) {
        for (AbstractTabWidget tab : tabs) {
            consumer.accept(tab.getArea());
        }
    }

    void onTabStateChanged(AbstractTabWidget tab, boolean open) {
        if (handlingStateChange) {
            return;
        }

        handlingStateChange = true;
        if (open) {
            for (AbstractTabWidget otherTab : tabs) {
                if (otherTab != tab) {
                    otherTab.setOpen(false);
                }
            }
        }
        repositionElements();
        handlingStateChange = false;
    }

    @Override
    public Iterator<AbstractTabWidget> iterator() {
        return tabs.iterator();
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (AbstractTabWidget tab : tabs) {
            if (tab.isMouseOver(event.x(), event.y())) {
                return tab.mouseClicked(event, doubleClick);
            }
        }
        return false;
    }

    public enum TabSide {
        LEFT((screenX, _, tabWidth) -> screenX - tabWidth),
        RIGHT((screenX, screenWidth, _) -> screenX + screenWidth);

        private final PositionFunction posFunc;

        TabSide(PositionFunction posFunc) {
            this.posFunc = posFunc;
        }

        @FunctionalInterface
        private interface PositionFunction {
            int get(int ownerX, int ownerWidth, int elementWidth);
        }
    }
}
