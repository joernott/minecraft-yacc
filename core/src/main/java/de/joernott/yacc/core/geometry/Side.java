package de.joernott.yacc.core.geometry;

/**
 * The six sides of a block. The order and the names are those of Minecraft's {@code Direction}, so that the
 * mod can convert between them by ordinal.
 */
public enum Side {
    DOWN(0, -1, 0),
    UP(0, 1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    WEST(-1, 0, 0),
    EAST(1, 0, 0);

    private final Vec3 normal;

    Side(int x, int y, int z) {
        this.normal = new Vec3(x, y, z);
    }

    /** The unit vector pointing out of the block on this side. */
    public Vec3 normal() {
        return normal;
    }

    public boolean isHorizontal() {
        return this != DOWN && this != UP;
    }

    public Side opposite() {
        return switch (this) {
            case DOWN -> UP;
            case UP -> DOWN;
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            case EAST -> WEST;
        };
    }

    /** The side after a quarter turn clockwise seen from above (north → east → south → west). */
    public Side rotateY() {
        return switch (this) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
            default -> this;
        };
    }

    /** The side after {@code quarterTurns} quarter turns clockwise seen from above. */
    public Side rotateY(int quarterTurns) {
        Side side = this;
        for (int i = 0; i < Math.floorMod(quarterTurns, 4); i++) {
            side = side.rotateY();
        }
        return side;
    }

    /** The side mirrored at the plane y = 0.5. */
    public Side mirrorY() {
        return switch (this) {
            case DOWN -> UP;
            case UP -> DOWN;
            default -> this;
        };
    }

    /**
     * Quarter turns clockwise from north to this horizontal side: north 0, east 1, south 2, west 3. Used to
     * rotate shapes that are defined facing north.
     */
    public int quarterTurnsFromNorth() {
        return switch (this) {
            case NORTH -> 0;
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> throw new IllegalStateException(this + " is not horizontal");
        };
    }

    /**
     * The side along which a face with this normal is textured: the axis with the largest component of the
     * normal. A tie between a horizontal and the vertical axis (a 45° slope) goes to the horizontal axis, a tie
     * between x and z goes to z.
     */
    public static Side projection(Vec3 normal) {
        double ax = Math.abs(normal.x());
        double ay = Math.abs(normal.y());
        double az = Math.abs(normal.z());
        double tolerance = 1e-6;
        if (ay > ax + tolerance && ay > az + tolerance) {
            return normal.y() > 0 ? UP : DOWN;
        }
        if (az + tolerance >= ax) {
            return normal.z() > 0 ? SOUTH : NORTH;
        }
        return normal.x() > 0 ? EAST : WEST;
    }
}
