package de.joernott.yacc.client;

import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.menu.CopycatMenu;
import de.joernott.yacc.skin.Skin;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The screen of {@link CopycatMenu}, drawn without textures of its own. */
public class CopycatScreen extends AbstractContainerScreen<CopycatMenu> {
    private static final int BACKGROUND = 0xFFC6C6C6;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int DARK = 0xFF555555;
    private static final int SLOT = 0xFF8B8B8B;
    private static final int TEXT = 0xFF404040;

    private final List<Button> rotateButtons = new ArrayList<>();
    private final List<Button> textureButtons = new ArrayList<>();
    private Button facingButton;
    /** The link: the first skin covers all faces (sprint 17). */
    private ToggleButton linkButton;
    /** The hinge style of doors (sprint 19), null for other blocks. */
    private Button hingeButton;
    /** The anchor of roofs (sprint 21), null for other blocks. */
    private Button anchorButton;
    /** The figure of weather vanes (sprint 22), null for other blocks. */
    private Button figureButton;
    /** The filter settings, next to the skin slot of filter blocks (task 13.10). */
    private final FilterPanel filterPanel;

    public CopycatScreen(CopycatMenu menu, Inventory inventory, Component title) {
        //? if >=26.1 {
        /*super(menu, inventory, title, width(menu), height(menu));
        *///?} else {
        super(menu, inventory, title);
        imageWidth = width(menu);
        imageHeight = height(menu);
        //?}
        if (menu.entity() instanceof de.joernott.yacc.blockentity.FilterBlockEntity filter
                && net.minecraft.client.Minecraft.getInstance().player != null) {
            filterPanel = new FilterPanel(filter, filter.mayEdit(net.minecraft.client.Minecraft.getInstance().player));
        } else {
            filterPanel = null;
        }
        inventoryLabelY = CopycatMenu.INVENTORY_Y - 11;
    }

    @Override
    protected void init() {
        super.init();
        rotateButtons.clear();
        textureButtons.clear();
        facingButton = addRenderableWidget(Button.builder(Component.empty(), b -> click(CopycatMenu.BUTTON_ROTATE_BLOCK))
                .bounds(leftPos + 176 - 82, topPos + 18, 76, 14)
                .tooltip(Tooltip.create(Component.translatable("yacc.dialog.facing.tooltip")))
                .build());
        if (filterPanel != null) {
            filterPanel.init(this::addRenderableWidget, font, leftPos + 176 + 8, topPos + 6);
        }
        CopycatBlockEntity linked = menu.entity();
        linkButton = addRenderableWidget(new ToggleButton(
                leftPos + LINK_X, topPos + LINK_Y, LINK_WIDTH, LINK_HEIGHT, Component.empty(),
                linked != null && linked.linked(), b -> click(CopycatMenu.BUTTON_LINK)));
        linkButton.setTooltip(Tooltip.create(Component.translatable("yacc.dialog.link.tooltip")));
        hingeButton = null;
        anchorButton = null;
        figureButton = null;
        if (linked != null && linked.getBlockState().getBlock() instanceof de.joernott.yacc.block.WeatherVaneBlock) {
            figureButton = addRenderableWidget(Button.builder(Component.empty(), b -> click(CopycatMenu.BUTTON_FIGURE))
                    .bounds(leftPos + 176 - 82, topPos + 33, 76, 14)
                    .tooltip(Tooltip.create(Component.translatable("yacc.dialog.figure.tooltip")))
                    .build());
        }
        if (linked != null && CopycatMenu.hasAnchor(linked.getBlockState())) {
            anchorButton = addRenderableWidget(Button.builder(Component.empty(), b -> click(CopycatMenu.BUTTON_ANCHOR))
                    .bounds(leftPos + 176 - 82, topPos + 33, 76, 14)
                    .tooltip(Tooltip.create(Component.translatable("yacc.dialog.anchor.tooltip")))
                    .build());
        }
        if (linked != null && linked.getBlockState().getBlock() instanceof de.joernott.yacc.block.DoorBlock) {
            hingeButton = addRenderableWidget(Button.builder(
                            Component.empty(), b -> click(CopycatMenu.BUTTON_HINGE_STYLE))
                    .bounds(leftPos + 176 - 82, topPos + 33, 76, 14)
                    .tooltip(Tooltip.create(Component.translatable("yacc.dialog.hinge_style.tooltip")))
                    .build());
        }
        List<SkinSlot> slots = menu.skinSlots();
        int spacing = CopycatMenu.slotSpacing(slots.size());
        int left = leftPos + 88 - (spacing * slots.size()) / 2;
        // Narrower buttons when the slots are close together
        int button = spacing >= 28 ? 13 : 11;
        for (int i = 0; i < slots.size(); i++) {
            int x = left + i * spacing + (spacing - 2 * button) / 2;
            int y = topPos + CopycatMenu.SLOTS_Y + 21;
            int rotate = 1 + 2 * i;
            int texture = 2 + 2 * i;
            rotateButtons.add(addRenderableWidget(Button.builder(Component.literal("↻"), b -> click(rotate))
                    .bounds(x, y, button, 13)
                    .tooltip(Tooltip.create(Component.translatable("yacc.dialog.rotate.tooltip")))
                    .build()));
            textureButtons.add(addRenderableWidget(Button.builder(Component.empty(), b -> click(texture))
                    .bounds(x + button, y, button, 13)
                    .tooltip(Tooltip.create(Component.translatable("yacc.dialog.texture.tooltip")))
                    .build()));
        }
    }

    /** While the entity list of a filter has the focus, keys go to it (E would close the dialog). */
    //? if >=1.21.9 {
    /*@Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int key = event.key();
        if (filterPanel != null) {
            if (filterPanel.keyPressed(key)) {
                return true;
            }
            if (key != 256 && getFocused() instanceof net.minecraft.client.gui.components.EditBox box && box.isFocused()) {
                return box.keyPressed(event) || box.canConsumeInput();
            }
        }
        return super.keyPressed(event);
    }
    *///?} else {
    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (filterPanel != null) {
            if (filterPanel.keyPressed(key)) {
                return true;
            }
            if (key != 256 && getFocused() instanceof net.minecraft.client.gui.components.EditBox box && box.isFocused()) {
                return box.keyPressed(key, scanCode, modifiers) || box.canConsumeInput();
            }
        }
        return super.keyPressed(key, scanCode, modifiers);
    }
    //?}

    @Override
    public void removed() {
        if (filterPanel != null) {
            filterPanel.close();
        }
        super.removed();
    }

    private void click(int button) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
    }

    /** The width of the dialog: wider with the filter settings (task 13.10). */
    private static int width(CopycatMenu menu) {
        return hasFilter(menu) ? 176 + 8 + FilterPanel.WIDTH + 6 : 176;
    }

    private static int height(CopycatMenu menu) {
        return hasFilter(menu) ? Math.max(196, FilterPanel.HEIGHT + 12) : 196;
    }

    private static boolean hasFilter(CopycatMenu menu) {
        return menu.entity() instanceof de.joernott.yacc.blockentity.FilterBlockEntity
                && net.minecraft.client.Minecraft.getInstance().player != null;
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    *///?} else {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    //?}
        updateButtons();
        super.render(graphics, mouseX, mouseY, partialTick);
        drawLinkIcon(graphics);
        //? if <26.1
        renderTooltip(graphics, mouseX, mouseY);
    }

    private void updateButtons() {
        CopycatBlockEntity entity = menu.entity();
        if (entity == null) {
            return;
        }
        BlockState state = entity.getBlockState();
        facingButton.visible = state.hasProperty(HorizontalDirectionalBlock.FACING);
        if (facingButton.visible) {
            facingButton.setMessage(Component.translatable(
                    "yacc.dialog.facing",
                    Component.translatable("yacc.direction."
                            + state.getValue(HorizontalDirectionalBlock.FACING).getSerializedName())));
        }
        linkButton.setOn(entity.linked());
        if (figureButton != null && state.getBlock() instanceof de.joernott.yacc.block.WeatherVaneBlock vane) {
            figureButton.setMessage(Component.translatable(
                    "yacc.dialog.figure", Component.translatable("yacc.figure." + vane.figure().id())));
        }
        if (anchorButton != null && state.hasProperty(de.joernott.yacc.block.RoofBlock.ANCHOR)) {
            anchorButton.setMessage(Component.translatable(state.getValue(de.joernott.yacc.block.RoofBlock.ANCHOR)
                    ? "yacc.dialog.anchor.on"
                    : "yacc.dialog.anchor.off"));
        }
        if (hingeButton != null
                && state.getBlock() instanceof de.joernott.yacc.block.DoorBlock
                && entity.getLevel() != null) {
            hingeButton.setMessage(Component.translatable(
                    "yacc.dialog.hinge_style",
                    Component.translatable("yacc.hinge_style."
                            + de.joernott.yacc.block.DoorBlock.hingeStyle(entity.getLevel(), entity.getBlockPos())
                                    .getSerializedName())));
        }
        List<SkinSlot> slots = menu.skinSlots();
        for (int i = 0; i < slots.size(); i++) {
            boolean active = !entity.inactive(i);
            rotateButtons.get(i).active = active;
            textureButtons.get(i).active = active;
            Skin skin = entity.skin(slots.get(i).id());
            textureButtons.get(i).setMessage(Component.translatable(
                    skin.alternate() ? "yacc.dialog.texture.alternate" : "yacc.dialog.texture.natural"));
        }
    }

    //? if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
    *///?} else {
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
    //?}
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, BACKGROUND);
        graphics.fill(x, y, x + imageWidth, y + 1, LIGHT);
        graphics.fill(x, y, x + 1, y + imageHeight, LIGHT);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, DARK);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, DARK);
        for (var slot : menu.slots) {
            slotBackground(graphics, x + slot.x - 1, y + slot.y - 1);
            if (!slot.isActive()) {
                // Greyed out: the first skin covers these faces (sprint 17)
                graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, INACTIVE);
            }
        }
    }

    /** Position and size of the link button, above the skin slots. */
    private static final int LINK_X = 8;
    private static final int LINK_Y = 20;
    private static final int LINK_WIDTH = 24;
    private static final int LINK_HEIGHT = 14;
    /** The grey over slots that the first skin covers. */
    private static final int INACTIVE = 0xA0707070;

    /** Two chain links on the link button, drawn with rectangles (the same on all Minecraft versions). */
    private void drawLinkIcon(GuiGraphics graphics) {
        int color = linkButton.isOn() ? 0xFFFFFFFF : 0xFFA0A0A0;
        int x = leftPos + LINK_X + 4;
        int y = topPos + LINK_Y + 4;
        chainLink(graphics, x, y, color);
        chainLink(graphics, x + 7, y, color);
    }

    private static void chainLink(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x + 1, y, x + 8, y + 1, color);
        graphics.fill(x + 1, y + 5, x + 8, y + 6, color);
        graphics.fill(x, y + 1, x + 1, y + 5, color);
        graphics.fill(x + 8, y + 1, x + 9, y + 5, color);
    }

    private static void slotBackground(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, SLOT);
        graphics.fill(x, y, x + 17, y + 1, DARK);
        graphics.fill(x, y, x + 1, y + 17, DARK);
        graphics.fill(x + 1, y + 17, x + 18, y + 18, LIGHT);
        graphics.fill(x + 17, y + 1, x + 18, y + 18, LIGHT);
    }

    //? if >=26.1 {
    /*@Override
    protected void extractLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    *///?} else {
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    //?}
        graphics.drawString(font, title, titleLabelX, titleLabelY, TEXT, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, TEXT, false);
        if (filterPanel != null) {
            filterPanel.renderLabels(graphics, font, leftPos, topPos);
        }
        List<SkinSlot> slots = menu.skinSlots();
        int spacing = CopycatMenu.slotSpacing(slots.size());
        int left = 88 - (spacing * slots.size()) / 2;
        if (slots.size() <= 4) {
            for (int i = 0; i < slots.size(); i++) {
                Component name = CopycatMenu.slotName(slots.get(i));
                int center = left + i * spacing + spacing / 2;
                graphics.drawString(font, name, center - font.width(name) / 2, CopycatMenu.SLOTS_Y - 11, TEXT, false);
            }
        } else if (hoveredSlot != null && hoveredSlot.index < slots.size()) {
            // Too many slots for their names: the name of the slot under the mouse (sprint 17)
            Component name = CopycatMenu.slotName(slots.get(hoveredSlot.index));
            graphics.drawString(font, name, 88 - font.width(name) / 2, CopycatMenu.SLOTS_Y - 11, TEXT, false);
        }
    }
}
