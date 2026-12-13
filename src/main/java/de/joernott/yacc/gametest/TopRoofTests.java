package de.joernott.yacc.gametest;

import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.RoofCornerState;
import de.joernott.yacc.block.TopRoofBlock;
import de.joernott.yacc.core.roof.TopRoofShapes.Corner;
import de.joernott.yacc.content.YaccBlocks;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.shapes.CollisionContext;

/** GameTests of the top roof (sprint 5). */
public final class TopRoofTests {
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);
    private static final BlockPos CAP = CENTER.above();

    private TopRoofTests() {}

    public static void ridgeFollowsTheRoofsBelow(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.BOTTOM);
        cap(helper, CAP, Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH));
        double top = helper.getBlockState(CAP)
                .getShape(helper.getLevel(), helper.absolutePos(CAP), CollisionContext.empty())
                .bounds()
                .maxY;
        helper.assertTrue(top > 0.45 && top < 0.65, "The ridge is not half a block high: " + top);
        helper.succeed();
    }

    /**
     * Task 36.3: a cap saved by 0.6.0 or older has lost its form, which was eight properties then; when it is loaded
     * it takes its form from the roofs around it again.
     */
    public static void capsOfOlderVersionsGetTheirFormBack(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.BOTTOM);
        cap(helper, CAP, Half.BOTTOM);
        BlockPos pos = helper.absolutePos(CAP);
        // As loaded from an old world: the default form, and a block entity without the mark of this version
        helper.getLevel().setBlock(
                pos,
                helper.getBlockState(CAP).setValue(TopRoofBlock.FORM, de.joernott.yacc.block.TopRoofForm.FLAT),
                net.minecraft.world.level.block.Block.UPDATE_CLIENTS
                        | net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE);
        var entity = (de.joernott.yacc.blockentity.CopycatBlockEntity) TestCompat.blockEntity(helper, CAP);
        assertSlopes(helper, CAP, Set.of());
        entity.outdate();
        entity.loaded();
        helper.runAfterDelay(5, () -> {
            assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH));
            helper.assertFalse(entity.outdated(), "The cap is still marked as old");
            helper.succeed();
        });
    }

    /**
     * Task 38.2: block states saved by 0.6.0 still load. Their properties that no longer exist are skipped (the form
     * of a cap, the partner of an upper half, the corner of a window roof); the others keep their values.
     */
    public static void blockStatesOfOlderVersionsLoad(GameTestHelper helper) {
        BlockState cap = saved(
                YaccBlocks.TOP_ROOF.get().defaultBlockState()
                        .setValue(TopRoofBlock.HALF, Half.TOP)
                        .setValue(RoofBlock.ANCHOR, true),
                "form", null, "north", "true", "south", "true", "east", "false", "west", "false",
                "north_east", "false", "south_east", "false", "south_west", "false", "north_west", "false");
        helper.assertTrue(
                cap != null && cap.is(YaccBlocks.TOP_ROOF.get()) && cap.getValue(TopRoofBlock.HALF) == Half.TOP
                        && cap.getValue(RoofBlock.ANCHOR),
                "The cap of 0.6.0 was loaded as " + cap);
        BlockState upper = saved(
                YaccBlocks.STEEP_ROOF_UPPER.get().defaultBlockState()
                        .setValue(RoofBlock.FACING, Direction.EAST)
                        .setValue(RoofBlock.SHAPE, RoofCornerState.INNER_LEFT),
                "partner", "steep_upper");
        helper.assertTrue(
                upper != null && upper.getValue(RoofBlock.FACING) == Direction.EAST
                        && RoofBlock.corner(upper) == de.joernott.yacc.core.roof.RoofCorner.INNER_LEFT,
                "The upper half of 0.6.0 was loaded as " + upper);
        BlockState mixed = saved(
                YaccBlocks.ROOF.get().defaultBlockState()
                        .setValue(RoofBlock.FACING, Direction.WEST)
                        .setValue(RoofBlock.SHAPE, RoofCornerState.OUTER_RIGHT),
                "partner", "wide_lower");
        helper.assertTrue(
                mixed != null && RoofBlock.partner(mixed) == de.joernott.yacc.core.roof.RoofProfile.WIDE_LOWER
                        && RoofBlock.corner(mixed) == de.joernott.yacc.core.roof.RoofCorner.OUTER_RIGHT,
                "The mixed corner of 0.6.0 was loaded as " + mixed);
        BlockState window = saved(
                YaccBlocks.WINDOW_ROOF.get().defaultBlockState()
                        .setValue(RoofBlock.FACING, Direction.SOUTH)
                        .setValue(RoofBlock.HALF, Half.TOP)
                        .setValue(RoofBlock.WATERLOGGED, true),
                "shape", "straight", "partner", "roof", "anchor", "false");
        helper.assertTrue(
                window != null && window.getValue(RoofBlock.FACING) == Direction.SOUTH
                        && window.getValue(RoofBlock.HALF) == Half.TOP && window.getValue(RoofBlock.WATERLOGGED),
                "The window roof of 0.6.0 was loaded as " + window);
        helper.succeed();
    }

    /**
     * The block state that a saved chunk gives for a state as 0.6.0 saved it: the state as Minecraft writes it (the
     * format differs between the versions of Minecraft), with the given properties set (name, value, ...) or removed
     * (value null). Null if it can't be read.
     */
    private static BlockState saved(BlockState state, String... properties) {
        var ops = net.minecraft.nbt.NbtOps.INSTANCE;
        var written = BlockState.CODEC.encodeStart(ops, state).result().orElse(null);
        if (!(written instanceof net.minecraft.nbt.CompoundTag tag)) {
            return null;
        }
        // The properties are the compound inside the state
        net.minecraft.nbt.CompoundTag values = null;
        for (String key : de.joernott.yacc.compat.Nbt.keys(tag)) {
            if (tag.get(key) instanceof net.minecraft.nbt.CompoundTag compound) {
                values = compound;
            }
        }
        if (values == null) {
            return null;
        }
        for (int i = 0; i < properties.length; i += 2) {
            if (properties[i + 1] == null) {
                values.remove(properties[i]);
            } else {
                values.putString(properties[i], properties[i + 1]);
            }
        }
        var parsed = BlockState.CODEC.parse(ops, tag);
        parsed.error().ifPresent(error -> de.joernott.yacc.Yacc.LOGGER.error("Saved block state {}: {}", tag, error.message()));
        return parsed.result().orElse(null);
    }

    /** Task 36.3/36.4: the block states of the roofs, which Minecraft all builds when it starts. */
    public static void roofsHaveFewBlockStates(GameTestHelper helper) {
        int[][] expected = {
            {YaccBlocks.TOP_ROOF.get().getStateDefinition().getPossibleStates().size(), 1504},
            {YaccBlocks.ROOF.get().getStateDefinition().getPossibleStates().size(), 960},
            {YaccBlocks.STEEP_ROOF_UPPER.get().getStateDefinition().getPossibleStates().size(), 320},
            {YaccBlocks.WINDOW_ROOF.get().getStateDefinition().getPossibleStates().size(), 32},
        };
        for (int[] pair : expected) {
            helper.assertTrue(pair[0] == pair[1], "Block states: " + pair[0] + ", expected " + pair[1]);
        }
        // The window roof has no corner, partner or anchor, the upper halves no partner
        BlockState window = YaccBlocks.WINDOW_ROOF.get().defaultBlockState();
        helper.assertTrue(
                RoofBlock.corner(window) == de.joernott.yacc.core.roof.RoofCorner.STRAIGHT
                        && RoofBlock.partner(window) == de.joernott.yacc.core.roof.RoofProfile.ROOF
                        && !RoofBlock.anchor(window),
                "The window roof is not a plain straight roof");
        helper.assertTrue(
                RoofBlock.partner(YaccBlocks.STEEP_ROOF_UPPER.get().defaultBlockState())
                        == de.joernott.yacc.core.roof.RoofProfile.STEEP_UPPER,
                "The upper half has another partner than itself");
        helper.succeed();
    }

    /** Task 36.1: the hit boxes are those of stairs and slabs, whatever the slope looks like. */
    public static void roofsHaveTheHitBoxesOfStairsAndSlabs(GameTestHelper helper) {
        roof(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        cap(helper, CAP.east(), Half.BOTTOM);
        var stairs = Blocks.OAK_STAIRS.defaultBlockState().setValue(
                net.minecraft.world.level.block.StairBlock.FACING, Direction.NORTH);
        var roofShape = helper.getBlockState(CENTER)
                .getCollisionShape(helper.getLevel(), helper.absolutePos(CENTER), CollisionContext.empty());
        var stairShape = stairs.getCollisionShape(helper.getLevel(), helper.absolutePos(CENTER), CollisionContext.empty());
        helper.assertTrue(
                !net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(
                        roofShape, stairShape, net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME),
                "The roof has not the shape of stairs: " + roofShape);
        var capShape = helper.getBlockState(CAP.east())
                .getCollisionShape(helper.getLevel(), helper.absolutePos(CAP.east()), CollisionContext.empty());
        helper.assertTrue(
                capShape.toAabbs().size() == 1 && capShape.bounds().maxY == 0.5 && capShape.bounds().getXsize() == 1,
                "The lone cap is not a slab: " + capShape);
        helper.succeed();
    }

    public static void pyramidOnFourRoofs(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        // Task 9.17: a lone cap is a pyramid
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        // Roofs placed after the cap update it
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.BOTTOM);
        roof(helper, CENTER.west(), Direction.EAST, Half.BOTTOM);
        roof(helper, CENTER.east(), Direction.WEST, Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        // A hip end: the ridge continues to the cap in the east
        helper.setBlock(CENTER.east(), Blocks.AIR);
        cap(helper, CAP.east(), Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST));
        helper.succeed();
    }

    public static void roofsFacingAwayDontLeadUp(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        roof(helper, CENTER.north(), Direction.NORTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.TOP);
        roof(helper, CENTER.east(), Direction.WEST, Half.BOTTOM);
        cap(helper, CAP, Half.BOTTOM);
        // Only the roof in the east leads up; the ridge runs from north to south
        assertSlopes(helper, CAP, Set.of(Direction.EAST, Direction.WEST));
        helper.succeed();
    }

    public static void upsideDownCapFollowsTheRoofsAbove(GameTestHelper helper) {
        BlockPos cap = new BlockPos(3, 1, 3);
        BlockPos layer = cap.above();
        helper.setBlock(layer, Blocks.STONE);
        roof(helper, layer.west(), Direction.EAST, Half.TOP);
        roof(helper, layer.east(), Direction.WEST, Half.TOP);
        cap(helper, cap, Half.TOP);
        assertSlopes(helper, cap, Set.of(Direction.EAST, Direction.WEST));
        double bottom = helper.getBlockState(cap)
                .getShape(helper.getLevel(), helper.absolutePos(cap), CollisionContext.empty())
                .bounds()
                .minY;
        helper.assertTrue(bottom > 0.35, "The upside-down cap is not at the top: " + bottom);
        helper.succeed();
    }

    /** Task 9.16: an inner corner rises along both of its high sides. */
    public static void innerCornersLeadUpOnBothSides(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        // High in the east and north: it leads up to the cap in the north of it
        corner(helper, CENTER.south(), Direction.EAST, RoofCornerState.INNER_LEFT);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH));
        helper.succeed();
    }

    /** Task 9.16: an inner corner diagonally below makes a low corner, as in an L-shaped roof. */
    public static void diagonalInnerCornerMakesALowCorner(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        // The caps of the two wings of the L
        cap(helper, CAP.south(), Half.BOTTOM);
        cap(helper, CAP.east(), Half.BOTTOM);
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        roof(helper, CENTER.west(), Direction.EAST, Half.BOTTOM);
        BlockPos diagonal = CENTER.south().east();
        // High in the north and west, towards the cap
        corner(helper, diagonal, Direction.NORTH, RoofCornerState.INNER_LEFT);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.WEST));
        helper.assertTrue(
                TopRoofBlock.low(helper.getBlockState(CAP), Corner.SOUTH_EAST),
                "No low corner in the south-east: " + helper.getBlockState(CAP));
        // Without the cap in the south the ridge runs east to west, and the south side slopes
        helper.setBlock(diagonal, Blocks.AIR);
        helper.setBlock(CAP.south(), Blocks.AIR);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST));
        helper.assertFalse(
                TopRoofBlock.low(helper.getBlockState(CAP), Corner.SOUTH_EAST),
                "The low corner stays without the roof: " + helper.getBlockState(CAP));
        helper.succeed();
    }

    /**
     * Task 9.18: the corner of an L of caps with roof tiles only on the inner sides slopes to the outer sides, and
     * the corner between the caps is low.
     */
    public static void capCornerWithoutOuterRoofs(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        cap(helper, CAP.east(), Half.BOTTOM);
        cap(helper, CAP.south(), Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.WEST));
        helper.assertTrue(
                TopRoofBlock.low(helper.getBlockState(CAP), Corner.SOUTH_EAST),
                "No low corner between the caps: " + helper.getBlockState(CAP));
        helper.succeed();
    }

    /** Task 9.17: a cap on a roof with tiles on one side only still has its ridge. */
    public static void capOnOneSidedRoofHasARidge(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        cap(helper, CAP.east(), Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH));
        helper.succeed();
    }

    private static void corner(GameTestHelper helper, BlockPos pos, Direction facing, RoofCornerState shape) {
        helper.setBlock(pos, YaccBlocks.ROOF.get().defaultBlockState()
                .setValue(RoofBlock.FACING, facing)
                .setValue(RoofBlock.SHAPE, shape));
    }

    private static void roof(GameTestHelper helper, BlockPos pos, Direction facing, Half half) {
        helper.setBlock(pos, YaccBlocks.ROOF.get().defaultBlockState()
                .setValue(RoofBlock.FACING, facing)
                .setValue(RoofBlock.HALF, half));
    }

    private static void cap(GameTestHelper helper, BlockPos pos, Half half) {
        helper.setBlock(pos, YaccBlocks.TOP_ROOF.get().defaultBlockState().setValue(TopRoofBlock.HALF, half));
    }

    private static void assertSlopes(GameTestHelper helper, BlockPos pos, Set<Direction> expected) {
        BlockState state = helper.getBlockState(pos);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            helper.assertTrue(
                    TopRoofBlock.slopes(state, side) == expected.contains(side),
                    "Slope " + side + " of " + state + ", expected " + expected);
        }
    }
}
