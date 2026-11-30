package de.joernott.yacc.content;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.block.DoorBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.blockentity.DoorBlockEntity;
import de.joernott.yacc.platform.Platform;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The block entity types of the mod. */
public final class YaccBlockEntities {
    /** The skins of all yacc blocks. */
    public static Supplier<BlockEntityType<CopycatBlockEntity>> COPYCAT;
    /** Door blocks: their skin and their swing (sprint 11). */
    public static Supplier<BlockEntityType<DoorBlockEntity>> DOOR;

    private YaccBlockEntities() {}

    public static void register() {
        COPYCAT = Platform.INSTANCE.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                "copycat",
                () -> Platform.INSTANCE.blockEntityType(
                        CopycatBlockEntity::new,
                        YaccBlocks.copycats().stream()
                                .filter(block -> !(block instanceof DoorBlock))
                                .toArray(CopycatBlock[]::new)));
        DOOR = Platform.INSTANCE.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                "door",
                () -> Platform.INSTANCE.blockEntityType(
                        DoorBlockEntity::new,
                        YaccBlocks.copycats().stream()
                                .filter(block -> block instanceof DoorBlock)
                                .toArray(CopycatBlock[]::new)));
    }
}
