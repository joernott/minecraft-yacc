package de.joernott.yacc.client;

import de.joernott.yacc.blockentity.FilterBlockEntity;
import de.joernott.yacc.core.filter.FilterSettings;
import de.joernott.yacc.core.filter.FilterSettings.Age;
import de.joernott.yacc.core.filter.FilterSettings.Kind;
import de.joernott.yacc.filter.FilterEntities;
import de.joernott.yacc.filter.SetFilterPayload;
import de.joernott.yacc.platform.Platform;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * The filter settings in the dialog of a filter block (tasks 13.5, 13.10), next to its skin slot: mode, redstone
 * inversion, the entity list, kinds and ages, and whether the changes apply to all connected filter blocks. Every
 * change goes to the server at once; the entity list when the dialog closes or Enter is pressed.
 */
public class FilterPanel {
    /** Width of the panel. */
    public static final int WIDTH = 192;
    /** Height of the panel. */
    public static final int HEIGHT = 222;

    private static final int TEXT = 0xFF404040;
    private static final int WARNING = 0xFFA02020;
    private static final int ROW = 20;
    private static final int BUTTON_HEIGHT = 18;

    private final BlockPos pos;
    private final boolean editable;
    private final String owner;
    private FilterSettings settings;
    private boolean connected;
    private EditBox entityList;
    private String sentList;
    private int left;
    private int top;

    public FilterPanel(FilterBlockEntity entity, boolean editable) {
        this.pos = entity.getBlockPos();
        this.settings = entity.settings();
        this.editable = editable;
        this.owner = entity.ownerName();
        this.sentList = settings.entityList();
    }

    /** Creates the widgets of the panel with its upper left corner at x, y. */
    public void init(Consumer<AbstractWidget> add, Font font, int x, int y) {
        left = x;
        top = y;
        int half = (WIDTH - 2) / 2;
        int row = y + 14;
        Button mode = Button.builder(modeText(), b -> {
                    settings = settings.withMode(settings.mode() == FilterSettings.Mode.BLOCK
                            ? FilterSettings.Mode.PASS
                            : FilterSettings.Mode.BLOCK);
                    b.setMessage(modeText());
                    send();
                })
                .bounds(x, row, half, BUTTON_HEIGHT)
                .tooltip(Tooltip.create(Component.translatable("yacc.filter.mode.tooltip")))
                .build();
        add(add, mode);
        ToggleButton invert = new ToggleButton(
                x + half + 2, row, half, BUTTON_HEIGHT, Component.translatable("yacc.filter.invert"),
                settings.invertWhenPowered(), b -> {
                    settings = settings.withInvertWhenPowered(!settings.invertWhenPowered());
                    ((ToggleButton) b).setOn(settings.invertWhenPowered());
                    send();
                });
        invert.setTooltip(Tooltip.create(Component.translatable("yacc.filter.invert.tooltip")));
        add(add, invert);
        entityList = new EditBox(font, x + 1, y + 52, WIDTH - 2, 16, Component.translatable("yacc.filter.entities"));
        entityList.setMaxLength(2000);
        entityList.setValue(settings.entityList());
        entityList.setEditable(editable);
        entityList.setTooltip(Tooltip.create(Component.translatable("yacc.filter.entities.tooltip")));
        add.accept(entityList);
        Kind[] kinds = Kind.values();
        for (int i = 0; i < kinds.length; i++) {
            Kind kind = kinds[i];
            ToggleButton button = new ToggleButton(
                    x + (i % 2) * (half + 2), y + 84 + (i / 2) * ROW, half, BUTTON_HEIGHT,
                    Component.translatable("yacc.filter.kind." + kind.name().toLowerCase(Locale.ROOT)),
                    settings.kinds().contains(kind), b -> {
                        settings = settings.toggled(kind);
                        ((ToggleButton) b).setOn(settings.kinds().contains(kind));
                        send();
                    });
            add(add, button);
        }
        Age[] ages = Age.values();
        for (int i = 0; i < ages.length; i++) {
            Age age = ages[i];
            ToggleButton button = new ToggleButton(
                    x + i * (half + 2), y + 176, half, BUTTON_HEIGHT,
                    Component.translatable("yacc.filter.age." + age.name().toLowerCase(Locale.ROOT)),
                    settings.ages().contains(age), b -> {
                        settings = settings.toggled(age);
                        ((ToggleButton) b).setOn(settings.ages().contains(age));
                        send();
                    });
            add(add, button);
        }
        ToggleButton all = new ToggleButton(
                x, y + 202, WIDTH, BUTTON_HEIGHT, Component.translatable("yacc.filter.connected"), connected, b -> {
                    connected = !connected;
                    ((ToggleButton) b).setOn(connected);
                    if (connected) {
                        // The other blocks get the settings of this one at once
                        send();
                    }
                });
        all.setTooltip(Tooltip.create(Component.translatable("yacc.filter.connected.tooltip")));
        add(add, all);
    }

    private void add(Consumer<AbstractWidget> add, AbstractWidget widget) {
        widget.active = editable;
        add.accept(widget);
    }

    /** Enter in the entity list saves it. */
    public boolean keyPressed(int key) {
        if (entityList != null && entityList.isFocused() && (key == 257 || key == 335)) {
            send();
            return true;
        }
        return false;
    }

    /** The dialog closes: the entity list is saved if it changed. */
    public void close() {
        if (editable && entityList != null && !entityList.getValue().equals(sentList)) {
            send();
        }
    }

    private void send() {
        if (!editable) {
            return;
        }
        sentList = entityList.getValue();
        settings = settings.withEntityList(sentList, FilterEntities::isEntityType);
        Platform.INSTANCE.sendToServer(new SetFilterPayload(pos, FilterEntities.save(settings), connected));
    }

    private Component modeText() {
        return Component.translatable("yacc.filter.mode." + settings.mode().name().toLowerCase(Locale.ROOT));
    }

    /** The labels, relative to the screen's corner (as in {@code renderLabels}). */
    public void renderLabels(GuiGraphics graphics, Font font, int screenLeft, int screenTop) {
        int x = left - screenLeft;
        int y = top - screenTop;
        if (editable) {
            graphics.drawString(font, Component.translatable("yacc.filter.title"), x, y, TEXT, false);
        } else {
            graphics.drawString(font, Component.translatable("yacc.filter.not_owner", owner), x, y, WARNING, false);
        }
        graphics.drawString(font, Component.translatable("yacc.filter.entities"), x, y + 41, TEXT, false);
        graphics.drawString(font, Component.translatable("yacc.filter.kinds"), x, y + 73, TEXT, false);
        graphics.drawString(font, Component.translatable("yacc.filter.ages"), x, y + 165, TEXT, false);
    }
}
