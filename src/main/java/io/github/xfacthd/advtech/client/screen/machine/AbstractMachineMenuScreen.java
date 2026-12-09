package io.github.xfacthd.advtech.client.screen.machine;

import com.google.common.collect.Iterables;
import io.github.xfacthd.advtech.client.screen.widget.tab.AbstractTabWidget;
import io.github.xfacthd.advtech.client.screen.widget.tab.EnhancementTabWidget;
import io.github.xfacthd.advtech.client.screen.widget.tab.SideConfigTabWidget;
import io.github.xfacthd.advtech.client.screen.widget.tab.TabGroup;
import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideAccess;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.menu.machine.MachineMenuDefinition;
import io.github.xfacthd.advtech.common.menu.sync.SideConfigSynchronizer;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public abstract class AbstractMachineMenuScreen<B extends MachineBlockEntity, M extends AbstractMachineMenu<B>> extends AbstractContainerScreen<M> {
    private static final Identifier SLOT_IO = Utils.id("slot_io_overlay");
    private static final int SLOT_IO_SIZE = 20;
    private static final int SLOT_IO_OFFSET = 2;

    private final MachineMenuDefinition<B, ?> definition;
    private final Identifier background;
    protected final TabGroup tabsLeft = new TabGroup(this, this::addRenderableWidget, TabGroup.TabSide.LEFT);
    protected final TabGroup tabsRight = new TabGroup(this, this::addRenderableWidget, TabGroup.TabSide.RIGHT);
    private final Map<SideAccess, Slot> slotsByType = new EnumMap<>(SideAccess.class);

    protected AbstractMachineMenuScreen(M menu, Inventory inventory, Identifier background, Component title) {
        MachineMenuDefinition<B, ?> definition = menu.getDefinition();
        super(menu, inventory, title, definition.getWidth(), definition.getHeight());
        this.definition = definition;
        this.background = background;
    }

    @Override
    protected final void init() {
        super.init();
        registerElements();
        repositionElements();
    }

    protected void registerElements() {
        if (menu.getEnhancements() != null) {
            tabsRight.addTab(group -> new EnhancementTabWidget(group, menu));
        }
        if (definition.getSideConfig().isDefaultTab()) {
            tabsRight.addTab(group -> new SideConfigTabWidget(group, menu));
        }
    }

    protected final void addMachineSlot(Slot slot, SideAccess type) {
        if (type == SideAccess.NONE || type == SideAccess.INPUT_ALL || type == SideAccess.OUTPUT_ALL) {
            throw new IllegalArgumentException("Cannot register slot for type " + type);
        }
        if (slotsByType.putIfAbsent(type, slot) != null) {
            throw new IllegalArgumentException("Duplicate slot registration for type " + type);
        }
    }

    protected final void addRenderableOnly(Renderable renderable) {
        renderables.add(renderable);
    }

    @Override
    protected void repositionElements() {
        leftPos = (width - imageWidth) / 2;
        topPos = (height - imageHeight) / 2;

        tabsLeft.repositionElements();
        tabsRight.repositionElements();
    }

    @Override
    public void updateSlotWidgets() {
        super.updateSlotWidgets();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        graphics.blit(GuiPipeline.TEXTURED, background, leftPos, topPos, 0, 0, getImageWidth(), getImageHeight(), BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);

        SideConfigSynchronizer sideConfig = menu.getSideConfig();
        if (sideConfig != null) {
            for (Map.Entry<SideAccess, Slot> entry : slotsByType.entrySet()) {
                Slot slot = entry.getValue();
                if (!slot.isActive()) {
                    continue;
                }
                SideAccess configType = sideConfig.findCompatibleConfig(entry.getKey());
                if (configType != null) {
                    int slotX = getLeftPos() + slot.x - SLOT_IO_OFFSET;
                    int slotY = getTopPos() + slot.y - SLOT_IO_OFFSET;
                    graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_IO, slotX, slotY, SLOT_IO_SIZE, SLOT_IO_SIZE, configType.getTintColor());
                }
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        tabsLeft.extractRenderState(graphics);
        tabsRight.extractRenderState(graphics);
        super.extractRenderState(graphics);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (tabsLeft.mouseClicked(event, doubleClick) || tabsRight.mouseClicked(event, doubleClick)) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected boolean hasClickedOutside(double mx, double my) {
        if (!super.hasClickedOutside(mx, my)) {
            return false;
        }
        for (AbstractTabWidget tab : Iterables.concat(tabsLeft, tabsRight)) {
            if (tab.isMouseOver(mx, my)) {
                return false;
            }
        }
        return true;
    }

    public void collectExtraAreas(Consumer<Rect2i> consumer) {
        tabsLeft.collectExtraAreas(consumer);
        tabsRight.collectExtraAreas(consumer);
    }
}
