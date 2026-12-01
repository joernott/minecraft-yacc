package de.joernott.yacc.block;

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

    private static final String SLOT = "skin";
    private static final List<SkinSlot> SLOTS = List.of(SkinSlot.normal(SLOT));
    private static final Shape SHAPE = new Shape(Shapes.boxFaces(Box.FULL, side -> SLOT), List.of(Box.FULL), List.of());

    public FilterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public List<SkinSlot> slots() {
        return SLOTS;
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
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean moving) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        }
        super.neighborChanged(state, level, pos, neighbour, neighbourPos, moving);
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

    /** The skin block, from a block entity that exists already (the light engine runs on other threads). */
    private static BlockState skin(BlockGetter level, BlockPos pos) {
        // Level returns null off its thread and chunks do not create block entities here
        BlockEntity entity = level.getBlockEntity(pos);
        return entity instanceof FilterBlockEntity filter ? filter.skin(SLOT).blockState() : null;
    }
}
