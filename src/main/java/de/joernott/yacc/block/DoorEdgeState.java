package de.joernott.yacc.block;

import de.joernott.yacc.core.door.DoorStructure.Edge;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The block state property {@code hinge} of door hinges: the edge of the block where the axis of the door lies, seen
 * from the front of the door. Mapped to {@link Edge} of {@code core}.
 */
public enum DoorEdgeState implements StringRepresentable {
    LEFT(Edge.LEFT),
    RIGHT(Edge.RIGHT),
    BOTTOM(Edge.BOTTOM),
    TOP(Edge.TOP);

    public static final EnumProperty<DoorEdgeState> PROPERTY = EnumProperty.create("hinge", DoorEdgeState.class);

    private final Edge edge;

    DoorEdgeState(Edge edge) {
        this.edge = edge;
    }

    public Edge edge() {
        return edge;
    }

    public static DoorEdgeState of(Edge edge) {
        return values()[edge.ordinal()];
    }

    /** The edge with left and right swapped (for mirrored structures). */
    public DoorEdgeState mirrored() {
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
