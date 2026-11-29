package de.joernott.yacc.content;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.StackedRoofBlock;
import de.joernott.yacc.block.TestCubeBlock;
import de.joernott.yacc.block.TopRoofBlock;
import de.joernott.yacc.block.WindowRoofBlock;
import de.joernott.yacc.core.roof.RoofShapes;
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

    private YaccBlocks() {}

    public static void register() {
        TEST_CUBE = copycat("test_cube", () -> new TestCubeBlock(copycatProperties()));
        ROOF = copycat("roof", () -> new RoofBlock(copycatProperties(), "roof", RoofShapes::roof));
        WINDOW_ROOF = copycat("window_roof", () -> new WindowRoofBlock(copycatProperties()));
        TOP_ROOF = copycat("top_roof", () -> new TopRoofBlock(copycatProperties(), "roof", 1));
        STEEP_ROOF_LOWER = copycat("steep_roof_lower", () -> new StackedRoofBlock(
                copycatProperties(), "steep_lower", "steep_upper", false, true, RoofShapes::steepLower));
        STEEP_ROOF_UPPER = copycat("steep_roof_upper", () -> new StackedRoofBlock(
                copycatProperties(), "steep_upper", "steep_lower", true, true, RoofShapes::steepUpper));
        STEEP_TOP_ROOF = copycat("steep_top_roof", () -> new TopRoofBlock(copycatProperties(), "steep_upper", 2));
        WIDE_ROOF_LOWER = copycat("wide_roof_lower", () -> new StackedRoofBlock(
                copycatProperties(), "wide_lower", "wide_upper", false, false, RoofShapes::wideLower));
        WIDE_ROOF_UPPER = copycat("wide_roof_upper", () -> new StackedRoofBlock(
                copycatProperties(), "wide_upper", "wide_lower", true, false, RoofShapes::wideUpper));
        WIDE_TOP_ROOF = copycat(
                "wide_top_roof", () -> new TopRoofBlock(copycatProperties(), "wide_upper", 0.5, "wide_lower", 0.5));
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
