package de.joernott.yacc.gametest;

import de.joernott.yacc.Yacc;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Differences between the Minecraft versions in the GameTests (sprint 15), each behind one method, so that the tests
 * read the same on all versions.
 */
final class TestCompat {
    private TestCompat() {}

    /**
     * Succeeds as soon as the condition holds, and fails with the message if it doesn't hold within the given seconds
     * (task 16.3). For things that run on other threads, like the light engine: the GameTest server runs its ticks
     * as fast as it can, so a limit in ticks can end before the light is computed. Like c0de's awaitSeconds.
     */
    static void succeedWithinSeconds(
            GameTestHelper helper,
            int seconds,
            java.util.function.BooleanSupplier condition,
            java.util.function.Supplier<String> message) {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        check(helper, deadline, condition, message);
    }

    private static void check(
            GameTestHelper helper,
            long deadline,
            java.util.function.BooleanSupplier condition,
            java.util.function.Supplier<String> message) {
        if (condition.getAsBoolean()) {
            helper.succeed();
        } else if (System.currentTimeMillis() > deadline) {
            helper.assertTrue(false, message.get());
        } else {
            helper.runAfterDelay(1, () -> check(helper, deadline, condition, message));
        }
    }

    /** The block entity at a position relative to the test. */
    static BlockEntity blockEntity(GameTestHelper helper, BlockPos pos) {
        //? if >=1.21.5 {
        /*return helper.getBlockEntity(pos, BlockEntity.class);
        *///?} else {
        return helper.getBlockEntity(pos);
        //?}
    }

    /** True if the recipe {@code yacc:<path>} is loaded. */
    static boolean hasRecipe(GameTestHelper helper, String path) {
        //? if >=1.21.2 {
        /*return helper.getLevel()
                .recipeAccess()
                .byKey(net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.RECIPE, Yacc.id(path)))
                .isPresent();
        *///?} else {
        return helper.getLevel().getRecipeManager().byKey(Yacc.id(path)).isPresent();
        //?}
    }

    /** How much light the block state stops at the position (since 1.21.2 it depends on the state only). */
    static int lightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        //? if >=26.1 {
        /*return state.getLightDampening();
        *///?} elif >=1.21.2 {
        /*return state.getLightBlock();
        *///?} else {
        return state.getLightBlock(level, pos);
        //?}
    }

    /** The occlusion shape of the block state at the position (since 1.21.2 it depends on the state only). */
    static VoxelShape occlusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        //? if >=1.21.2 {
        /*return state.getOcclusionShape();
        *///?} else {
        return state.getOcclusionShape(level, pos);
        //?}
    }

    /** Loads the data of a block entity from a tag, like the client does with the data of the server. */
    static void load(BlockEntity entity, CompoundTag tag, GameTestHelper helper) {
        de.joernott.yacc.compat.Compat.loadBlockEntity(entity, tag, helper.getLevel().registryAccess());
    }
}
