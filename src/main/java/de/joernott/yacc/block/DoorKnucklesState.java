package de.joernott.yacc.block;

import de.joernott.yacc.core.door.DoorStructure.Edge;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The block state property {@code knuckles} of door extensions (task 13.14): the edge where an extension shows the
 * knuckles of a hinge, because it lies in one line with the hinge along the axis of the door; {@code none} for the
 * other extensions.
 */
public enum DoorKnucklesState implements StringRepresentable {
    NONE(null),
    LEFT(Edge.LEFT),
    RIGHT(Edge.RIGHT),
    BOTTOM(Edge.BOTTOM),
    TOP(Edge.TOP);

    public static final EnumProperty<DoorKnucklesState> PROPERTY =
            EnumProperty.create("knuckles", DoorKnucklesState.class);

    private final Edge edge;

    DoorKnucklesState(Edge edge) {
        this.edge = edge;
    }

    /** The edge of the knuckles, or null. */
    public Edge edge() {
        return edge;
    }

    public static DoorKnucklesState of(Edge edge) {
        return edge == null ? NONE : values()[edge.ordinal() + 1];
    }

    /** The state with left and right swapped (for mirrored structures). */
    public DoorKnucklesState mirrored() {
        return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            default -> this;
        };
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
