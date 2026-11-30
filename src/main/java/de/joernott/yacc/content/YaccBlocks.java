package de.joernott.yacc.content;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.block.DoorBlock;
import de.joernott.yacc.block.DoorHingeBlock;
import de.joernott.yacc.block.FilterBlock;
import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.StackedRoofBlock;
import de.joernott.yacc.block.TestCubeBlock;
import de.joernott.yacc.block.TopRoofBlock;
import de.joernott.yacc.block.WindowRoofBlock;
import de.joernott.yacc.core.roof.RoofProfile;
import de.joernott.yacc.platform.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** The blocks of the mod. */
public final class YaccBlocks {
    /** All yacc blocks, for the block entity type, the model and the colors. */
    private static final List<Supplier<? extends CopycatBlock>> COPYCATS = new ArrayList<>();

    public static Supplier<TestCubeBlock> TEST_CUBE;
    public static Supplier<RoofBlock> ROOF;
    public static Supplier<WindowRoofBlock> WINDOW_ROOF;
    public static Supplier<TopRoofBlock> TOP_ROOF;
    public static Supplier<StackedRoofBlock> STEEP_ROOF_LOWER;
    public static Supplier<StackedRoofBlock> STEEP_ROOF_UPPER;
    public static Supplier<TopRoofBlock> STEEP_TOP_ROOF;
    public static Supplier<StackedRoofBlock> WIDE_ROOF_LOWER;
    public static Supplier<StackedRoofBlock> WIDE_ROOF_UPPER;
    public static Supplier<TopRoofBlock> WIDE_TOP_ROOF;
    public static Supplier<RoofBlock> SHINGLED_ROOF;
    public static Supplier<TopRoofBlock> SHINGLED_TOP_ROOF;
    public static Supplier<StackedRoofBlock> SHINGLED_STEEP_ROOF_LOWER;
    public static Supplier<StackedRoofBlock> SHINGLED_STEEP_ROOF_UPPER;
    public static Supplier<TopRoofBlock> SHINGLED_STEEP_TOP_ROOF;
    public static Supplier<StackedRoofBlock> SHINGLED_WIDE_ROOF_LOWER;
    public static Supplier<StackedRoofBlock> SHINGLED_WIDE_ROOF_UPPER;
    public static Supplier<TopRoofBlock> SHINGLED_WIDE_TOP_ROOF;
    public static Supplier<DoorHingeBlock> DOOR_HINGE;
    public static Supplier<DoorBlock> DOOR_EXTENSION;
    public static Supplier<FilterBlock> FILTER_BLOCK;

    private YaccBlocks() {}

    public static void register() {
        TEST_CUBE = copycat("test_cube", () -> new TestCubeBlock(copycatProperties()));
        ROOF = copycat("roof", () -> new RoofBlock(copycatProperties(), RoofProfile.ROOF));
        WINDOW_ROOF = copycat("window_roof", () -> new WindowRoofBlock(copycatProperties()));
        TOP_ROOF = copycat("top_roof", () -> new TopRoofBlock(copycatProperties(), "roof", 1));
        STEEP_ROOF_LOWER = copycat("steep_roof_lower", () -> new StackedRoofBlock(
                copycatProperties(), RoofProfile.STEEP_LOWER, RoofProfile.STEEP_UPPER, false, true));
        STEEP_ROOF_UPPER = copycat("steep_roof_upper", () -> new StackedRoofBlock(
                copycatProperties(), RoofProfile.STEEP_UPPER, RoofProfile.STEEP_LOWER, true, true));
        STEEP_TOP_ROOF = copycat("steep_top_roof", () -> new TopRoofBlock(copycatProperties(), "steep_upper", 2));
        WIDE_ROOF_LOWER = copycat("wide_roof_lower", () -> new StackedRoofBlock(
                copycatProperties(), RoofProfile.WIDE_LOWER, RoofProfile.WIDE_UPPER, false, false));
        WIDE_ROOF_UPPER = copycat("wide_roof_upper", () -> new StackedRoofBlock(
                copycatProperties(), RoofProfile.WIDE_UPPER, RoofProfile.WIDE_LOWER, true, false));
        WIDE_TOP_ROOF = copycat(
                "wide_top_roof", () -> new TopRoofBlock(copycatProperties(), "wide_upper", 0.5, "wide_lower", 0.5));
        // The shingled versions (task 9.6): same families, so they join the plain roofs
        SHINGLED_ROOF = copycat("shingled_roof", () -> new RoofBlock(copycatProperties(), RoofProfile.ROOF, true));
        SHINGLED_TOP_ROOF = copycat(
                "shingled_top_roof", () -> new TopRoofBlock(copycatProperties(), "roof", 1).shingled());
        SHINGLED_STEEP_ROOF_LOWER = copycat("shingled_steep_roof_lower", () -> new StackedRoofBlock(
                copycatProperties(), RoofProfile.STEEP_LOWER, RoofProfile.STEEP_UPPER, false, true, true));
        SHINGLED_STEEP_ROOF_UPPER = copycat("shingled_steep_roof_upper", () -> new StackedRoofBlock(
                copycatProperties(), RoofProfile.STEEP_UPPER, RoofProfile.STEEP_LOWER, true, true, true));
        SHINGLED_STEEP_TOP_ROOF = copycat(
                "shingled_steep_top_roof", () -> new TopRoofBlock(copycatProperties(), "steep_upper", 2).shingled());
        SHINGLED_WIDE_ROOF_LOWER = copycat("shingled_wide_roof_lower", () -> new StackedRoofBlock(
                copycatProperties(), RoofProfile.WIDE_LOWER, RoofProfile.WIDE_UPPER, false, false, true));
        SHINGLED_WIDE_ROOF_UPPER = copycat("shingled_wide_roof_upper", () -> new StackedRoofBlock(
                copycatProperties(), RoofProfile.WIDE_UPPER, RoofProfile.WIDE_LOWER, true, false, true));
        SHINGLED_WIDE_TOP_ROOF = copycat("shingled_wide_top_roof", () -> new TopRoofBlock(
                        copycatProperties(), "wide_upper", 0.5, "wide_lower", 0.5)
                .shingled());
        // Doors (sprint 10)
        DOOR_HINGE = copycat("door_hinge", () -> new DoorHingeBlock(copycatProperties()));
        DOOR_EXTENSION = copycat("door_extension", () -> new DoorBlock(copycatProperties()));
        // The filter block (sprint 13): its collision and light depend on the block entity, so they are not cached
        FILTER_BLOCK = copycat("filter_block", () -> new FilterBlock(copycatProperties().dynamicShape()));
    }

    /** The properties of all yacc blocks: like wood, but the skins decide the look. */
    public static BlockBehaviour.Properties copycatProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(1.5f, 6.0f)
                .sound(SoundType.COPPER)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .isRedstoneConductor((state, level, pos) -> false);
    }

    private static <T extends CopycatBlock> Supplier<T> copycat(String name, Supplier<T> factory) {
        Supplier<T> block = Platform.INSTANCE.register(BuiltInRegistries.BLOCK, name, factory);
        COPYCATS.add(block);
        return block;
    }

    /** All yacc blocks. Only after the registration. */
    public static List<CopycatBlock> copycats() {
        return COPYCATS.stream().<CopycatBlock>map(Supplier::get).toList();
    }
}
