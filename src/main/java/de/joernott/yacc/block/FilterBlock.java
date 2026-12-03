package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Side;
import java.util.Map;
import de.joernott.yacc.blockentity.FilterBlockEntity;
import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Shapes;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.filter.FilterEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The filter block (concept, "Filter block"; sprint 13): a full block with one skin that lets some entities pass and
 * stops the others. The collision shape depends on the entity: empty if it may pass, full otherwise. Without an
 * entity (pathfinding) it is always full, so mobs treat it as a solid block (task 13.3).
 */
public class FilterBlock extends CopycatBlock {
    /** True while a redstone signal reaches the block (task 13.6). */
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    /** The slot of filter blocks before sprint 17, now the top. */
    private static final String LEGACY_SLOT = "skin";
    /** The slot of the top face, the first slot. */
    public static final String SLOT = "top";
    /** The slots of the six faces (sprint 17), named after the sides. */
    private static final java.util.EnumMap<Side, String> FACE_SLOTS = new java.util.EnumMap<>(Map.of(
            Side.UP, "top",
            Side.DOWN, "bottom",
            Side.NORTH, "north",
            Side.SOUTH, "south",
            Side.WEST, "west",
            Side.EAST, "east"));
    private static final List<SkinSlot> SLOTS = List.of(
            SkinSlot.normal("top"),
            SkinSlot.normal("bottom"),
            SkinSlot.normal("north"),
            SkinSlot.normal("south"),
            SkinSlot.normal("west"),
            SkinSlot.normal("east"));
    private static final Shape SHAPE =
            new Shape(Shapes.boxFaces(Box.FULL, FACE_SLOTS::get), List.of(Box.FULL), List.of(Box.FULL));

    public FilterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    public List<SkinSlot> slots() {
        return SLOTS;
    }

    /** Before sprint 17 a filter block had one skin for all its faces. */
    @Override
    public Map<String, String> legacySlots() {
        return Map.of(LEGACY_SLOT, SLOT);
    }

    @Override
    public Map<String, String> legacyFollows() {
        Map<String, String> follows = new java.util.HashMap<>();
        FACE_SLOTS.values().stream().filter(slot -> !slot.equals(SLOT)).forEach(slot -> follows.put(slot, SLOT));
        return follows;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FilterBlockEntity(pos, state);
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    /** The player who places the block owns it (task 13.5). */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof FilterBlockEntity entity) {
            entity.setOwner(player);
        }
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext
                && entityContext.getEntity() != null
                && passes(state, level, pos, entityContext.getEntity())) {
            return net.minecraft.world.phys.shapes.Shapes.empty();
        }
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    /** True if the entity may pass through the block at {@code pos}. */
    public static boolean passes(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return level.getBlockEntity(pos) instanceof FilterBlockEntity filter
                && filter.settings().passes(FilterEntities.subject(entity), state.getValue(POWERED));
    }

    @Override
    //? if >=1.21.2 {
    /*protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighbour,
            net.minecraft.world.level.redstone.Orientation neighbourPos,
            boolean moving) {
    *///?} else {
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean moving) {
    //?}
        if (!level.isClientSide()) {
            updatePower(level, pos);
        }
        super.neighborChanged(state, level, pos, neighbour, neighbourPos, moving);
    }

    /** A new filter block joins the redstone signal of the filter blocks it touches (task 13.13). */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide() && !oldState.is(this)) {
            updatePower(level, pos);
        }
    }

    /** Without this block, the filter blocks it connected may lose the signal it passed on (task 13.13). */
    @Override
    protected void removed(BlockState state, Level level, BlockPos pos) {
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (level.getBlockState(next).getBlock() instanceof FilterBlock) {
                updatePower(level, next);
            }
        }
    }

    /**
     * A redstone signal at one filter block reaches all filter blocks connected to it (task 13.13): they are powered
     * together, so that a wall of filter blocks switches as a whole.
     */
    public static void updatePower(Level level, BlockPos pos) {
        java.util.Set<BlockPos> group = connected(level, pos);
        boolean powered = false;
        for (BlockPos member : group) {
            if (level.hasNeighborSignal(member)) {
                powered = true;
                break;
            }
        }
        for (BlockPos member : group) {
            BlockState state = level.getBlockState(member);
            if (state.getValue(POWERED) != powered) {
                level.setBlock(member, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            }
        }
    }

    /** The most filter blocks that are connected to each other (settings and redstone). */
    public static final int MAX_CONNECTED = 4096;

    /**
     * The positions of the filter block at {@code pos} and of all filter blocks connected to it, sharing a face
     * directly or through others, up to {@link #MAX_CONNECTED}. Empty if there is no filter block at {@code pos}.
     */
    public static java.util.Set<BlockPos> connected(Level level, BlockPos pos) {
        java.util.Set<BlockPos> found = new java.util.LinkedHashSet<>();
        if (!(level.getBlockState(pos).getBlock() instanceof FilterBlock)) {
            return found;
        }
        found.add(pos.immutable());
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>(found);
        while (!queue.isEmpty() && found.size() < MAX_CONNECTED) {
            BlockPos current = queue.removeFirst();
            for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
                BlockPos next = current.relative(direction);
                if (!found.contains(next)
                        && level.isLoaded(next)
                        && level.getBlockState(next).getBlock() instanceof FilterBlock
                        && found.size() < MAX_CONNECTED) {
                    found.add(next);
                    queue.addLast(next);
                }
            }
        }
        return found;
    }

    /**
     * No faces between two filter blocks, like glass: the see-through wireframes of empty blocks would flicker where
     * they meet (task 13.10).
     */
    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacent, net.minecraft.core.Direction direction) {
        return adjacent.getBlock() instanceof FilterBlock || super.skipRendering(state, adjacent, direction);
    }

    /** Mobs never plan a path through the block: it is a trap or an obstacle for them. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    //? if >=26.1 {
    /*// Since 1.21.2 light depends on the block state only: light passes clear filter blocks (empty, see-through or
    // glowing skin, CLEAR), and is stopped by the others
    @Override
    protected int getLightDampening(BlockState state) {
        return state.getValue(CLEAR) ? 0 : 15;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return state.getValue(CLEAR);
    }
    *///?} elif >=1.21.2 {
    /*// Since 1.21.2 light depends on the block state only: light passes clear filter blocks (empty, see-through or
    // glowing skin, CLEAR), and is stopped by the others
    @Override
    protected int getLightBlock(BlockState state) {
        return state.getValue(CLEAR) ? 0 : 15;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return state.getValue(CLEAR);
    }
    *///?} else {
    /** Light passes like through the skin block (task 13.7). */
    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        BlockState skin = skin(level, pos);
        return skin == null ? 0 : skin.getLightBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        BlockState skin = skin(level, pos);
        return skin == null || skin.propagatesSkylightDown(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }
    //?}

    /** The skin block, from a block entity that exists already (the light engine runs on other threads). */
    private static BlockState skin(BlockGetter level, BlockPos pos) {
        // Level returns null off its thread and chunks do not create block entities here
        BlockEntity entity = level.getBlockEntity(pos);
        return entity instanceof FilterBlockEntity filter ? filter.shown(SLOT).blockState() : null;
    }
}
