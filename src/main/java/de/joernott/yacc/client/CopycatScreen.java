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
    private Button filterButton;

    public CopycatScreen(CopycatMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 196;
        inventoryLabelY = CopycatMenu.INVENTORY_Y - 11;
    }

    @Override
    protected void init() {
        super.init();
        rotateButtons.clear();
        textureButtons.clear();
        facingButton = addRenderableWidget(Button.builder(Component.empty(), b -> click(CopycatMenu.BUTTON_ROTATE_BLOCK))
                .bounds(leftPos + imageWidth - 82, topPos + 4, 76, 14)
                .tooltip(Tooltip.create(Component.translatable("yacc.dialog.facing.tooltip")))
                .build());
        filterButton = addRenderableWidget(Button.builder(Component.translatable("yacc.filter.open"), b -> openFilter())
                .bounds(leftPos + imageWidth - 82, topPos + 4, 76, 14)
                .build());
        List<SkinSlot> slots = menu.skinSlots();
        int spacing = CopycatMenu.slotSpacing(slots.size());
        int left = leftPos + 88 - (spacing * slots.size()) / 2;
        for (int i = 0; i < slots.size(); i++) {
            int x = left + i * spacing + (spacing - 26) / 2;
            int y = topPos + CopycatMenu.SLOTS_Y + 21;
            int rotate = 1 + 2 * i;
            int texture = 2 + 2 * i;
            rotateButtons.add(addRenderableWidget(Button.builder(Component.literal("↻"), b -> click(rotate))
                    .bounds(x, y, 13, 13)
                    .tooltip(Tooltip.create(Component.translatable("yacc.dialog.rotate.tooltip")))
                    .build()));
            textureButtons.add(addRenderableWidget(Button.builder(Component.empty(), b -> click(texture))
                    .bounds(x + 13, y, 13, 13)
                    .tooltip(Tooltip.create(Component.translatable("yacc.dialog.texture.tooltip")))
                    .build()));
        }
    }

    /** The settings of a filter block have a screen of their own (task 13.5). */
    private void openFilter() {
        if (minecraft != null
                && minecraft.player != null
                && menu.entity() instanceof de.joernott.yacc.blockentity.FilterBlockEntity filter) {
            boolean editable = filter.mayEdit(minecraft.player);
            minecraft.player.closeContainer();
            minecraft.setScreen(new FilterScreen(filter, editable));
        }
    }

    private void click(int button) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateButtons();
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    private void updateButtons() {
        CopycatBlockEntity entity = menu.entity();
        if (entity == null) {
            return;
        }
        BlockState state = entity.getBlockState();
        facingButton.visible = state.hasProperty(HorizontalDirectionalBlock.FACING);
        filterButton.visible = entity instanceof de.joernott.yacc.blockentity.FilterBlockEntity;
        if (facingButton.visible) {
            facingButton.setMessage(Component.translatable(
                    "yacc.dialog.facing",
                    Component.translatable("yacc.direction."
                            + state.getValue(HorizontalDirectionalBlock.FACING).getSerializedName())));
        }
        List<SkinSlot> slots = menu.skinSlots();
        for (int i = 0; i < slots.size(); i++) {
            Skin skin = entity.skin(slots.get(i).id());
            textureButtons.get(i).setMessage(Component.translatable(
                    skin.alternate() ? "yacc.dialog.texture.alternate" : "yacc.dialog.texture.natural"));
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, BACKGROUND);
        graphics.fill(x, y, x + imageWidth, y + 1, LIGHT);
        graphics.fill(x, y, x + 1, y + imageHeight, LIGHT);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, DARK);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, DARK);
        for (var slot : menu.slots) {
            slotBackground(graphics, x + slot.x - 1, y + slot.y - 1);
        }
    }

    private static void slotBackground(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, SLOT);
        graphics.fill(x, y, x + 17, y + 1, DARK);
        graphics.fill(x, y, x + 1, y + 17, DARK);
        graphics.fill(x + 1, y + 17, x + 18, y + 18, LIGHT);
        graphics.fill(x + 17, y + 1, x + 18, y + 18, LIGHT);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, TEXT, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, TEXT, false);
        List<SkinSlot> slots = menu.skinSlots();
        int spacing = CopycatMenu.slotSpacing(slots.size());
        int left = 88 - (spacing * slots.size()) / 2;
        for (int i = 0; i < slots.size(); i++) {
            Component name = CopycatMenu.slotName(slots.get(i));
            int center = left + i * spacing + spacing / 2;
            graphics.drawString(font, name, center - font.width(name) / 2, CopycatMenu.SLOTS_Y - 11, TEXT, false);
        }
    }
}
