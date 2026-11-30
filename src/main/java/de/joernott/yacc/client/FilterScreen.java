package de.joernott.yacc.client;

import de.joernott.yacc.blockentity.FilterBlockEntity;
import de.joernott.yacc.core.filter.FilterSettings;
import de.joernott.yacc.core.filter.FilterSettings.Age;
import de.joernott.yacc.core.filter.FilterSettings.Kind;
import de.joernott.yacc.filter.FilterEntities;
import de.joernott.yacc.filter.SetFilterPayload;
import de.joernott.yacc.platform.Platform;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * The settings of a filter block (task 13.5): mode, entity list, kinds and ages, redstone inversion. Opened from the
 * dialog of the block. Players other than the owner and operators can look at the settings but not change them.
 */
public class FilterScreen extends Screen {
    private static final int WIDTH = 300;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int GREY = 0xFFA0A0A0;

    private final BlockPos pos;
    private final boolean editable;
    private final String owner;
    private FilterSettings settings;
    private EditBox entityList;

    public FilterScreen(FilterBlockEntity entity, boolean editable) {
        super(Component.translatable("yacc.filter.title"));
        this.pos = entity.getBlockPos();
        this.settings = entity.settings();
        this.editable = editable;
        this.owner = entity.ownerName();
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int y = 40;
        addRenderableWidget(Button.builder(modeText(), b -> {
                    settings = settings.withMode(settings.mode() == FilterSettings.Mode.BLOCK
                            ? FilterSettings.Mode.PASS
                            : FilterSettings.Mode.BLOCK);
                    b.setMessage(modeText());
                })
                .bounds(left, y, WIDTH, 20)
                .tooltip(Tooltip.create(Component.translatable("yacc.filter.mode.tooltip")))
                .build()).active = editable;
        y += 36;
        entityList = new EditBox(font, left, y, WIDTH, 18, Component.translatable("yacc.filter.entities"));
        entityList.setMaxLength(2000);
        entityList.setValue(settings.entityList());
        entityList.setEditable(editable);
        entityList.setTooltip(Tooltip.create(Component.translatable("yacc.filter.entities.tooltip")));
        addRenderableWidget(entityList);
        y += 34;
        int kindWidth = (WIDTH - 6 * 2) / 7;
        Kind[] kinds = Kind.values();
        for (int i = 0; i < kinds.length; i++) {
            Kind kind = kinds[i];
            addRenderableWidget(Button.builder(kindText(kind), b -> {
                        settings = settings.toggled(kind);
                        b.setMessage(kindText(kind));
                    })
                    .bounds(left + i * (kindWidth + 2), y, kindWidth, 20)
                    .build()).active = editable;
        }
        y += 34;
        Age[] ages = Age.values();
        for (int i = 0; i < ages.length; i++) {
            Age age = ages[i];
            addRenderableWidget(Button.builder(ageText(age), b -> {
                        settings = settings.toggled(age);
                        b.setMessage(ageText(age));
                    })
                    .bounds(left + i * (WIDTH / 2 + 1), y, WIDTH / 2 - 1, 20)
                    .build()).active = editable;
        }
        y += 28;
        addRenderableWidget(Button.builder(invertText(), b -> {
                    settings = settings.withInvertWhenPowered(!settings.invertWhenPowered());
                    b.setMessage(invertText());
                })
                .bounds(left, y, WIDTH, 20)
                .build()).active = editable;
        y += 30;
        addRenderableWidget(Button.builder(Component.translatable("yacc.filter.save"), b -> save())
                .bounds(left, y, WIDTH / 2 - 1, 20)
                .build()).active = editable;
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
                .bounds(left + WIDTH / 2 + 1, y, WIDTH / 2 - 1, 20)
                .build());
    }

    private void save() {
        settings = settings.withEntityList(entityList.getValue(), FilterEntities::isEntityType);
        Platform.INSTANCE.sendToServer(new SetFilterPayload(pos, FilterEntities.save(settings)));
        onClose();
    }

    private Component modeText() {
        return Component.translatable("yacc.filter.mode." + settings.mode().name().toLowerCase(Locale.ROOT));
    }

    private Component kindText(Kind kind) {
        return mark(settings.kinds().contains(kind), "yacc.filter.kind." + kind.name().toLowerCase(Locale.ROOT));
    }

    private Component ageText(Age age) {
        return mark(settings.ages().contains(age), "yacc.filter.age." + age.name().toLowerCase(Locale.ROOT));
    }

    private Component invertText() {
        return mark(settings.invertWhenPowered(), "yacc.filter.invert");
    }

    /** A toggle button: its text, with a check mark when it is on. */
    private static Component mark(boolean on, String key) {
        Component text = Component.translatable(key);
        return on ? Component.literal("✔ ").append(text) : text;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        graphics.drawCenteredString(font, title, width / 2, 15, TEXT);
        graphics.drawString(font, Component.translatable("yacc.filter.entities"), left, 64, GREY);
        graphics.drawString(font, Component.translatable("yacc.filter.kinds"), left, 98, GREY);
        graphics.drawString(font, Component.translatable("yacc.filter.ages"), left, 132, GREY);
        if (!editable) {
            graphics.drawCenteredString(
                    font, Component.translatable("yacc.filter.not_owner", owner), width / 2, 27, 0xFFFF8080);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
