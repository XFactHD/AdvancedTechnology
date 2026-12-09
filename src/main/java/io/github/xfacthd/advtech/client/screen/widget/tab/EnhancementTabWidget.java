package io.github.xfacthd.advtech.client.screen.widget.tab;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementAccess;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.menu.sync.EnhancementSynchronizer;
import io.github.xfacthd.advtech.common.network.payload.serverbound.ServerboundMenuRemoveEnhancementPayload;
import io.github.xfacthd.advtech.common.util.Utils;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public final class EnhancementTabWidget extends AbstractTabWidget {
    public static final Component TITLE = Utils.translate("screen", "tab.enhancements.title");
    private static final TabIcon ICON = new TabIcon.Sprite(Utils.id("tab/enhancements/icon"));
    private static final Identifier LIST_BACKGROUND = Utils.id("tab/enhancements/list_background");
    private static final Identifier ENTRY = Utils.id("tab/enhancements/entry");
    private static final Identifier ENTRY_HIGHLIGHTED = Utils.id("tab/enhancements/entry_highlighted");
    private static final Identifier ENTRY_SELECTED = Utils.id("tab/enhancements/entry_selected");
    private static final Identifier SLOT_BACKGROUND = Utils.defaultId("container/slot");
    private static final Identifier ARROW_INSTALL = Utils.id("tab/enhancements/arrow_install");
    private static final Identifier ARROW_INSTALL_PROGRESS = Utils.id("tab/enhancements/arrow_install_progress");
    private static final Identifier ARROW_REMOVE = Utils.id("tab/enhancements/arrow_remove");
    private static final Identifier ARROW_REMOVE_HIGHLIGHTED = Utils.id("tab/enhancements/arrow_remove_highlighted");
    private static final Identifier CROSS = Utils.defaultId("container/beacon/cancel");
    public static final String INSTALLED_COUNT = Utils.translationKey("label", "screen.machine.enhancements.entry.count");
    private static final int LIST_BORDER = 1;
    private static final int ENTRY_WIDTH = 100;
    private static final int ENTRY_HEIGHT = 18;
    private static final int ENTRY_ICON_SIZE = 16;
    private static final int ENTRY_ICON_PADDING = (ENTRY_HEIGHT - ENTRY_ICON_SIZE) / 2;
    private static final int ENTRY_NAME_X = ENTRY_ICON_SIZE + (ENTRY_ICON_PADDING * 2);
    private static final int ENTRY_NAME_Y = Math.ceilDiv(ENTRY_HEIGHT - (LINE_HEIGHT / 2 * 3), 2);
    private static final int LIST_INNER_HEIGHT = Enhancement.MAX_SLOTS * ENTRY_HEIGHT;
    private static final int LIST_WIDTH = ENTRY_WIDTH + (LIST_BORDER * 2);
    private static final int LIST_HEIGHT = LIST_INNER_HEIGHT + (LIST_BORDER * 2);
    private static final int WIDTH = LIST_WIDTH + (PADDING * 2);
    private static final int HEIGHT = HEADER_SIZE + LIST_HEIGHT + AbstractContainerMenu.SLOT_SIZE + (PADDING * 2);
    private static final int INSTALL_SLOT_X = PADDING + 1;
    private static final int REMOVE_SLOT_X = WIDTH - PADDING - AbstractContainerMenu.SLOT_SIZE - 1;
    private static final int SLOT_Y = HEIGHT - PADDING - AbstractContainerMenu.SLOT_SIZE - 1;
    private static final int ARROW_WIDTH = 22;
    private static final int ARROW_HEIGHT = 19;
    private static final int CROSS_SIZE = 18;
    private static final int INSTALL_ARROW_X = INSTALL_SLOT_X + AbstractContainerMenu.SLOT_SIZE + 1;
    private static final int REMOVE_ARROW_X = REMOVE_SLOT_X - ARROW_WIDTH - 1;
    private static final int ARROW_Y = SLOT_Y - 2;
    private static final int CROSS_X = INSTALL_SLOT_X + AbstractContainerMenu.SLOT_SIZE + 2;
    private static final int CROSS_Y = SLOT_Y - 1;

    private final AbstractMachineMenu<?> menu;
    private final EnhancementAccess enhancements;
    private final DataSlot progressSlot;
    private final Slot enhancementInstallSlot;
    private final Slot enhancementRemoveSlot;
    private final TextureAtlas itemAtlas;
    private int installSlotX;
    private int removeSlotX;
    private int slotY;
    @Nullable
    private Enhancement hoveredEntry;
    @Nullable
    private Enhancement selectedEntry;

    public EnhancementTabWidget(TabGroup owner, AbstractMachineMenu<?> menu) {
        super(owner, ICON, TITLE, WIDTH, HEIGHT);
        this.menu = menu;
        EnhancementSynchronizer synchronizer = Objects.requireNonNull(menu.getEnhancements());
        this.enhancements = synchronizer.asAccess();
        this.progressSlot = synchronizer.getInstallProgress();
        IntIntPair slots = Objects.requireNonNull(menu.getEnhancementSlots());
        this.enhancementInstallSlot = addSlot(menu.getSlot(slots.firstInt()));
        this.enhancementRemoveSlot = addSlot(menu.getSlot(slots.secondInt()));
        this.itemAtlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.ITEMS);
        addStateListener(open -> {
            if (!open) {
                hoveredEntry = null;
                selectedEntry = null;
            }
            owner.owner.updateSlotWidgets();
        });
    }

    @Override
    protected void repositionElements() {
        installSlotX = getX() + INSTALL_SLOT_X;
        removeSlotX = getX() + REMOVE_SLOT_X;
        slotY = getY() + SLOT_Y;

        enhancementInstallSlot.x = owner.relativeX(installSlotX + 1);
        enhancementInstallSlot.y = owner.relativeY(slotY + 1);
        enhancementRemoveSlot.x = owner.relativeX(removeSlotX + 1);
        enhancementRemoveSlot.y = owner.relativeY(slotY + 1);
    }

    @Override
    protected void extractContentRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_BACKGROUND, installSlotX, slotY, AbstractContainerMenu.SLOT_SIZE, AbstractContainerMenu.SLOT_SIZE);
        graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_BACKGROUND, removeSlotX, slotY, AbstractContainerMenu.SLOT_SIZE, AbstractContainerMenu.SLOT_SIZE);

        graphics.blitSprite(GuiPipeline.TEXTURED, LIST_BACKGROUND, getX() + PADDING, getY() + HEADER_SIZE, LIST_WIDTH, LIST_HEIGHT);
        int entryX = getX() + PADDING + LIST_BORDER;
        int entryY = getY() + HEADER_SIZE + LIST_BORDER;
        hoveredEntry = null;
        for (Enhancement enhancement : enhancements.keySet()) {
            Identifier entryTexture;
            boolean hovered = graphics.mouseX() >= entryX && graphics.mouseX() < entryX + ENTRY_WIDTH && graphics.mouseY() >= entryY && graphics.mouseY() < entryY + ENTRY_HEIGHT;
            if (enhancement == selectedEntry) {
                entryTexture = ENTRY_SELECTED;
            } else if (hovered) {
                entryTexture = ENTRY_HIGHLIGHTED;
            } else {
                entryTexture = ENTRY;
            }
            if (hovered) {
                hoveredEntry = enhancement;
            }
            graphics.blitSprite(GuiPipeline.TEXTURED, entryTexture, entryX, entryY, ENTRY_WIDTH, ENTRY_HEIGHT);

            TextureAtlasSprite sprite = itemAtlas.getSprite(enhancement.getItemSprite());
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, entryX + ENTRY_ICON_PADDING, entryY + ENTRY_ICON_PADDING, ENTRY_ICON_SIZE, ENTRY_ICON_SIZE);

            graphics.pose().pushMatrix();
            {
                graphics.pose().translate(entryX + ENTRY_NAME_X, entryY + ENTRY_NAME_Y);
                graphics.pose().scale(.5F);
                graphics.text(font, enhancement.getDisplayName(), 0, 0, 0xFFFFFFFF);
                graphics.text(font, Component.translatable(INSTALLED_COUNT, enhancements.getCount(enhancement), enhancement.getMaxCount()), 0, LINE_HEIGHT, CommonColors.BLACK, false);
                //graphics.text(font, , 0, LINE_HEIGHT * 2, CommonColors.BLACK, false); // TODO: display effect induced by the enhancement
            }
            graphics.pose().popMatrix();

            entryY += ENTRY_HEIGHT;
        }
        if (hoveredEntry != null) {
            List<FormattedCharSequence> lines = List.of(hoveredEntry.getDisplayName().getVisualOrderText(), hoveredEntry.getDescription().getVisualOrderText());
            graphics.setTooltipForNextFrame(lines, graphics.mouseX(), graphics.mouseY());
        }
        if (selectedEntry != null && !enhancements.keySet().contains(selectedEntry)) {
            selectedEntry = null;
        }

        graphics.blitSprite(GuiPipeline.TEXTURED, ARROW_INSTALL, getX() + INSTALL_ARROW_X, getY() + ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT);
        int progress = progressSlot.get();
        if (progress > 0) {
            float mult = progress / (float) AbstractMachineMenu.ENHANCEMENT_INSTALL_TICKS;
            int width = Math.round(ARROW_WIDTH * mult);
            graphics.blitSprite(GuiPipeline.TEXTURED, ARROW_INSTALL_PROGRESS, ARROW_WIDTH, ARROW_HEIGHT, 0, 0, getX() + INSTALL_ARROW_X, getY() + ARROW_Y, width, ARROW_HEIGHT);
        } else if (progress == EnhancementSynchronizer.INSTALL_PROGRESS_ERROR) {
            graphics.blitSprite(GuiPipeline.TEXTURED, CROSS, getX() + CROSS_X, getY() + CROSS_Y, CROSS_SIZE, CROSS_SIZE);
        }

        Identifier removeArrow;
        if (selectedEntry != null && isMouseOver(getX() + REMOVE_ARROW_X, getY() + ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT, graphics.mouseX(), graphics.mouseY())) {
            removeArrow = ARROW_REMOVE_HIGHLIGHTED;
        } else {
            removeArrow = ARROW_REMOVE;
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, removeArrow, getX() + REMOVE_ARROW_X, getY() + ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT);
    }

    @Override
    protected boolean onClickContent(MouseButtonEvent event, boolean doubleClick) {
        if (hoveredEntry != null && selectedEntry != hoveredEntry && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            selectedEntry = hoveredEntry;
            playButtonClickSound();
            return true;
        }
        if (selectedEntry != null && isMouseOver(getX() + REMOVE_ARROW_X, getY() + ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT, event.x(), event.y())) {
            ClientPacketDistributor.sendToServer(new ServerboundMenuRemoveEnhancementPayload(menu.containerId, selectedEntry));
            playButtonClickSound();
            return true;
        }
        return false;
    }
}
