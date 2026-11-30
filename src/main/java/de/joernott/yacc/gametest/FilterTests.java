package de.joernott.yacc.gametest;

import de.joernott.yacc.block.FilterBlock;
import de.joernott.yacc.blockentity.FilterBlockEntity;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.core.filter.FilterSettings;
import de.joernott.yacc.core.filter.FilterSettings.Age;
import de.joernott.yacc.core.filter.FilterSettings.Kind;
import de.joernott.yacc.core.filter.FilterSettings.Mode;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** GameTests of the filter block (sprint 13, task 13.8). */
public final class FilterTests {
    private static final BlockPos FILTER = new BlockPos(3, 2, 3);
    private static final BlockPos SPAWN = new BlockPos(1, 2, 1);

    private FilterTests() {}

    private static FilterBlockEntity filter(GameTestHelper helper, FilterSettings settings) {
        helper.setBlock(FILTER, YaccBlocks.FILTER_BLOCK.get());
        FilterBlockEntity entity = (FilterBlockEntity) helper.getBlockEntity(FILTER);
        entity.setSettings(settings);
        return entity;
    }

    /** True if the entity may pass: the block has no collision for it. */
    private static boolean passes(GameTestHelper helper, Entity entity) {
        BlockState state = helper.getBlockState(FILTER);
        VoxelShape shape = state.getCollisionShape(helper.getLevel(), helper.absolutePos(FILTER), CollisionContext.of(entity));
        return shape.isEmpty();
    }

    private static Cow cow(GameTestHelper helper, boolean baby) {
        Cow cow = helper.spawn(EntityType.COW, SPAWN);
        cow.setBaby(baby);
        return cow;
    }

    private static Zombie zombie(GameTestHelper helper, boolean baby) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, SPAWN);
        zombie.setBaby(baby);
        return zombie;
    }

    /** Only baby cows pass: entity list cow, age child, mode pass. */
    public static void onlyBabyCowsPass(GameTestHelper helper) {
        filter(helper, FilterSettings.DEFAULT
                .withMode(Mode.PASS)
                .withEntityTypes(Set.of("minecraft:cow"))
                .toggled(Age.CHILD));
        helper.assertTrue(passes(helper, cow(helper, true)), "The calf was stopped");
        helper.assertFalse(passes(helper, cow(helper, false)), "The cow passed");
        helper.assertFalse(passes(helper, zombie(helper, true)), "The baby zombie passed");
        helper.assertFalse(passes(helper, helper.spawn(EntityType.VILLAGER, SPAWN)), "The villager passed");
        helper.succeed();
    }

    /** Only baby zombies are stopped; everything else passes, also arrows and items. */
    public static void onlyBabyZombiesAreStopped(GameTestHelper helper) {
        filter(helper, FilterSettings.DEFAULT.withEntityTypes(Set.of("minecraft:zombie")).toggled(Age.CHILD));
        helper.assertFalse(passes(helper, zombie(helper, true)), "The baby zombie passed");
        helper.assertTrue(passes(helper, zombie(helper, false)), "The zombie was stopped");
        helper.assertTrue(passes(helper, cow(helper, false)), "The cow was stopped");
        helper.assertTrue(passes(helper, helper.spawn(EntityType.ARROW, SPAWN)), "The arrow was stopped");
        helper.assertTrue(passes(helper, helper.spawnItem(Items.DIAMOND, SPAWN.getX(), SPAWN.getY(), SPAWN.getZ())),
                "The item was stopped");
        helper.succeed();
    }

    /** Kinds: projectiles and items are stopped, living entities pass. */
    public static void kindsOfEntities(GameTestHelper helper) {
        filter(helper, FilterSettings.DEFAULT.toggled(Kind.PROJECTILE).toggled(Kind.ITEM));
        helper.assertFalse(passes(helper, helper.spawn(EntityType.ARROW, SPAWN)), "The arrow passed");
        helper.assertFalse(passes(helper, helper.spawnItem(Items.DIAMOND, SPAWN.getX(), SPAWN.getY(), SPAWN.getZ())),
                "The item passed");
        helper.assertTrue(passes(helper, helper.spawn(EntityType.VILLAGER, SPAWN)), "The villager was stopped");
        helper.assertTrue(passes(helper, zombie(helper, false)), "The zombie was stopped");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertTrue(passes(helper, player), "The player was stopped");
        helper.succeed();
    }

    /** Pathfinding sees a solid block: without an entity, the block is always full (task 13.3). */
    public static void mobsSeeASolidBlock(GameTestHelper helper) {
        filter(helper, FilterSettings.DEFAULT.withMode(Mode.PASS));
        BlockState state = helper.getBlockState(FILTER);
        helper.assertFalse(
                state.getCollisionShape(helper.getLevel(), helper.absolutePos(FILTER), CollisionContext.empty()).isEmpty(),
                "The block is not solid without an entity");
        helper.assertFalse(
                state.getCollisionShape(helper.getLevel(), helper.absolutePos(FILTER)).isEmpty(),
                "The block is not solid for pathfinding");
        // Everything matches the empty filter in pass mode, so the cow passes
        helper.assertTrue(passes(helper, cow(helper, false)), "The cow was stopped");
        helper.succeed();
    }

    /** Redstone inverts the block while it is powered (task 13.6). */
    public static void redstoneInvertsTheFilter(GameTestHelper helper) {
        filter(helper, FilterSettings.DEFAULT.withMode(Mode.PASS).withInvertWhenPowered(true));
        Cow cow = cow(helper, false);
        helper.assertTrue(passes(helper, cow), "The cow was stopped without power");
        helper.setBlock(FILTER.above(), Blocks.REDSTONE_BLOCK);
        helper.assertTrue(helper.getBlockState(FILTER).getValue(FilterBlock.POWERED), "The block is not powered");
        helper.assertFalse(passes(helper, cow), "The cow passed the powered block");
        helper.setBlock(FILTER.above(), Blocks.AIR);
        helper.assertTrue(passes(helper, cow), "The cow was stopped after the power ended");
        helper.succeed();
    }

    /** Only the owner (and operators) may change the settings (task 13.5). */
    public static void onlyTheOwnerMayEdit(GameTestHelper helper) {
        FilterBlockEntity entity = filter(helper, FilterSettings.DEFAULT);
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        Player other = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertTrue(entity.mayEdit(other), "Nobody may edit a block without owner");
        entity.setOwner(owner);
        helper.assertTrue(entity.mayEdit(owner), "The owner may not edit");
        helper.assertFalse(entity.mayEdit(other), "Another player may edit");
        // The settings survive saving and loading
        FilterSettings settings = FilterSettings.DEFAULT
                .withMode(Mode.PASS)
                .withEntityTypes(Set.of("minecraft:cow"))
                .withPlayerNames(Set.of("Steve"))
                .toggled(Kind.PLAYER)
                .toggled(Age.ADULT)
                .withInvertWhenPowered(true);
        entity.setSettings(settings);
        var tag = entity.saveWithoutMetadata(helper.getLevel().registryAccess());
        FilterBlockEntity copy = new FilterBlockEntity(helper.absolutePos(FILTER), helper.getBlockState(FILTER));
        copy.loadWithComponents(tag, helper.getLevel().registryAccess());
        helper.assertTrue(copy.settings().equals(settings), "Loaded " + copy.settings() + ", saved " + settings);
        helper.assertTrue(owner.getUUID().equals(copy.owner()), "The owner was not saved");
        helper.succeed();
    }

    /** A skin on the filter block: light passes like through the skin (task 13.7). */
    public static void lightLikeTheSkin(GameTestHelper helper) {
        FilterBlockEntity entity = filter(helper, FilterSettings.DEFAULT);
        BlockState state = helper.getBlockState(FILTER);
        BlockPos pos = helper.absolutePos(FILTER);
        helper.assertTrue(state.getLightBlock(helper.getLevel(), pos) == 0, "An empty filter block blocks light");
        entity.setSkin("skin", new de.joernott.yacc.skin.Skin(new ItemStack(Blocks.STONE), 0, false));
        helper.assertTrue(state.getLightBlock(helper.getLevel(), pos) == 15, "A stone filter block lets light through");
        entity.setSkin("skin", new de.joernott.yacc.skin.Skin(new ItemStack(Blocks.GLASS), 0, false));
        helper.assertTrue(state.getLightBlock(helper.getLevel(), pos) == 0, "A glass filter block blocks light");
        helper.succeed();
    }
}
