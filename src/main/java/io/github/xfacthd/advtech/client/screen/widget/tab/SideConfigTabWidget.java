package io.github.xfacthd.advtech.client.screen.widget.tab;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.Side;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.menu.sync.SideConfigSynchronizer;
import io.github.xfacthd.advtech.common.network.payload.serverbound.ServerboundMenuSwitchSideAccessPayload;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.Map;
import java.util.Objects;

public final class SideConfigTabWidget extends AbstractTabWidget {
    public static final Component TITLE = Utils.translate("screen", "tab.side_config.title");
    private static final TabIcon ICON = new TabIcon.Sprite(Utils.id("tab/side_config/icon"));
    private static final Identifier GRID_TEXTURE = Utils.id("tab/side_config/grid_default");
    private static final Identifier PORT_TEXTURE = Utils.id("block/machine/port_overlay");
    private static final int WIDTH = 90;
    private static final int HEIGHT = 95;
    private static final int PORT_INNER_SIZE = 16;
    private static final int PORT_BORDER = 2;
    private static final int PORT_SIZE = PORT_INNER_SIZE + (PORT_BORDER * 2);
    private static final int GRID_PADDING = 1;
    private static final int PORT_DIST = PORT_SIZE + GRID_PADDING;
    private static final int GRID_SIZE = PORT_SIZE * 3 + GRID_PADDING * 2;
    private static final int GRID_X = (WIDTH - GRID_SIZE) / 2;
    private static final int GRID_Y = HEADER_SIZE;
    public static final String SIDE_TOOLTIP = Utils.translationKey("screen", "side_config.tooltip.side");
    public static final String SIDE_TOOLTIP_FRONT = Utils.translationKey("screen", "side_config.tooltip.side_front");
    private static final Map<Side, PortCoord> PORT_COORDS = Util.makeEnumMap(Side.class, side -> switch (side) {
        case BOTTOM -> new PortCoord(GRID_X + PORT_DIST,       GRID_Y + (PORT_DIST * 2));
        case TOP ->    new PortCoord(GRID_X + PORT_DIST,       GRID_Y);
        case FRONT ->  new PortCoord(GRID_X + PORT_DIST,       GRID_Y + PORT_DIST);
        case BACK ->   new PortCoord(GRID_X + (PORT_DIST * 2), GRID_Y + (PORT_DIST * 2));
        case LEFT ->   new PortCoord(GRID_X,                   GRID_Y + PORT_DIST);
        case RIGHT ->  new PortCoord(GRID_X + (PORT_DIST * 2), GRID_Y + PORT_DIST);
    });
    private static final Side[] SIDES = Side.values();

    private final AbstractMachineMenu<?> menu;
    private final SideConfigSynchronizer sideConfig;
    private final Side frontSide;
    private final PortCoord frontCoords;
    private final TextureAtlasSprite frontSprite;
    private final TextureAtlasSprite portSprite;

    public SideConfigTabWidget(TabGroup owner, AbstractMachineMenu<?> menu) {
        super(owner, ICON, TITLE, WIDTH, HEIGHT);
        this.menu = menu;
        this.sideConfig = Objects.requireNonNull(menu.getSideConfig());
        Machine machine = menu.getDefinition().getMachine();
        this.frontSide = machine.isRotatable() ? Side.FRONT : Side.TOP;
        this.frontCoords = PORT_COORDS.get(frontSide);
        TextureAtlas blockAtlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
        Identifier frontTexture = machine.getFrontTexture();
        this.frontSprite = blockAtlas.getSprite(frontTexture);
        this.portSprite = blockAtlas.getSprite(PORT_TEXTURE);
    }

    @Override
    protected void extractContentRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, GRID_TEXTURE, getX() + GRID_X, getY() + GRID_Y, GRID_SIZE, GRID_SIZE);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, frontSprite, getX() + frontCoords.innerX(), getY() + frontCoords.innerY(), PORT_INNER_SIZE, PORT_INNER_SIZE);

        Direction facing = sideConfig.getFacing();
        for (Side side : SIDES) {
            PortCoord coords = PORT_COORDS.get(side);
            int x = getX() + coords.innerX();
            int y = getY() + coords.innerY();
            if (isMouseOver(x, y, PORT_INNER_SIZE, PORT_INNER_SIZE, mouseX, mouseY)) {
                Component text;
                Component dirText = Utils.translateDirection(side.map(facing));
                if (side == frontSide) {
                    text = Component.translatable(SIDE_TOOLTIP_FRONT, side.getDisplayName(), dirText);
                } else {
                    text = Component.translatable(SIDE_TOOLTIP, side.getDisplayName(), dirText, sideConfig.get(side).getDisplayName());
                }
                graphics.setTooltipForNextFrame(text, mouseX, mouseY);
            }
            if (side != frontSide) {
                int color = sideConfig.get(side).getTintColor();
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, portSprite, x, y, PORT_INNER_SIZE, PORT_INNER_SIZE, color);
            }
        }
    }

    @Override
    public boolean onClickContent(MouseButtonEvent event, boolean doubleClick) {
        boolean right = event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT && !right) {
            return false;
        }

        for (Map.Entry<Side, PortCoord> entry : PORT_COORDS.entrySet()) {
            if (entry.getValue().isMouseOver(getX(), getY(), (int) event.x(), (int) event.y())) {
                handlePortClick(entry.getKey(), right);
                return true;
            }
        }
        return false;
    }

    private void handlePortClick(Side side, boolean right) {
        boolean shift = Minecraft.getInstance().hasShiftDown();
        ServerboundMenuSwitchSideAccessPayload.Mode mode;
        if (side == frontSide) {
            if (!shift) {
                return;
            }
            mode = ServerboundMenuSwitchSideAccessPayload.Mode.RESET_ALL;
        } else if (shift) {
            mode = ServerboundMenuSwitchSideAccessPayload.Mode.RESET_SPECIFIC;
        } else if (right) {
            mode = ServerboundMenuSwitchSideAccessPayload.Mode.CYCLE_BACKWARD;
        } else {
            mode = ServerboundMenuSwitchSideAccessPayload.Mode.CYCLE_FORWARD;
        }
        ClientPacketDistributor.sendToServer(new ServerboundMenuSwitchSideAccessPayload(menu.containerId, mode, side));
        playButtonClickSound();
    }

    private record PortCoord(int x, int y) {
        int innerX() {
            return x + PORT_BORDER;
        }

        int innerY() {
            return y + PORT_BORDER;
        }

        boolean isMouseOver(int tabX, int tabY, int mouseX, int mouseY) {
            int minX = tabX + x;
            int minY = tabY + y;
            return mouseX >= minX && mouseX < minX + PORT_SIZE && mouseY >= minY && mouseY < minY + PORT_SIZE;
        }
    }
}
