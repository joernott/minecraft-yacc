package de.joernott.yacc.client.fabric;

//? if fabric && >=26.1 {
/*import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.client.CopycatQuads;
import de.joernott.yacc.client.Layer;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/^*
 * The model of all yacc blocks on Fabric since 26.1 (sprint 15): the quads of {@link CopycatQuads} with the skins from
 * the render data of the block entity, emitted with the Fabric Renderer API. Each quad names its layer; smooth light
 * and the color of edges are set here.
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
        this.quads = new CopycatQuads(original.particleMaterial().sprite());
    }

    @Override
    public CopycatQuads quads() {
        return quads;
    }

    private static CopycatBlockEntity.RenderData data(BlockAndTintGetter level, BlockPos pos) {
        return level.getBlockEntityRenderData(pos) instanceof CopycatBlockEntity.RenderData d
                ? d
                : CopycatBlockEntity.RenderData.EMPTY;
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        CopycatBlockEntity.RenderData data = data(level, pos);
        if (data.hidden()) {
            return;
        }
        int context =
                state.getBlock() instanceof de.joernott.yacc.block.CopycatBlock block ? block.context(level, pos, state) : 0;
        var textures = de.joernott.yacc.client.ConnectedTextures.textures(level, pos, state, data.skins());
        for (Direction side : SIDES) {
            if (cullTest.test(side)) {
                continue;
            }
            CopycatQuads.Built built = quads.quads(state, context, data.skins(), textures, side, random, null);
            for (int i = 0; i < built.quads().size(); i++) {
                int color = built.color(i);
                emitter.fromBakedQuad(built.quads().get(i));
                // Faces reaching beyond the block are lit evenly (task 9.16)
                emitter.ambientOcclusion(built.ambientOcclusion(i) ? TriState.DEFAULT : TriState.FALSE);
                emitter.color(color, color, color, color);
                emitter.cullFace(side);
                emitter.emit();
            }
        }
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return new Material.Baked(quads.particleIcon(data(level, pos).skins()), false);
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return CopycatQuads.layers(data(level, pos).skins(), random).contains(Layer.TRANSLUCENT)
                ? BakedQuad.FLAG_TRANSLUCENT
                : 0;
    }

    /^* Without the Fabric renderer: the wireframe of the original model. ^/
    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        original.collectParts(random, parts);
    }

    @Override
    public Material.Baked particleMaterial() {
        return original.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return original.materialFlags();
    }
}
*///?} elif fabric && >=1.21.11 {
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
        int context =
                state.getBlock() instanceof de.joernott.yacc.block.CopycatBlock block ? block.context(level, pos, state) : 0;
        var textures = de.joernott.yacc.client.ConnectedTextures.textures(level, pos, state, data.skins());
        for (Layer layer : CopycatQuads.layers(data.skins(), random)) {
            for (Direction side : SIDES) {
                if (cullTest.test(side)) {
                    continue;
                }
                CopycatQuads.Built built = quads.quads(state, context, data.skins(), textures, side, random, layer);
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
