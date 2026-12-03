package de.joernott.yacc.door;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.block.DoorBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.core.config.YaccConfig;
import de.joernott.yacc.core.door.DoorStructure;
import de.joernott.yacc.core.door.DoorStructure.Cell;
import de.joernott.yacc.core.door.DoorStructure.Edge;
import de.joernott.yacc.skin.Skin;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Doors in the world (task 10.4). A door is not stored anywhere: it consists of all door blocks with the same
 * {@code facing} that are connected in the plane of the door. It is found again from the block states whenever it
 * is needed, so placing and breaking blocks joins and splits doors, and saving the world saves the doors.
 */
public final class DoorWorld {
    private DoorWorld() {}

    /**
     * A door found in the world.
     *
     * @param facing the side the front of the door faces
     * @param origin the position of the cell 0, 0
     * @param structure the cells and hinges
     * @param positions the position of every cell
     */
    public record Door(Direction facing, BlockPos origin, DoorStructure structure, Map<Cell, BlockPos> positions) {}

    /** The maximum width and height of doors ({@code maxDoorSize}). */
    public static int maxSize() {
        return Yacc.config().get(YaccConfig.MAX_DOOR_SIZE);
    }

    /** The world direction of an edge of a door facing {@code facing}. */
    public static Direction direction(Direction facing, Edge edge) {
        return switch (edge) {
            // Seen from the front, the viewer looks against the facing: left is clockwise of the facing
            case LEFT -> facing.getClockWise();
            case RIGHT -> facing.getCounterClockWise();
            case BOTTOM -> Direction.DOWN;
            case TOP -> Direction.UP;
        };
    }

    /** The edge of a door facing {@code facing} in that world direction, or null if it is across the door. */
    public static Edge edge(Direction facing, Direction direction) {
        for (Edge edge : Edge.values()) {
            if (direction(facing, edge) == direction) {
                return edge;
            }
        }
        return null;
    }

    /** The cell of a position in the plane of a door. */
    public static Cell cell(Direction facing, BlockPos origin, BlockPos pos) {
        Direction right = direction(facing, Edge.RIGHT);
        int u = (pos.getX() - origin.getX()) * right.getStepX() + (pos.getZ() - origin.getZ()) * right.getStepZ();
        return new Cell(u, pos.getY() - origin.getY());
    }

    static DoorBlock doorBlock(BlockState state) {
        return state.getBlock() instanceof DoorBlock door ? door : null;
    }

    /**
     * The closed door that the door block at {@code pos} belongs to, or null if there is no closed door block (open
     * doors: {@link DoorMotion}).
     */
    public static Door find(BlockGetter level, BlockPos pos) {
        BlockState start = level.getBlockState(pos);
        if (doorBlock(start) == null || start.getValue(DoorBlock.OPEN)) {
            return null;
        }
        Direction facing = start.getValue(DoorBlock.FACING);
        Map<Cell, BlockPos> positions = new LinkedHashMap<>();
        Map<Cell, Edge> hinges = new HashMap<>();
        // Larger doors are invalid anyway; the limit keeps the search short in huge walls of door blocks
        int limit = 4 * (maxSize() + 1) * (maxSize() + 1);
        Deque<BlockPos> queue = new ArrayDeque<>(List.of(pos));
        positions.put(cell(facing, pos, pos), pos);
        while (!queue.isEmpty() && positions.size() <= limit) {
            BlockPos current = queue.removeFirst();
            BlockState state = level.getBlockState(current);
            Edge hinge = doorBlock(state).hinge(state);
            if (hinge != null) {
                hinges.put(cell(facing, pos, current), hinge);
            }
            for (Edge edge : Edge.values()) {
                BlockPos next = current.relative(direction(facing, edge));
                Cell nextCell = cell(facing, pos, next);
                if (!positions.containsKey(nextCell) && isDoorBlock(level, next, facing)) {
                    positions.put(nextCell, next);
                    queue.addLast(next);
                }
            }
        }
        return new Door(facing, pos, new DoorStructure(positions.keySet(), hinges), positions);
    }

    private static boolean isDoorBlock(BlockGetter level, BlockPos pos, Direction facing) {
        BlockState state = level.getBlockState(pos);
        return doorBlock(state) != null
                && state.getValue(DoorBlock.FACING) == facing
                && !state.getValue(DoorBlock.OPEN);
    }

    /**
     * The door that placing a door block at {@code pos} would make: the block joins all doors with the same facing
     * next to it in the plane.
     *
     * @param hinge the edge of the new block if it is a hinge, otherwise null
     */
    public static DoorStructure withBlock(BlockGetter level, BlockPos pos, Direction facing, Edge hinge) {
        Set<Cell> cells = new java.util.HashSet<>();
        Map<Cell, Edge> hinges = new HashMap<>();
        for (Edge edge : Edge.values()) {
            BlockPos next = pos.relative(direction(facing, edge));
            if (!isDoorBlock(level, next, facing)) {
                continue;
            }
            Door door = find(level, next);
            door.positions().forEach((cell, position) -> cells.add(cell(facing, pos, position)));
            door.structure().hinges().forEach((cell, edgeOfHinge) ->
                    hinges.put(cell(facing, pos, door.positions().get(cell)), edgeOfHinge));
        }
        return new DoorStructure(cells, hinges).with(new Cell(0, 0), hinge);
    }

    /** The message for a door problem. */
    public static Component message(DoorStructure.Problem problem) {
        String key = "yacc.door.problem." + problem.name().toLowerCase(java.util.Locale.ROOT);
        return problem == DoorStructure.Problem.TOO_LARGE
                ? Component.translatable(key, maxSize(), maxSize())
                : Component.translatable(key);
    }

    /**
     * Turns the whole door a quarter turn clockwise (seen from above) around the vertical axis through its first
     * hinge, or through {@code pos} if it has none: the dialog changes the facing of the whole door (task 10.5). The
     * door only turns if there is space for it; otherwise the player gets a message.
     *
     * @return true if the door was found (turned or not)
     */
    public static boolean rotate(Level level, BlockPos pos, Player player) {
        Door door = find(level, pos);
        if (door == null) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }
        BlockPos pivot = door.structure().hinges().keySet().stream()
                .findFirst()
                .map(door.positions()::get)
                .orElse(pos);
        Set<BlockPos> own = Set.copyOf(door.positions().values());
        Map<BlockPos, BlockPos> targets = new LinkedHashMap<>();
        for (BlockPos from : own) {
            BlockPos to = pivot.offset(from.subtract(pivot).rotate(Rotation.CLOCKWISE_90));
            if (!own.contains(to) && !level.getBlockState(to).canBeReplaced()) {
                if (player != null) {
                    de.joernott.yacc.compat.Compat.message(player, Component.translatable("yacc.door.no_space"), true);
                }
                return true;
            }
            targets.put(from, to);
        }
        // Take the blocks out with their skins, without dropping the skins, then put them in their new places
        record Moved(BlockState state, CopycatBlockEntity.SkinState skins) {}
        Map<BlockPos, Moved> moved = new HashMap<>();
        for (BlockPos from : own) {
            BlockState state = level.getBlockState(from);
            CopycatBlockEntity.SkinState skins = level.getBlockEntity(from) instanceof CopycatBlockEntity entity
                    ? entity.skinState()
                    : new CopycatBlockEntity.SkinState(Map.of(), true, Map.of());
            moved.put(from, new Moved(state.setValue(DoorBlock.FACING, door.facing().getClockWise()), skins));
            level.removeBlockEntity(from);
            level.setBlock(from, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        List<BlockPos> changed = new ArrayList<>(own);
        targets.forEach((from, to) -> {
            Moved block = moved.get(from);
            level.setBlock(to, block.state(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            if (level.getBlockEntity(to) instanceof CopycatBlockEntity entity) {
                entity.replaceSkins(block.skins());
            }
            changed.add(to);
        });
        for (BlockPos changedPos : changed) {
            level.updateNeighborsAt(changedPos, level.getBlockState(changedPos).getBlock());
        }
        level.playSound(null, pivot, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.5f, 0.8f);
        return true;
    }
}
