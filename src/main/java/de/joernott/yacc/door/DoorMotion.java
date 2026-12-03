package de.joernott.yacc.door;

import de.joernott.yacc.block.DoorBlock;
import de.joernott.yacc.block.DoorEdgeState;
import de.joernott.yacc.block.DoorPartState;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.blockentity.DoorBlockEntity;
import de.joernott.yacc.core.door.DoorShapes;
import de.joernott.yacc.core.door.DoorStructure;
import de.joernott.yacc.core.door.DoorStructure.Cell;
import de.joernott.yacc.core.door.DoorStructure.Edge;
import de.joernott.yacc.core.door.DoorSwing;
import de.joernott.yacc.skin.Skin;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Opening and closing doors (sprint 11). The blocks of an opening door move to their open positions ({@link
 * DoorSwing}), keeping the facing of the closed door: {@code open} marks them, {@code wing} tells the side of their
 * panel and {@code part} the halves of the split middle block. Closing finds the closed positions again from the open
 * blocks. The client animates every move ({@link DoorBlockEntity.Swing}).
 */
public final class DoorMotion {
    private static final double HALF_THICKNESS = DoorShapes.THICKNESS / 2;
    /** How often an open door that was opened by redstone checks whether the signal at its closed blocks ended. */
    private static final int POWER_CHECK_TICKS = 10;

    private DoorMotion() {}

    /**
     * The coordinates of a door (see {@link DoorSwing}): the block {@code origin} is u = v = w = 0.
     *
     * @param origin the block of the closed door at u = v = 0
     * @param facing the facing of the closed door: w points that way
     */
    record Frame(BlockPos origin, Direction facing) {
        Direction right() {
            return DoorWorld.direction(facing, Edge.RIGHT);
        }

        BlockPos world(int u, int v, int w) {
            return origin.relative(right(), u).relative(Direction.UP, v).relative(facing, w);
        }

        BlockPos world(DoorSwing.Pos pos) {
            return world(pos.u(), pos.v(), pos.w());
        }

        DoorSwing.Pos local(BlockPos pos) {
            BlockPos d = pos.subtract(origin);
            return new DoorSwing.Pos(dot(d, right()), d.getY(), dot(d, facing));
        }

        /** A point in door coordinates, where the block u = v = w = 0 spans 0 to 1 in every direction. */
        Vec3 point(double u, double v, double w) {
            Vec3 center = Vec3.atCenterOf(origin);
            return center.add(step(right(), u - 0.5)).add(step(Direction.UP, v - 0.5)).add(step(facing, w - 0.5));
        }

        private static int dot(Vec3i d, Direction direction) {
            return d.getX() * direction.getStepX() + d.getY() * direction.getStepY() + d.getZ() * direction.getStepZ();
        }

        private static Vec3 step(Direction direction, double length) {
            return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ()).scale(length);
        }
    }

    /** A door block that moves, with its skins. */
    private record Moving(BlockState state, CopycatBlockEntity.SkinState skins) {}

    /**
     * One wing of an open door.
     *
     * @param edge the hinge edge of the wing
     * @param axis the axis of the wing in door coordinates ({@link DoorSwing#axisOf})
     * @param cells the closed cell of each open block
     */
    record OpenWing(Edge edge, int axis, Map<BlockPos, Cell> cells) {}

    /** An open door: its wings in the coordinates of the closed door. */
    record OpenDoor(Frame frame, List<OpenWing> wings) {
        Set<BlockPos> blocks() {
            Set<BlockPos> blocks = new LinkedHashSet<>();
            wings.forEach(wing -> blocks.addAll(wing.cells().keySet()));
            return blocks;
        }

        Set<BlockPos> closedPositions() {
            Set<BlockPos> positions = new LinkedHashSet<>();
            wings.forEach(wing -> wing.cells().values().forEach(cell -> positions.add(frame.world(cell.u(), cell.v(), 0))));
            return positions;
        }
    }

    /** Right-click: opens a closed door, closes an open one. */
    public static void toggle(Level level, BlockPos pos, Player player) {
        BlockState state = level.getBlockState(pos);
        if (DoorWorld.doorBlock(state) == null) {
            return;
        }
        if (state.getValue(DoorBlock.OPEN)) {
            close(level, pos, player);
        } else {
            DoorWorld.Door door = DoorWorld.find(level, pos);
            if (door != null) {
                open(level, door, player);
            }
        }
    }

    /**
     * Opens the door, if it has a hinge, is valid, and its open positions are free (tasks 11.3, 11.9).
     *
     * @return the open positions of its blocks, or null if it did not open
     */
    public static List<BlockPos> open(Level level, DoorWorld.Door door, Player player) {
        DoorStructure structure = door.structure();
        if (structure.hinges().isEmpty()) {
            tell(player, Component.translatable("yacc.door.no_hinge"));
            return null;
        }
        DoorStructure.Problem problem = structure.problem(DoorWorld.maxSize());
        if (problem != null) {
            tell(player, DoorWorld.message(problem));
            return null;
        }
        Frame frame = new Frame(door.origin(), door.facing());
        List<DoorSwing.Wing> wings = DoorSwing.wings(structure);
        Set<BlockPos> own = Set.copyOf(door.positions().values());
        // Only the open positions must be free, not the space the door passes on its way (task 11.9): walls
        // around round doors would be in the way of their corners
        for (DoorSwing.Wing wing : wings) {
            for (DoorSwing.Move move : wing.moves()) {
                if (!isFree(level, frame.world(move.open()), own)) {
                    tell(player, Component.translatable("yacc.door.blocked"));
                    return null;
                }
            }
        }
        Map<Cell, Moving> moving = takeOut(level, door.positions());
        long now = level.getGameTime();
        List<BlockPos> targets = new ArrayList<>();
        Map<BlockPos, Direction> panels = new HashMap<>();
        for (DoorSwing.Wing wing : wings) {
            int axis = DoorSwing.axisOf(structure, wing.hinge());
            // The owner of a split half is the left or bottom wing
            boolean owner = wing.hinge() == Edge.LEFT || wing.hinge() == Edge.BOTTOM;
            for (DoorSwing.Move move : wing.moves()) {
                Moving block = moving.get(move.cell());
                DoorPartState part = move.part() == DoorSwing.Part.FULL
                        ? DoorPartState.FULL
                        : owner ? DoorPartState.HALF : DoorPartState.HALF_COPY;
                BlockState state = block.state()
                        .setValue(DoorBlock.OPEN, true)
                        .setValue(DoorBlock.WING, DoorEdgeState.of(wing.hinge()))
                        .setValue(DoorBlock.PART, part);
                BlockPos target = frame.world(move.open());
                putIn(level, target, state, block.skins(), swing(frame, wing.hinge(), axis, target, true, now));
                targets.add(target);
                panels.put(target, DoorWorld.direction(door.facing(), wing.hinge()));
            }
        }
        finish(level, own, targets);
        pushEntities(level, panels);
        level.playSound(null, targets.get(0), SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1, 1);
        return targets;
    }

    /** Closes the open door with the block at {@code pos}, if its closed positions are free. */
    public static boolean close(Level level, BlockPos pos, Player player) {
        OpenDoor door = findOpen(level, pos);
        if (door == null) {
            return false;
        }
        Frame frame = door.frame();
        // The closed blocks; the copy of a split half joins its owner
        Map<Cell, BlockPos> sources = new LinkedHashMap<>();
        Map<Cell, Edge> wingOf = new HashMap<>();
        Map<Cell, Integer> axisOf = new HashMap<>();
        for (OpenWing wing : door.wings()) {
            wing.cells().forEach((blockPos, cell) -> {
                BlockState state = level.getBlockState(blockPos);
                if (state.getValue(DoorBlock.PART) == DoorPartState.HALF_COPY) {
                    return;
                }
                sources.put(cell, blockPos);
                wingOf.put(cell, wing.edge());
                axisOf.put(cell, wing.axis());
            });
        }
        Set<BlockPos> own = door.blocks();
        for (Cell cell : sources.keySet()) {
            if (!isFree(level, frame.world(cell.u(), cell.v(), 0), own)) {
                tell(player, Component.translatable("yacc.door.blocked"));
                return false;
            }
        }
        Map<BlockPos, Moving> moving = new HashMap<>();
        for (BlockPos blockPos : own) {
            moving.put(blockPos, snapshot(level, blockPos));
        }
        for (BlockPos blockPos : own) {
            remove(level, blockPos);
        }
        long now = level.getGameTime();
        List<BlockPos> targets = new ArrayList<>();
        sources.forEach((cell, source) -> {
            Moving block = moving.get(source);
            BlockState state = block.state()
                    .setValue(DoorBlock.OPEN, false)
                    .setValue(DoorBlock.PART, DoorPartState.FULL)
                    .setValue(DoorBlock.WING, DoorEdgeState.LEFT);
            BlockPos target = frame.world(cell.u(), cell.v(), 0);
            putIn(level, target, state, block.skins(), swing(frame, wingOf.get(cell), axisOf.get(cell), target, false, now));
            targets.add(target);
        });
        finish(level, own, targets);
        if (!targets.isEmpty()) {
            level.playSound(null, targets.get(0), SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1, 1);
        }
        return true;
    }

    /**
     * Redstone (task 11.2): a door opens when one of its blocks gets a signal, and closes when the signal at its
     * blocks (open and closed positions) has ended. Doors opened by hand are only closed by redstone after a signal
     * started and ended.
     */
    public static void updatePower(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (DoorWorld.doorBlock(state) == null) {
            return;
        }
        boolean was = state.getValue(DoorBlock.POWERED);
        if (!state.getValue(DoorBlock.OPEN)) {
            DoorWorld.Door door = DoorWorld.find(level, pos);
            if (door == null) {
                return;
            }
            boolean powered = door.positions().values().stream().anyMatch(level::hasNeighborSignal);
            if (powered == was) {
                return;
            }
            setPowered(level, door.positions().values(), powered);
            if (powered) {
                List<BlockPos> targets = open(level, door, null);
                if (targets != null) {
                    BlockPos first = targets.get(0);
                    level.scheduleTick(first, level.getBlockState(first).getBlock(), POWER_CHECK_TICKS);
                }
            }
            return;
        }
        OpenDoor door = findOpen(level, pos);
        if (door == null) {
            return;
        }
        Set<BlockPos> positions = new LinkedHashSet<>(door.blocks());
        positions.addAll(door.closedPositions());
        boolean powered = positions.stream().anyMatch(level::hasNeighborSignal);
        if (powered != was) {
            setPowered(level, door.blocks(), powered);
            if (!powered) {
                close(level, pos, null);
                return;
            }
        }
        if (powered && !level.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
            level.scheduleTick(pos, state.getBlock(), POWER_CHECK_TICKS);
        }
    }

    private static void setPowered(Level level, java.util.Collection<BlockPos> positions, boolean powered) {
        for (BlockPos position : positions) {
            BlockState state = level.getBlockState(position);
            if (DoorWorld.doorBlock(state) != null) {
                level.setBlock(position, state.setValue(DoorBlock.POWERED, powered), Block.UPDATE_CLIENTS);
            }
        }
    }

    /** The open door with the block at {@code pos}, with both wings, or null. */
    static OpenDoor findOpen(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (DoorWorld.doorBlock(state) == null || !state.getValue(DoorBlock.OPEN)) {
            return null;
        }
        Direction facing = state.getValue(DoorBlock.FACING);
        Edge edge = state.getValue(DoorBlock.WING).edge();
        Set<BlockPos> first = wing(level, pos, facing, edge);
        // The blocks next to the axis are the ones nearest to the closed door
        BlockPos origin = first.stream()
                .min(java.util.Comparator.comparingInt((BlockPos p) -> Frame.dot(p, facing))
                        .thenComparingInt(BlockPos::getY)
                        .thenComparingInt(p -> Frame.dot(p, DoorWorld.direction(facing, Edge.RIGHT))))
                .orElseThrow();
        Frame frame = new Frame(origin, facing);
        List<OpenWing> wings = new ArrayList<>();
        OpenWing wing = openWing(frame, edge, edge == Edge.LEFT || edge == Edge.BOTTOM ? 0 : 1, first);
        wings.add(wing);
        // The other wing of a door with two hinges: in the closed plane, beyond the cells of this wing
        Edge other = edge.opposite();
        int du = edge == Edge.LEFT ? 1 : edge == Edge.RIGHT ? -1 : 0;
        int dv = edge == Edge.BOTTOM ? 1 : edge == Edge.TOP ? -1 : 0;
        search:
        for (Cell cell : wing.cells().values()) {
            for (int step = 1; step <= DoorWorld.maxSize(); step++) {
                BlockPos candidate = frame.world(cell.u() + step * du, cell.v() + step * dv, 0);
                BlockState found = level.getBlockState(candidate);
                if (DoorWorld.doorBlock(found) != null
                        && found.getValue(DoorBlock.OPEN)
                        && found.getValue(DoorBlock.FACING) == facing
                        && found.getValue(DoorBlock.WING).edge() == other) {
                    DoorSwing.Pos local = frame.local(candidate);
                    int axis = switch (other) {
                        case LEFT -> local.u();
                        case RIGHT -> local.u() + 1;
                        case BOTTOM -> local.v();
                        case TOP -> local.v() + 1;
                    };
                    wings.add(openWing(frame, other, axis, wing(level, candidate, facing, other)));
                    break search;
                }
            }
        }
        return new OpenDoor(frame, wings);
    }

    private static OpenWing openWing(Frame frame, Edge edge, int axis, Set<BlockPos> blocks) {
        Map<BlockPos, Cell> cells = new LinkedHashMap<>();
        for (BlockPos block : blocks) {
            cells.put(block, DoorSwing.closed(edge, axis, frame.local(block)));
        }
        return new OpenWing(edge, axis, cells);
    }

    /** The open blocks of one wing: connected open door blocks with the same facing and wing. */
    private static Set<BlockPos> wing(Level level, BlockPos start, Direction facing, Edge edge) {
        Set<BlockPos> blocks = new LinkedHashSet<>(List.of(start));
        Deque<BlockPos> queue = new ArrayDeque<>(List.of(start));
        int limit = 4 * (DoorWorld.maxSize() + 1) * (DoorWorld.maxSize() + 1);
        while (!queue.isEmpty() && blocks.size() <= limit) {
            BlockPos current = queue.removeFirst();
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                BlockState state = level.getBlockState(next);
                if (!blocks.contains(next)
                        && DoorWorld.doorBlock(state) != null
                        && state.getValue(DoorBlock.OPEN)
                        && state.getValue(DoorBlock.FACING) == facing
                        && state.getValue(DoorBlock.WING).edge() == edge) {
                    blocks.add(next);
                    queue.addLast(next);
                }
            }
        }
        return blocks;
    }

    /**
     * The swing that ends at {@code target}: around the axis of the wing, from the closed position (opening) or the
     * open position (closing).
     */
    private static DoorBlockEntity.Swing swing(Frame frame, Edge edge, int axis, BlockPos target, boolean opening, long now) {
        double u = switch (edge) {
            case LEFT -> axis + HALF_THICKNESS;
            case RIGHT -> axis - HALF_THICKNESS;
            default -> 0;
        };
        double v = switch (edge) {
            case BOTTOM -> axis + HALF_THICKNESS;
            case TOP -> axis - HALF_THICKNESS;
            default -> 0;
        };
        Vec3 point = frame.point(u, v, HALF_THICKNESS).subtract(Vec3.atLowerCornerOf(target));
        // Opening turns the inside of the door (seen from the axis) towards the front: around inside × front
        Direction inside = switch (edge) {
            case LEFT -> frame.right();
            case RIGHT -> frame.right().getOpposite();
            case BOTTOM -> Direction.UP;
            case TOP -> Direction.DOWN;
        };
        Vec3i a = inside.getNormal();
        Vec3i f = frame.facing().getNormal();
        int axisX = a.getY() * f.getZ() - a.getZ() * f.getY();
        int axisY = a.getZ() * f.getX() - a.getX() * f.getZ();
        int axisZ = a.getX() * f.getY() - a.getY() * f.getX();
        //? if >=1.21.11 {
        /*Direction axisDirection = Direction.getNearest(axisX, axisY, axisZ, null);
        *///?} else {
        Direction axisDirection = Direction.fromDelta(axisX, axisY, axisZ);
        //?}
        return new DoorBlockEntity.Swing(
                (float) point.x, (float) point.y, (float) point.z, axisDirection, opening ? -90 : 90, now);
    }

    private static boolean isFree(Level level, BlockPos pos, Set<BlockPos> own) {
        return own.contains(pos) || level.getBlockState(pos).canBeReplaced();
    }

    private static Moving snapshot(Level level, BlockPos pos) {
        CopycatBlockEntity.SkinState skins = level.getBlockEntity(pos) instanceof CopycatBlockEntity entity
                ? entity.skinState()
                : new CopycatBlockEntity.SkinState(Map.of(), true, Map.of());
        return new Moving(level.getBlockState(pos), skins);
    }

    /** Takes the blocks out with their skins, without dropping the skins. */
    private static Map<Cell, Moving> takeOut(Level level, Map<Cell, BlockPos> positions) {
        Map<Cell, Moving> moving = new HashMap<>();
        positions.forEach((cell, pos) -> moving.put(cell, snapshot(level, pos)));
        positions.values().forEach(pos -> remove(level, pos));
        return moving;
    }

    private static void remove(Level level, BlockPos pos) {
        level.removeBlockEntity(pos);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void putIn(
            Level level, BlockPos pos, BlockState state, CopycatBlockEntity.SkinState skins, DoorBlockEntity.Swing swing) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        if (level.getBlockEntity(pos) instanceof DoorBlockEntity entity) {
            entity.setSwing(swing);
            entity.replaceSkins(skins);
        }
    }

    /** Tells the neighbours of the old and new positions about the change. */
    private static void finish(Level level, Set<BlockPos> from, List<BlockPos> to) {
        Set<BlockPos> changed = new LinkedHashSet<>(from);
        changed.addAll(to);
        // Blocks moved without shape updates: which ones are at the bottom of their door now (task 12.2)
        for (BlockPos pos : changed) {
            for (BlockPos check : List.of(pos, pos.above())) {
                BlockState state = level.getBlockState(check);
                if (DoorWorld.doorBlock(state) != null) {
                    BlockState updated = DoorBlock.withLayout(level, check, state);
                    if (updated != state) {
                        level.setBlock(check, updated, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        for (BlockPos pos : changed) {
            level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
        }
    }

    /**
     * Entities in the open panels are pushed out of them, away from the side of the block where the panel lies
     * (task 11.5).
     */
    private static void pushEntities(Level level, Map<BlockPos, Direction> panels) {
        panels.forEach((pos, side) -> {
            AABB panel = level.getBlockState(pos).getCollisionShape(level, pos).bounds().move(pos);
            for (Entity entity : level.getEntities((Entity) null, panel, entity -> !entity.isSpectator())) {
                AABB box = entity.getBoundingBox();
                double eps = 0.01;
                Direction.Axis axis = side.getAxis();
                double delta = switch (side.getAxisDirection()) {
                    // The panel is at the positive side of its block: move the entity to the negative side of it
                    case POSITIVE -> panel.min(axis) - box.max(axis) - eps;
                    case NEGATIVE -> panel.max(axis) - box.min(axis) + eps;
                };
                Vec3 move = Vec3.ZERO.with(axis, delta);
                entity.teleportTo(entity.getX() + move.x, entity.getY() + move.y, entity.getZ() + move.z);
            }
        });
    }

    private static void tell(Player player, Component message) {
        if (player != null) {
            de.joernott.yacc.compat.Compat.message(player, message, true);
        }
    }
}
