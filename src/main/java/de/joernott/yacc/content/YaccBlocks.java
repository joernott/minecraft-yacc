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
    public static Supplier<de.joernott.yacc.block.LightningRodBlock> LIGHTNING_ROD;
    /** The weather vanes (sprint 22), one per figure, in the order of the figures. */
    public static final List<Supplier<de.joernott.yacc.block.WeatherVaneBlock>> WEATHER_VANES = new ArrayList<>();
    public static Supplier<de.joernott.yacc.block.WeatherVanePoleBlock> WEATHER_VANE_POLE;
    public static Supplier<de.joernott.yacc.block.AnchorSlabBlock> ANCHOR_SLAB;
    public static Supplier<de.joernott.yacc.block.ElevatorBlock> ELEVATOR;

    private YaccBlocks() {}

    public static void register() {
        TEST_CUBE = copycat("test_cube", p -> new TestCubeBlock(p));
        ROOF = copycat("roof", p -> new RoofBlock(p, RoofProfile.ROOF));
        WINDOW_ROOF = copycat("window_roof", p -> new WindowRoofBlock(p));
        TOP_ROOF = copycat("top_roof", p -> new TopRoofBlock(p, "roof", 1));
        STEEP_ROOF_LOWER = copycat("steep_roof_lower", p -> new StackedRoofBlock(
                p, RoofProfile.STEEP_LOWER, RoofProfile.STEEP_UPPER, false, true));
        STEEP_ROOF_UPPER = copycat("steep_roof_upper", p -> new StackedRoofBlock(
                p, RoofProfile.STEEP_UPPER, RoofProfile.STEEP_LOWER, true, true));
        STEEP_TOP_ROOF = copycat("steep_top_roof", p -> new TopRoofBlock(p, "steep_upper", 2));
        WIDE_ROOF_LOWER = copycat("wide_roof_lower", p -> new StackedRoofBlock(
                p, RoofProfile.WIDE_LOWER, RoofProfile.WIDE_UPPER, false, false));
        WIDE_ROOF_UPPER = copycat("wide_roof_upper", p -> new StackedRoofBlock(
                p, RoofProfile.WIDE_UPPER, RoofProfile.WIDE_LOWER, true, false));
        WIDE_TOP_ROOF = copycat(
                "wide_top_roof", p -> new TopRoofBlock(p, "wide_upper", 0.5, "wide_lower", 0.5));
        // The shingled versions (task 9.6): same families, so they join the plain roofs
        SHINGLED_ROOF = copycat("shingled_roof", p -> new RoofBlock(p, RoofProfile.ROOF, true));
        SHINGLED_TOP_ROOF = copycat(
                "shingled_top_roof", p -> new TopRoofBlock(p, "roof", 1).shingled());
        SHINGLED_STEEP_ROOF_LOWER = copycat("shingled_steep_roof_lower", p -> new StackedRoofBlock(
                p, RoofProfile.STEEP_LOWER, RoofProfile.STEEP_UPPER, false, true, true));
        SHINGLED_STEEP_ROOF_UPPER = copycat("shingled_steep_roof_upper", p -> new StackedRoofBlock(
                p, RoofProfile.STEEP_UPPER, RoofProfile.STEEP_LOWER, true, true, true));
        SHINGLED_STEEP_TOP_ROOF = copycat(
                "shingled_steep_top_roof", p -> new TopRoofBlock(p, "steep_upper", 2).shingled());
        SHINGLED_WIDE_ROOF_LOWER = copycat("shingled_wide_roof_lower", p -> new StackedRoofBlock(
                p, RoofProfile.WIDE_LOWER, RoofProfile.WIDE_UPPER, false, false, true));
        SHINGLED_WIDE_ROOF_UPPER = copycat("shingled_wide_roof_upper", p -> new StackedRoofBlock(
                p, RoofProfile.WIDE_UPPER, RoofProfile.WIDE_LOWER, true, false, true));
        SHINGLED_WIDE_TOP_ROOF = copycat("shingled_wide_top_roof", p -> new TopRoofBlock(
                        p, "wide_upper", 0.5, "wide_lower", 0.5)
                .shingled());
        // Doors (sprint 10)
        DOOR_HINGE = copycat("door_hinge", p -> new DoorHingeBlock(p));
        DOOR_EXTENSION = copycat("door_extension", p -> new DoorBlock(p));
        // The filter block (sprint 13): its collision and light depend on the block entity, so they are not cached
        FILTER_BLOCK = copycat("filter_block", p -> new FilterBlock(p.dynamicShape()));
        // The lightning rod (sprint 20)
        LIGHTNING_ROD = copycat("lightning_rod", de.joernott.yacc.block.LightningRodBlock::new);
        // The anchor slab (sprint 27)
        ANCHOR_SLAB = copycat("anchor_slab", de.joernott.yacc.block.AnchorSlabBlock::new);
        // The elevator (sprint 28)
        ELEVATOR = copycat("elevator", de.joernott.yacc.block.ElevatorBlock::new);
        // The weather vanes (sprint 22) and their pole (task 23.3)
        WEATHER_VANE_POLE = copycat("weather_vane_pole", de.joernott.yacc.block.WeatherVanePoleBlock::new);
        for (de.joernott.yacc.core.vane.VaneShapes.Figure figure : de.joernott.yacc.core.vane.VaneShapes.Figure.values()) {
            WEATHER_VANES.add(copycat(
                    "weather_vane_" + figure.id(), p -> new de.joernott.yacc.block.WeatherVaneBlock(p, figure)));
        }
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

    /** Registers a yacc block with {@link #copycatProperties}; since 1.21.2 the properties contain its ID. */
    private static <T extends CopycatBlock> Supplier<T> copycat(
            String name, java.util.function.Function<BlockBehaviour.Properties, T> factory) {
        Supplier<T> block = Platform.INSTANCE.register(BuiltInRegistries.BLOCK, name, () -> {
            BlockBehaviour.Properties properties = copycatProperties();
            //? if >=1.21.2 {
            /*properties.setId(net.minecraft.resources.ResourceKey.create(
                    net.minecraft.core.registries.Registries.BLOCK, de.joernott.yacc.Yacc.id(name)));
            *///?}
            return factory.apply(properties);
        });
        COPYCATS.add(block);
        return block;
    }

    /** The weather vanes in the order of their figures. Only after the registration. */
    public static List<de.joernott.yacc.block.WeatherVaneBlock> weatherVanes() {
        return WEATHER_VANES.stream().<de.joernott.yacc.block.WeatherVaneBlock>map(Supplier::get).toList();
    }

    /** All yacc blocks. Only after the registration. */
    public static List<CopycatBlock> copycats() {
        return COPYCATS.stream().<CopycatBlock>map(Supplier::get).toList();
    }
}
