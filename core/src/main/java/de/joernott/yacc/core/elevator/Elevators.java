package de.joernott.yacc.core.elevator;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Shapes;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntPredicate;

/**
 * The elevator (sprint 28, concept review of the elevator and the anchor slab): a full block with six face slots like
 * the filter block. Without a skin, each side shows an up/down arrow (E4). A player who jumps on it goes to the next
 * elevator above, one who crouches to the next one below (E1).
 */
public final class Elevators {
    /** The slots of the six faces, named like those of the filter block. */
    public static final Map<Side, String> FACE_SLOTS = new EnumMap<>(Map.of(
            Side.UP, "top",
            Side.DOWN, "bottom",
            Side.NORTH, "north",
            Side.SOUTH, "south",
            Side.WEST, "west",
            Side.EAST, "east"));

    public static final List<SkinSlot> SLOTS = List.of(
            SkinSlot.normal("top"),
            SkinSlot.normal("bottom"),
            SkinSlot.normal("north"),
            SkinSlot.normal("east"),
            SkinSlot.normal("south"),
            SkinSlot.normal("west"));

    /** The full block. */
    public static final Shape SHAPE =
            new Shape(Shapes.boxFaces(Box.FULL, FACE_SLOTS::get), List.of(Box.FULL), List.of(Box.FULL));

    /** The sides with an arrow: the four sides around the block. */
    public static final List<Side> ARROW_SIDES = List.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST);

    /** How far the arrow lies in front of its side, so that it doesn't flicker with the face behind it. */
    private static final double ARROW_OFFSET = 1.0 / 512;

    private Elevators() {}

    /**
     * The arrow of a side: a face covering the side just in front of it (the texture is see-through around the
     * arrow). It is hidden with the side when a neighbour covers it. Not part of the shape, so clicks never hit it.
     */
    public static Face arrow(Side side) {
        Box box = new Box(
                -ARROW_OFFSET, -ARROW_OFFSET, -ARROW_OFFSET, 1 + ARROW_OFFSET, 1 + ARROW_OFFSET, 1 + ARROW_OFFSET);
        for (Face face : Shapes.boxFaces(box, s -> FACE_SLOTS.get(side))) {
            if (face.normal().subtract(side.normal()).length() < 1e-9) {
                return Face.of(face.slot(), side, face.positions().toArray(Vec3[]::new));
            }
        }
        throw new IllegalArgumentException(side.name());
    }

    /**
     * The height of the elevator a player goes to (E1): the next one above ({@code up}) or below {@code from} in the
     * column, without a limit of distance, where the player fits.
     *
     * @param from the height of the elevator the player stands on
     * @param min the lowest height of the world
     * @param max the highest height of the world
     * @param elevatorAt whether an elevator is at a height of the column
     * @param fitsAbove whether the player (with the mount) fits on top of the elevator at a height
     */
    public static OptionalInt target(
            int from, int min, int max, boolean up, IntPredicate elevatorAt, IntPredicate fitsAbove) {
        int step = up ? 1 : -1;
        for (int y = from + step; y >= min && y <= max; y += step) {
            if (elevatorAt.test(y) && fitsAbove.test(y)) {
                return OptionalInt.of(y);
            }
        }
        return OptionalInt.empty();
    }
}
