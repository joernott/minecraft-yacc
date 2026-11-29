package de.joernott.yacc.block;

import de.joernott.yacc.core.roof.RoofCorner;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** The block state property {@code shape} of roof blocks, mapped to {@link RoofCorner} of {@code core}. */
public enum RoofCornerState implements StringRepresentable {
    STRAIGHT(RoofCorner.STRAIGHT),
    INNER_LEFT(RoofCorner.INNER_LEFT),
    INNER_RIGHT(RoofCorner.INNER_RIGHT),
    OUTER_LEFT(RoofCorner.OUTER_LEFT),
    OUTER_RIGHT(RoofCorner.OUTER_RIGHT);

    public static final EnumProperty<RoofCornerState> PROPERTY = EnumProperty.create("shape", RoofCornerState.class);

    private final RoofCorner corner;

    RoofCornerState(RoofCorner corner) {
        this.corner = corner;
    }

    public RoofCorner corner() {
        return corner;
    }

    /** The corner with left and right swapped (for mirrored structures). */
    public RoofCornerState mirrored() {
        return switch (this) {
            case INNER_LEFT -> INNER_RIGHT;
            case INNER_RIGHT -> INNER_LEFT;
            case OUTER_LEFT -> OUTER_RIGHT;
            case OUTER_RIGHT -> OUTER_LEFT;
            case STRAIGHT -> STRAIGHT;
        };
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
