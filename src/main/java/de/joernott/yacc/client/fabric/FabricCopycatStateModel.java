package de.joernott.yacc.client.fabric;

//? if fabric && >=1.21.11 {
/*import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.client.CopycatQuads;
import de.joernott.yacc.client.Layer;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/^*
 * The model of all yacc blocks on Fabric since 1.21.11 (sprint 15): the quads of {@link CopycatQuads} with the skins
 * from the render data of the block entity, emitted with the Fabric Renderer API, each with its layer, smooth light
 * and color.
 ^/
public class FabricCopycatStateModel implements BlockStateModel, CopycatQuads.Holder {
    private static final Direction[] SIDES = {
        null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private final BlockStateModel original;
    private final CopycatQuads quads;

    /^* @param original the model of the block state (its particle texture is the wireframe of empty slots) ^/
    public FabricCopycatStateModel(BlockStateModel original) {
        this.original = original;
        this.quads = new CopycatQuads(original.particleIcon());
    }

    @Override
    public CopycatQuads quads() {
        return quads;
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        CopycatBlockEntity.RenderData data = level.getBlockEntityRenderData(pos) instanceof CopycatBlockEntity.RenderData d
                ? d
                : CopycatBlockEntity.RenderData.EMPTY;
        if (data.hidden()) {
            return;
        }
        for (Layer layer : CopycatQuads.layers(data.skins(), random)) {
            for (Direction side : SIDES) {
                if (cullTest.test(side)) {
                    continue;
                }
                CopycatQuads.Built built = quads.quads(state, data.skins(), side, random, layer);
                for (int i = 0; i < built.quads().size(); i++) {
                    int color = built.color(i);
                    emitter.fromBakedQuad(built.quads().get(i));
                    emitter.renderLayer(layer.section());
                    // Faces reaching beyond the block are lit evenly (task 9.16)
                    emitter.ambientOcclusion(built.ambientOcclusion(i) ? TriState.DEFAULT : TriState.FALSE);
                    emitter.color(color, color, color, color);
                    emitter.cullFace(side);
                    emitter.emit();
                }
            }
        }
    }

    @Override
    public TextureAtlasSprite particleSprite(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntityRenderData(pos) instanceof CopycatBlockEntity.RenderData data
                ? quads.particleIcon(data.skins())
                : original.particleIcon();
    }

    /^* Without the Fabric renderer: the wireframe of the original model. ^/
    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts) {
        original.collectParts(random, parts);
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return original.particleIcon();
    }
}
*///?}
