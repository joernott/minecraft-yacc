package de.joernott.yacc.block;

import de.joernott.yacc.core.door.HingeStyle;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** The block state of the hinge style of a door (sprint 19), the same on all blocks of a door. */
public enum DoorHingeStyleState implements StringRepresentable {
    NONE(HingeStyle.NONE),
    SMALL(HingeStyle.SMALL),
    LARGE(HingeStyle.LARGE);

    public static final EnumProperty<DoorHingeStyleState> PROPERTY =
            EnumProperty.create("hinge_style", DoorHingeStyleState.class);

    private final HingeStyle style;

    DoorHingeStyleState(HingeStyle style) {
        this.style = style;
    }

    public HingeStyle style() {
        return style;
    }

    /** The next style: none, small, large, none … (the button in the dialog). */
    public DoorHingeStyleState next() {
        return values()[(ordinal() + 1) % values().length];
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
