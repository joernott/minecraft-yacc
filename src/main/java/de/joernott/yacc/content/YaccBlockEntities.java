package de.joernott.yacc.content;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.platform.Platform;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The block entity types of the mod. */
public final class YaccBlockEntities {
    /** The skins of all yacc blocks. */
    public static Supplier<BlockEntityType<CopycatBlockEntity>> COPYCAT;

    private YaccBlockEntities() {}

    public static void register() {
        COPYCAT = Platform.INSTANCE.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                "copycat",
                () -> Platform.INSTANCE.blockEntityType(
                        CopycatBlockEntity::new, YaccBlocks.copycats().toArray(CopycatBlock[]::new)));
    }
}
