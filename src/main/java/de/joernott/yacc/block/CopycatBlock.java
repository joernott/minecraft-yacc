package de.joernott.yacc.block;

import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.menu.CopycatMenu;
import de.joernott.yacc.platform.Platform;
import de.joernott.yacc.skin.SkinActions;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import de.joernott.yacc.skin.Skin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The base of all yacc blocks: skin slots, the shape from {@code core}, the dialog, skins by right-click,
 * drops and light from skins.
 */
public abstract class CopycatBlock extends Block implements EntityBlock {
    private final Map<BlockState, Shape> shapes = new ConcurrentHashMap<>();
    private final Map<BlockState, Shape> solids = new ConcurrentHashMap<>();
    private final Map<BlockState, VoxelShape> voxelShapes = new ConcurrentHashMap<>();
    private final Map<BlockState, VoxelShape> occlusionShapes = new ConcurrentHashMap<>();
    private final Map<BlockState, VoxelShape> clickShapes = new ConcurrentHashMap<>();

    /**
     * True if the block hides nothing behind it: a skin slot is empty (the wireframe), a skin is see-through like
     * glass, or a skin glows (task 13.12). Minecraft remembers which faces a block hides per pair of block states, not
     * per position, so the skins must show in the state: otherwise a glass roof hides the top of the block below it
     * and a stone roof does not, depending on which one Minecraft saw first. Clear blocks hide no faces of their
     * neighbours and let light through, so that a glowing skin lights all sides of the block.
     */
    public static final BooleanProperty CLEAR = BooleanProperty.create("clear");

    protected CopycatBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CLEAR);
    }

    /**
     * True if a block with these skins hides nothing behind it ({@link #CLEAR}).
     *
     * @param light the light of the skins
     */
    public boolean isClear(Map<String, Skin> skins, int light) {
        for (SkinSlot slot : slots()) {
            Skin skin = skins.get(slot.id());
            BlockState skinState = skin == null ? null : skin.blockState();
            if (skinState == null || !skinState.canOcclude()) {
                return true;
            }
        }
        // Light leaves full blocks on all sides anyway
        return light > 0 && !isFullCube();
    }

    /** The skin slots of the block, in the order of the dialog. */
    public abstract List<SkinSlot> slots();

    /**
     * The slots of blocks saved before sprint 17 (0.5.0 and older) that were renamed: old ID to new ID. Their
     * skins move to the new slot when the block is loaded.
     */
    public Map<String, String> legacySlots() {
        return Map.of();
    }

    /**
     * The new slots of blocks saved before sprint 17 that show the skin of another slot until they get their own
     * (decision S5): new slot to the slot whose skin it shows.
     */
    public Map<String, String> legacyFollows() {
        return Map.of();
    }

    /** The block state that the item shows. */
    public BlockState itemState() {
        return defaultBlockState();
    }

    /** The shape of a block state, turned and mirrored as the state requires. Computed once per state. */
    protected abstract Shape computeShape(BlockState state);

    /** The shape of a block state (cached). */
    public final Shape shape(BlockState state) {
        return shapes.computeIfAbsent(shapeKey(state), this::computeShape);
    }

    /**
     * The boxes and the occlusion of a block state, as {@link #computeShape} gives them; the faces may be missing
     * (task 36.2). Minecraft asks for the boxes of every block state when it starts, on servers too, but the faces
     * are only needed when a block is drawn or clicked. Blocks whose faces are expensive (roofs) override it.
     */
    protected Shape computeSolid(BlockState state) {
        return shape(state);
    }

    /** The boxes and the occlusion of a block state (cached); its faces may be missing. */
    public final Shape solid(BlockState state) {
        BlockState key = shapeKey(state);
        Shape shape = shapes.get(key);
        return shape != null ? shape : solids.computeIfAbsent(key, this::computeSolid);
    }

    /**
     * What the look of the block takes from its neighbours without a block state for it (task 34.2), e.g. the ridge
     * of a shingled roof that meets another one. Asked when the block is drawn and when it is clicked; a change of a
     * neighbour redraws the block anyway. 0 for nothing.
     */
    public int context(BlockGetter level, BlockPos pos, BlockState state) {
        return 0;
    }

    /** The faces that a context adds to the shape of the state, turned and mirrored as the state requires. */
    protected List<de.joernott.yacc.core.geometry.Face> contextFaces(BlockState state, int context) {
        return List.of();
    }

    private record ContextKey(BlockState state, int context) {}

    private final Map<ContextKey, Shape> contextShapes = new ConcurrentHashMap<>();

    /** The shape of a block state with the faces of a context (cached); its boxes are those of the state. */
    public final Shape shape(BlockState state, int context) {
        Shape shape = shape(state);
        if (context == 0) {
            return shape;
        }
        return contextShapes.computeIfAbsent(
                new ContextKey(shapeKey(state), context), key -> contextShape(shape, key.state(), key.context()));
    }

    /**
     * The shape of a block state in a context: by default the shape of the state with the faces of {@link
     * #contextFaces}. Blocks may replace the faces (the hinge style of door extensions, sprint 39); the boxes must
     * stay those of the state.
     */
    protected Shape contextShape(Shape shape, BlockState state, int context) {
        List<de.joernott.yacc.core.geometry.Face> faces = new java.util.ArrayList<>(shape.faces());
        faces.addAll(contextFaces(state, context));
        return new Shape(faces, shape.boxes(), shape.occlusion());
    }

    /** Forgets the cached shapes, so that a benchmark can measure how long they take (task 33.2). */
    public void forgetShapes() {
        shapes.clear();
        solids.clear();
        voxelShapes.clear();
        occlusionShapes.clear();
        clickShapes.clear();
        contextShapes.clear();
        facingSlots.clear();
    }

    /** The number of different shapes whose boxes were computed so far. */
    public int shapeCount() {
        java.util.Set<BlockState> keys = new java.util.HashSet<>(shapes.keySet());
        keys.addAll(solids.keySet());
        return keys.size();
    }

    /**
     * The state that stands for all states of the same shape (sprint 21): {@link #CLEAR}, {@code waterlogged} and
     * {@code powered} don't change the shape, so the shapes are computed and cached once for them.
     */
    protected BlockState shapeKey(BlockState state) {
        BlockState key = state;
        if (key.hasProperty(CLEAR)) {
            key = key.setValue(CLEAR, false);
        }
        if (key.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED)) {
            key = key.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false);
        }
        if (key.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED)) {
            key = key.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false);
        }
        return key;
    }

    /**
     * The block state after a quarter turn clockwise, used by the dialog and by wrenches. The default turns the
     * horizontal {@code facing}, if the block has one.
     */
    public BlockState rotateClockwise(BlockState state) {
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            return state.setValue(
                    HorizontalDirectionalBlock.FACING,
                    state.getValue(HorizontalDirectionalBlock.FACING).getClockWise());
        }
        return state;
    }

    /**
     * Turns the block in the world a quarter turn clockwise (dialog and wrench). Blocks that belong to a larger
     * structure (doors) turn the whole structure.
     *
     * @param player the player who turns it, or null
     * @return true if the block can be turned
     */
    public boolean rotateInLevel(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState rotated = rotateClockwise(state);
        if (rotated != state && !level.isClientSide()) {
            level.setBlock(pos, rotated, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.5f, 0.8f);
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CopycatBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        List<Box> click = clickBoxes(state);
        return click == null
                ? voxelShape(state)
                : clickShapes.computeIfAbsent(shapeKey(state), s -> toVoxelShape(clickBoxes(s)));
    }

    /**
     * The boxes a player can click and that are outlined, if they differ from the collision (task 31.3): the figures
     * of weather vanes. Null for the collision boxes of the shape.
     */
    protected List<Box> clickBoxes(BlockState state) {
        return null;
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return voxelShape(state);
    }

    private VoxelShape voxelShape(BlockState state) {
        return voxelShapes.computeIfAbsent(shapeKey(state), s -> toVoxelShape(solid(s).boxes()));
    }

    private static VoxelShape toVoxelShape(List<Box> boxes) {
        // Joined without optimizing after every box (Shapes.or does), optimized once at the end
        VoxelShape result = net.minecraft.world.phys.shapes.Shapes.empty();
        for (Box box : boxes) {
            result = net.minecraft.world.phys.shapes.Shapes.joinUnoptimized(
                    result,
                    net.minecraft.world.phys.shapes.Shapes.box(
                            box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()),
                    net.minecraft.world.phys.shapes.BooleanOp.OR);
        }
        return result.optimize();
    }

    /**
     * Computes the shapes of all states of the yacc blocks on a background thread. Minecraft computes them when it
     * builds the caches of the block states; the Fabric client does that on the render thread when it joins a server,
     * and if that takes too long, the server drops the client (task 14.4.3).
     */
    public static void precomputeShapes(List<CopycatBlock> blocks) {
        Thread thread = new Thread(() -> {
            long start = System.nanoTime();
            // All cores but one (sprint 21: the anchors doubled the states of the roofs to about 90,000)
            int cores = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
            java.util.concurrent.ForkJoinPool pool = new java.util.concurrent.ForkJoinPool(cores);
            List<BlockState> states = blocks.stream()
                    .flatMap(block -> block.getStateDefinition().getPossibleStates().stream())
                    .toList();
            try {
                pool.submit(() -> states.parallelStream()
                                .forEach(state -> ((CopycatBlock) state.getBlock()).voxelShape(state)))
                        .get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (java.util.concurrent.ExecutionException e) {
                de.joernott.yacc.Yacc.LOGGER.warn("Shapes could not be computed in advance", e.getCause());
            } finally {
                pool.shutdown();
            }
            de.joernott.yacc.Yacc.LOGGER.info(
                    "Shapes of {} block states computed in {} ms on {} threads",
                    states.size(),
                    (System.nanoTime() - start) / 1_000_000,
                    cores);
        }, "yacc shapes");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    /**
     * Light is blocked by the shape, like stairs. Full blocks behave like normal full blocks, so that the light of
     * a glowing skin leaves them like the light of glowstone.
     */
    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return !isFullCube();
    }

    /**
     * True if every state of the block is a full cube. Minecraft asks for the light occlusion while it creates the
     * block states, before the shapes can be computed, so the blocks declare it.
     */
    protected boolean isFullCube() {
        return false;
    }

    @Override
    //? if >=1.21.2 {
    /*protected VoxelShape getOcclusionShape(BlockState state) {
    *///?} else {
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
    //?}
        if (state.getValue(CLEAR)) {
            return net.minecraft.world.phys.shapes.Shapes.empty();
        }
        return occlusionShapes.computeIfAbsent(shapeKey(state), s -> toVoxelShape(solid(s).occlusion()));
    }

    /**
     * Faces against the full face of an opaque neighbour are not drawn. Minecraft draws all faces of blocks that hide
     * nothing themselves (clear blocks, doors, filters); faces in the same plane as the face of the neighbour would
     * flicker (task 13.12).
     */
    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacent, Direction direction) {
        //? if >=1.21.2 {
        /*VoxelShape occlusion = adjacent.getOcclusionShape();
        *///?} else {
        VoxelShape occlusion = adjacent.getOcclusionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        //?}
        if (adjacent.canOcclude() && Block.isFaceFull(occlusion, direction.getOpposite())) {
            return true;
        }
        return super.skipRendering(state, adjacent, direction);
    }

    /** Sets {@link #CLEAR} of blocks from older versions, whose state does not show their skins yet. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof CopycatBlockEntity entity) {
            entity.updateClear();
        }
    }

    @Override
    //? if >=1.21.2 {
    /*protected InteractionResult useItemOn(
    *///?} else {
    protected net.minecraft.world.ItemInteractionResult useItemOn(
    //?}
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        return SkinActions.applySkin(level, pos, player, hand, stack, hit)
                ? de.joernott.yacc.compat.Compat.itemSuccess(level)
                : de.joernott.yacc.compat.Compat.itemPass();
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            CopycatMenu.open(serverPlayer, pos);
        }
        return de.joernott.yacc.compat.Compat.success(level);
    }

    //? if >=1.21.5 {
    /*// The skins drop in CopycatBlockEntity.preRemoveSideEffects
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        Platform.INSTANCE.setDynamicLight(level, pos, 0);
        removed(state, level, pos);
    }
    *///?} else {
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (dropsSkins(state) && level.getBlockEntity(pos) instanceof CopycatBlockEntity entity) {
                entity.dropSkins();
            }
            Platform.INSTANCE.setDynamicLight(level, pos, 0);
            if (!level.isClientSide()) {
                removed(state, level, pos);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}

    /** A block placed with a block in the off hand gets it as skin (sprint 18). */
    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @org.jetbrains.annotations.Nullable net.minecraft.world.entity.LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && !SkinActions.applyOffhand(level, pos, player)) {
            placedWithoutSkin(level, pos, player);
        }
    }

    /** Called after a player placed the block without a skin from the off hand (door extensions copy their door). */
    protected void placedWithoutSkin(Level level, BlockPos pos, Player player) {}

    /**
     * The kind of block for the paintbrush (sprint 24, decision P6): sneaking while painting fills the connected
     * blocks of the same kind. Roofs, doors and weather vanes override it; other blocks are a kind of their own.
     */
    public String brushKind() {
        return getClass().getSimpleName();
    }

    /** True if the skins of the block drop when it is broken. */
    public boolean dropsSkins(BlockState state) {
        return true;
    }

    /** Called on the server after the block was removed (not when it changed to another state of itself). */
    protected void removed(BlockState state, Level level, BlockPos pos) {}

    /**
     * True if the skins of the block connect their textures to those of its neighbours (sprint 37, decision C2: the
     * roofs).
     */
    public boolean connectsTextures() {
        return false;
    }

    private final Map<BlockState, String[]> facingSlots = new ConcurrentHashMap<>();

    /**
     * The slot that a block state shows towards a side: the one whose faces cover the largest area seen from there,
     * e.g. the slope of a roof from above and from its low side, the back from its high side. Null if no face looks
     * that way.
     */
    @org.jetbrains.annotations.Nullable
    public String slotFacing(BlockState state, Direction side) {
        return facingSlots.computeIfAbsent(shapeKey(state), this::computeFacingSlots)[side.ordinal()];
    }

    private String[] computeFacingSlots(BlockState state) {
        String[] slots = new String[Direction.values().length];
        for (Direction side : Direction.values()) {
            Map<String, Double> areas = new java.util.HashMap<>();
            for (de.joernott.yacc.core.geometry.Face face : shape(state).faces()) {
                // The area of the face as seen from the side: its area vector along the normal of the side
                List<de.joernott.yacc.core.geometry.Vec3> p = face.positions();
                double x = 0;
                double y = 0;
                double z = 0;
                for (int i = 0; i < p.size(); i++) {
                    de.joernott.yacc.core.geometry.Vec3 a = p.get(i);
                    de.joernott.yacc.core.geometry.Vec3 b = p.get((i + 1) % p.size());
                    x += a.y() * b.z() - a.z() * b.y();
                    y += a.z() * b.x() - a.x() * b.z();
                    z += a.x() * b.y() - a.y() * b.x();
                }
                double area = Math.sqrt(x * x + y * y + z * z) / 2;
                de.joernott.yacc.core.geometry.Vec3 normal = face.normal();
                double seen = area
                        * (normal.x() * side.getStepX() + normal.y() * side.getStepY() + normal.z() * side.getStepZ());
                if (seen > 1e-6) {
                    areas.merge(de.joernott.yacc.core.geometry.Face.skinSlot(face.slot()), seen, Double::sum);
                }
            }
            slots[side.ordinal()] = areas.entrySet().stream()
                    .max(Map.Entry.<String, Double>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                    .map(Map.Entry::getKey)
                    .orElse(null);
        }
        return slots;
    }

    /**
     * Towards the models of other blocks, a block that connects textures appears as the skin it shows on that side
     * (task 37.1): mods with connected textures ask for it to decide whether a neighbour continues their texture.
     * Only towards yacc blocks that connect textures themselves (decision C2): an ordinary block next to a roof would
     * otherwise connect to the roof, while the roof does not connect to it.
     *
     * @param skins the skins of the block at the position, as the level gives them to models
     */
    public BlockState appearance(
            BlockState state,
            net.minecraft.world.level.BlockGetter level,
            Direction side,
            @org.jetbrains.annotations.Nullable BlockPos queryPos,
            java.util.function.Supplier<Map<String, Skin>> skins) {
        if (!connectsTextures()
                || queryPos == null
                || !(level.getBlockState(queryPos).getBlock() instanceof CopycatBlock asking)
                || !asking.connectsTextures()) {
            return state;
        }
        String slot = slotFacing(state, side);
        if (slot == null) {
            return state;
        }
        Map<String, Skin> shown = skins.get();
        Skin skin = shown == null ? null : shown.get(slot);
        BlockState skinState = skin == null ? null : skin.blockState();
        return skinState == null ? state : skinState;
    }

    /** Asked by the models of other blocks on both loaders (NeoForge's and Fabric's block extensions). */
    @Override
    public BlockState getAppearance(
            BlockState state,
            //? if >=26.1 {
            /*net.minecraft.world.level.BlockAndLightGetter level,
            *///?} else {
            net.minecraft.world.level.BlockAndTintGetter level,
            //?}
            BlockPos pos,
            Direction side,
            @org.jetbrains.annotations.Nullable BlockState queryState,
            @org.jetbrains.annotations.Nullable BlockPos queryPos) {
        return appearance(state, level, side, queryPos, () -> {
            // On clients the skins come with the data for models, which is safe to read while chunks are built
            //? if neoforge {
            Map<String, Skin> skins = level.getModelData(pos).get(CopycatBlockEntity.SKINS);
            //?} else {
            /*Map<String, Skin> skins = level.getBlockEntityRenderData(pos) instanceof CopycatBlockEntity.RenderData data
                    ? data.skins()
                    : null;
            *///?}
            if (skins == null && level.getBlockEntity(pos) instanceof CopycatBlockEntity entity) {
                skins = entity.skins();
            }
            return skins;
        });
    }

    //? if neoforge {
    @Override
    public boolean hasDynamicLightEmission(BlockState state) {
        return true;
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return Platform.INSTANCE.dynamicLight(level, pos);
    }
    //?}
}
