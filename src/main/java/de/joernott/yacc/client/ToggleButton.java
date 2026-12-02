package de.joernott.yacc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * A button that is switched on or off. When it is on, its background is green; its text stays the same, so that it
 * keeps its width (task 13.10).
 */
public class ToggleButton extends Button {
    private static final int ON = 0xFF3C8527;
    private static final int ON_HOVERED = 0xFF4DA634;
    private static final int ON_INACTIVE = 0xFF5E7A55;
    private static final int BORDER = 0xFF000000;

    private boolean on;

    public ToggleButton(int x, int y, int width, int height, Component message, boolean on, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.on = on;
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    //? if >=26.1 {
    /*@Override
    protected void extractContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (on) {
            renderOn(graphics);
        } else {
            extractDefaultSprite(graphics);
        }
        extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }
    *///?} elif >=1.21.11 {
    /*@Override
    protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (on) {
            renderOn(graphics);
        } else {
            renderDefaultSprite(graphics);
        }
        renderDefaultLabel(graphics.textRendererForWidget(this, GuiGraphics.HoveredTextEffects.NONE));
    }
    *///?} else {
    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!on) {
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
            return;
        }
        renderOn(graphics);
        renderString(graphics, Minecraft.getInstance().font, 0xFFFFFF);
    }
    //?}

    /** The green background of a button that is on. */
    private void renderOn(GuiGraphics graphics) {
        int background = !active ? ON_INACTIVE : isHoveredOrFocused() ? ON_HOVERED : ON;
        graphics.fill(getX(), getY(), getX() + width, getY() + height, BORDER);
        graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, background);
    }
}
