package de.joernott.yacc.block;

import de.joernott.yacc.blockentity.DoorBlockEntity;
import de.joernott.yacc.core.door.DoorShapes;
import de.joernott.yacc.core.door.DoorStructure;
import de.joernott.yacc.core.door.DoorStructure.Edge;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.door.DoorMotion;
import de.joernott.yacc.door.DoorWorld;
import de.joernott.yacc.skin.Skin;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A door extension block (concept, "Scalable door"; task 10.1): a panel 3/16 thick with one skin slot. Door blocks
 * with the same {@code facing} that are connected in their plane form a door ({@link DoorWorld}). Extensions can
 * only be placed against a door block, in its plane (task 10.2). {@link DoorHingeBlock} adds the hinge.
 */
public class DoorBlock extends CopycatBlock {
    /** The side the front of the door faces; the panel lies at the back of the block, like vanilla doors. */
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    /** True while the door is open; {@code facing} stays the facing of the closed door (sprint 11). */
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    /** The hinge edge of the wing an open block belongs to: its panel lies at that side of the block. */
    public static final EnumProperty<DoorEdgeState> WING = EnumProperty.create("wing", DoorEdgeState.class);
    /** The halves of the split middle block of an open door with two hinges. */
    public static final EnumProperty<DoorPartState> PART = DoorPartState.PROPERTY;
    /** True if the door was opened by redstone and is still powered. */
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /**
     * Context (sprint 39): a block of the same door is below. Door skins show the lower half of the door texture on
     * the bottom row and the upper half on the rows above (task 12.2). Until 0.6.0 this was the block state property
     * {@code bottom}.
     */
    public static final int UPPER = 1;

    /** Context: the bits above {@link #UPPER} hold the hinge style an extension shows, plus one (0: its own). */
    private static final int STYLE_SHIFT = 1;
    /** Extensions only: the edge where a closed extension in line with a hinge shows its knuckles (task 13.14). */
    public static final EnumProperty<DoorKnucklesState> KNUCKLES = DoorKnucklesState.PROPERTY;
    /**
     * The style of the hinges of a door (sprint 19), a property of its hinge blocks. Extensions show the style of
     * the hinge in their line and have no such property since sprint 39; use {@link #hingeStyle(BlockGetter,
     * BlockPos)}.
     */
    public static final EnumProperty<DoorHingeStyleState> HINGE_STYLE = DoorHingeStyleState.PROPERTY;

    private static final List<SkinSlot> SLOTS = List.of(
            new SkinSlot(DoorShapes.FRONT_SLOT, SkinSlot.Kind.DOOR),
            new SkinSlot(DoorShapes.BACK_SLOT, SkinSlot.Kind.DOOR),
            new SkinSlot(DoorShapes.EDGE_SLOT, SkinSlot.Kind.DOOR),
            new SkinSlot(DoorShapes.HINGE_SLOT, SkinSlot.Kind.HINGE));

    public DoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition
                .any()
                .setValue(FACING, Direction.NORTH)
                .setValue(OPEN, false)
                .setValue(WING, DoorEdgeState.LEFT)
                .setValue(PART, DoorPartState.FULL)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, OPEN, WING, PART, POWERED);
        if (!isHinge()) {
            builder.add(KNUCKLES);
        }
    }

    @Override
    public List<SkinSlot> slots() {
        return SLOTS;
    }

    /** Before sprint 17 a door block had one skin for all its faces. */
    @Override
    public Map<String, String> legacySlots() {
        return Map.of(DoorShapes.SLOT, DoorShapes.FRONT_SLOT);
    }

    @Override
    public Map<String, String> legacyFollows() {
        return Map.of(
                DoorShapes.BACK_SLOT, DoorShapes.FRONT_SLOT,
                DoorShapes.EDGE_SLOT, DoorShapes.FRONT_SLOT,
                DoorShapes.HINGE_SLOT, DoorShapes.FRONT_SLOT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DoorBlockEntity(pos, state);
    }

    /** The edge of the hinge, or null for an extension. */
    public Edge hinge(BlockState state) {
        return null;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        Shape shape;
        if (state.getValue(OPEN)) {
            shape = DoorShapes.open(state.getValue(WING).edge(), state.getValue(PART).isHalf());
        } else {
            Edge hinge = hinge(state);
            if (hinge == null && state.hasProperty(KNUCKLES)) {
                hinge = state.getValue(KNUCKLES).edge();
            }
            // An extension has the small knuckles here; the style of its door comes with the context
            DoorHingeStyleState style =
                    state.hasProperty(HINGE_STYLE) ? state.getValue(HINGE_STYLE) : DoorHingeStyleState.SMALL;
            shape = hinge == null ? DoorShapes.panel() : DoorShapes.hinge(hinge, style.style());
        }
        return shape.facing(Side.values()[state.getValue(FACING).ordinal()]);
    }

    /**
     * What a door block shows because of its neighbours (sprint 39): whether a block of the door is below it, and for
     * a closed extension with knuckles the hinge style of the hinge in its line.
     */
    @Override
    public int context(BlockGetter level, BlockPos pos, BlockState state) {
        int context = upper(level, pos, state) ? UPPER : 0;
        if (state.hasProperty(KNUCKLES) && !state.getValue(OPEN) && state.getValue(KNUCKLES) != DoorKnucklesState.NONE) {
            BlockState hinge = hingeInLine(level, pos, state.getValue(FACING));
            if (hinge != null) {
                context |= (hinge.getValue(HINGE_STYLE).ordinal() + 1) << STYLE_SHIFT;
            }
        }
        return context;
    }

    @Override
    protected Shape contextShape(Shape shape, BlockState state, int context) {
        int style = context >> STYLE_SHIFT;
        if (style == 0 || !state.hasProperty(KNUCKLES) || state.getValue(OPEN)) {
            return shape;
        }
        Edge edge = state.getValue(KNUCKLES).edge();
        if (edge == null) {
            return shape;
        }
        Shape styled = DoorShapes.hinge(edge, DoorHingeStyleState.values()[style - 1].style())
                .facing(Side.values()[state.getValue(FACING).ordinal()]);
        return new Shape(styled.faces(), shape.boxes(), shape.occlusion());
    }

    /** True if a block of the same door is below, closed or open like this one. */
    public static boolean upper(BlockGetter level, BlockPos pos, BlockState state) {
        BlockState below = level.getBlockState(pos.below());
        return below.getBlock() instanceof DoorBlock
                && below.getValue(FACING) == state.getValue(FACING)
                && below.getValue(OPEN) == state.getValue(OPEN);
    }

    /**
     * The hinge style of the door of the block: that of the block if it is a hinge, else that of the hinge in its
     * line or of any hinge of its door; small if there is none.
     */
    public static DoorHingeStyleState hingeStyle(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.hasProperty(HINGE_STYLE)) {
            return state.getValue(HINGE_STYLE);
        }
        if (!(state.getBlock() instanceof DoorBlock)) {
            return DoorHingeStyleState.SMALL;
        }
        BlockState hinge = hingeInLine(level, pos, state.getValue(FACING));
        if (hinge != null) {
            return hinge.getValue(HINGE_STYLE);
        }
        DoorWorld.Door door = DoorWorld.find(level, pos);
        if (door != null) {
            for (BlockPos other : door.positions().values()) {
                BlockState otherState = level.getBlockState(other);
                if (otherState.hasProperty(HINGE_STYLE)) {
                    return otherState.getValue(HINGE_STYLE);
                }
            }
        }
        return DoorHingeStyleState.SMALL;
    }

    /** The closed hinge in the line through {@code pos}, as {@link #withKnuckles} looks for it, or null. */
    @org.jetbrains.annotations.Nullable
    private static BlockState hingeInLine(BlockGetter level, BlockPos pos, Direction facing) {
        BlockState hinge = hingeInLine(level, pos, facing, Direction.UP, Edge.LEFT, Edge.RIGHT);
        return hinge != null
                ? hinge
                : hingeInLine(level, pos, facing, DoorWorld.direction(facing, Edge.LEFT), Edge.BOTTOM, Edge.TOP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clicked = context.getClickedFace();
        BlockState against = level.getBlockState(pos.relative(clicked.getOpposite()));
        Direction facing;
        Edge hinge;
        if (against.getBlock() instanceof DoorBlock && against.getValue(OPEN)) {
            return refuse(context, Component.translatable("yacc.door.open"));
        }
        if (against.getBlock() instanceof DoorBlock) {
            // Joining a door: in its plane, with its facing
            facing = against.getValue(FACING);
            if (clicked.getAxis() == facing.getAxis()) {
                return refuse(context, Component.translatable("yacc.door.not_in_plane"));
            }
            hinge = isHinge() ? DoorWorld.edge(facing, clicked) : null;
        } else if (!isHinge()) {
            // An extension against another block joins a door block next to it in its plane (task 11.8)
            facing = neighbouringDoor(level, pos, context.getHorizontalDirection());
            if (facing == null) {
                return refuse(context, Component.translatable("yacc.door.needs_hinge"));
            }
            hinge = null;
        } else {
            // A new door: the hinge is on the side of the block it is placed against
            Direction attached = clicked.getOpposite();
            Direction towardsPlayer = context.getHorizontalDirection().getOpposite();
            facing = attached.getAxis() != towardsPlayer.getAxis() ? towardsPlayer : attached.getClockWise();
            hinge = DoorWorld.edge(facing, attached);
        }
        DoorStructure door = DoorWorld.withBlock(level, pos, facing, hinge);
        DoorStructure.Problem problem = door.problem(DoorWorld.maxSize());
        if (problem != null) {
            return refuse(context, DoorWorld.message(problem));
        }
        return withLayout(level, pos, withHinge(defaultBlockState().setValue(FACING, facing), hinge));
    }

    /**
     * The facing of a door with a block next to {@code pos} in the plane of that door, or null. If there are doors
     * with different facings, the one that faces the player (or looks away) wins.
     */
    private static Direction neighbouringDoor(Level level, BlockPos pos, Direction looking) {
        Direction found = null;
        for (Direction direction : Direction.values()) {
            BlockState neighbour = level.getBlockState(pos.relative(direction));
            if (!(neighbour.getBlock() instanceof DoorBlock) || neighbour.getValue(OPEN)) {
                continue;
            }
            Direction facing = neighbour.getValue(FACING);
            if (facing.getAxis() == direction.getAxis()) {
                continue;
            }
            if (found == null || facing.getAxis() == looking.getAxis()) {
                found = facing;
            }
        }
        return found;
    }

    /** The state with {@code knuckles} set from the blocks around it. */
    public static BlockState withLayout(BlockGetter level, BlockPos pos, BlockState state) {
        return withKnuckles(level, pos, state);
    }

    /**
     * The state with {@code knuckles} set (extensions only): a closed extension shows the knuckles of a hinge in the
     * same line along the axis of the door, connected through closed blocks of the door (task 13.14). Hinges at the
     * left or right edge are looked for above and below, hinges at the bottom or top edge to the left and right.
     */
    public static BlockState withKnuckles(BlockGetter level, BlockPos pos, BlockState state) {
        if (!state.hasProperty(KNUCKLES)) {
            return state;
        }
        Edge edge = null;
        if (!state.getValue(OPEN)) {
            BlockState hinge = hingeInLine(level, pos, state.getValue(FACING));
            edge = hinge == null ? null : ((DoorBlock) hinge.getBlock()).hinge(hinge);
        }
        return state.setValue(KNUCKLES, DoorKnucklesState.of(edge));
    }

    /** The hinge block at the edge {@code first} or {@code second} in the line through {@code pos}, or null. */
    private static BlockState hingeInLine(
            BlockGetter level, BlockPos pos, Direction facing, Direction line, Edge first, Edge second) {
        int max = DoorWorld.maxSize();
        for (Direction direction : List.of(line, line.getOpposite())) {
            BlockPos current = pos;
            for (int i = 0; i < max; i++) {
                current = current.relative(direction);
                BlockState state = level.getBlockState(current);
                if (!(state.getBlock() instanceof DoorBlock door)
                        || state.getValue(OPEN)
                        || state.getValue(FACING) != facing) {
                    break;
                }
                Edge hinge = door.hinge(state);
                if (hinge == first || hinge == second) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    //? if >=1.21.2 {
    /*protected BlockState updateShape(
            BlockState state,
            net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks,
            BlockPos pos,
            Direction direction,
            BlockPos neighbourPos,
            BlockState neighbour,
            RandomSource random) {
    *///?} else {
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighbour,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighbourPos) {
    //?}
        return withKnuckles(level, pos, state);
    }

    /**
     * The skins as shown by a door block: door skins show their upper half above the bottom row.
     *
     * @param upper true if a block of the door is below ({@link #UPPER} of the context)
     */
    public static Map<String, Skin> displaySkins(boolean upper, Map<String, Skin> skins) {
        if (!upper || skins.values().stream().noneMatch(Skin::isDoor)) {
            return skins;
        }
        Map<String, Skin> shown = new HashMap<>();
        skins.forEach((slot, skin) -> shown.put(slot, skin.isDoor() ? skin.toggled() : skin));
        return shown;
    }

    /** True for hinge blocks. */
    protected boolean isHinge() {
        return false;
    }

    /** The state with the hinge at the edge (hinge blocks only). */
    protected BlockState withHinge(BlockState state, Edge hinge) {
        return state;
    }

    /** No block is placed; the player learns why (once, from the server). */
    private static BlockState refuse(BlockPlaceContext context, Component message) {
        Player player = context.getPlayer();
        if (player != null && !context.getLevel().isClientSide()) {
            de.joernott.yacc.compat.Compat.message(player, message, true);
        }
        return null;
    }

    /**
     * Right-click with an empty hand opens and closes the door (task 11.2). A door without a hinge tells the player
     * that it needs one (task 10.6). Sneaking opens the dialog.
     */
    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (!level.isClientSide()) {
            DoorMotion.toggle(level, pos, player);
        }
        return de.joernott.yacc.compat.Compat.success(level);
    }

    /**
     * Redstone (task 11.2): a door opens when a signal reaches one of its blocks and closes when the signal ends.
     * While it is open, the hinge checks regularly whether the signal at the closed door has ended.
     */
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
            DoorMotion.updatePower(level, pos);
        }
        super.neighborChanged(state, level, pos, neighbour, neighbourPos, moving);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        DoorMotion.updatePower(level, pos);
    }

    /** A hinge that joins a door takes the hinge style of that door (sprint 19). */
    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @org.jetbrains.annotations.Nullable net.minecraft.world.entity.LivingEntity placer,
            net.minecraft.world.item.ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide() || !isHinge()) {
            return;
        }
        DoorWorld.Door door = DoorWorld.find(level, pos);
        if (door == null) {
            return;
        }
        for (BlockPos other : door.positions().values()) {
            BlockState neighbour = level.getBlockState(other);
            if (!other.equals(pos) && neighbour.hasProperty(HINGE_STYLE)) {
                BlockState current = level.getBlockState(pos);
                if (current.hasProperty(HINGE_STYLE)
                        && current.getValue(HINGE_STYLE) != neighbour.getValue(HINGE_STYLE)) {
                    level.setBlock(pos, current.setValue(HINGE_STYLE, neighbour.getValue(HINGE_STYLE)), Block.UPDATE_CLIENTS);
                    redraw(level, door);
                }
                return;
            }
        }
    }

    /**
     * Draws the blocks of a door again on the clients: the extensions show the style of a hinge that may be several
     * blocks away, and a change of its state only redraws the blocks next to it.
     */
    private static void redraw(Level level, DoorWorld.Door door) {
        for (BlockPos other : door.positions().values()) {
            BlockState state = level.getBlockState(other);
            level.sendBlockUpdated(other, state, state, Block.UPDATE_CLIENTS);
        }
    }

    /** Sets the hinge style of the whole door of the block (sprint 19, decision H3); false if it is no closed door. */
    public static boolean setHingeStyle(Level level, BlockPos pos, DoorHingeStyleState style) {
        DoorWorld.Door door = DoorWorld.find(level, pos);
        if (door == null) {
            return false;
        }
        for (BlockPos other : door.positions().values()) {
            BlockState state = level.getBlockState(other);
            if (state.hasProperty(HINGE_STYLE) && state.getValue(HINGE_STYLE) != style) {
                level.setBlock(other, state.setValue(HINGE_STYLE, style), Block.UPDATE_CLIENTS);
            }
        }
        redraw(level, door);
        return true;
    }

    /**
     * A door block that joins a door takes the first skin of that door (sprint 18, decision O5), if the player has one
     * item of it (nothing is used in creative mode).
     */
    @Override
    protected void placedWithoutSkin(Level level, BlockPos pos, Player player) {
        if (level.isClientSide()
                || !(level.getBlockEntity(pos) instanceof de.joernott.yacc.blockentity.CopycatBlockEntity entity)) {
            return;
        }
        DoorWorld.Door door = DoorWorld.find(level, pos);
        if (door == null) {
            return;
        }
        for (BlockPos other : door.positions().values()) {
            if (!other.equals(pos)
                    && level.getBlockEntity(other) instanceof de.joernott.yacc.blockentity.CopycatBlockEntity block) {
                Skin skin = block.shown(block.slots().get(0).id());
                if (!skin.isEmpty()) {
                    de.joernott.yacc.skin.SkinActions.applyFirst(level, pos, player, entity, skin.item());
                    return;
                }
            }
        }
    }

    /** The copy of a split half holds no skin of its own: it drops nothing when it is broken. */
    @Override
    public boolean dropsSkins(BlockState state) {
        return state.getValue(PART) != DoorPartState.HALF_COPY;
    }

    /** The dialog and the wrench turn the whole door (task 10.5). */
    @Override
    public boolean rotateInLevel(Level level, BlockPos pos, BlockState state, Player player) {
        return DoorWorld.rotate(level, pos, player);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    /** Mirroring turns the door and swaps the left and right wing of an open door. */
    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state.rotate(mirror.getRotation(state.getValue(FACING)));
        if (mirror == Mirror.NONE) {
            return mirrored;
        }
        mirrored = mirrored.setValue(WING, state.getValue(WING).mirrored());
        return state.hasProperty(KNUCKLES)
                ? mirrored.setValue(KNUCKLES, state.getValue(KNUCKLES).mirrored())
                : mirrored;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public String brushKind() {
        return "door";
    }
}
