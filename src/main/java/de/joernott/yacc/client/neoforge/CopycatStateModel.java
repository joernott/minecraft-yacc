package de.joernott.yacc.client.neoforge;

//? if neoforge && >=26.1 {
/*import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.client.CopycatQuads;
import de.joernott.yacc.client.Layer;
import de.joernott.yacc.skin.Skin;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/^*
 * The model of all yacc blocks on NeoForge since 26.1 (sprint 15): one model part with the quads of
 * {@link CopycatQuads}, with the skins from the model data of the block entity. Each quad names its layer and says
 * itself whether it is smoothly lit.
 ^/
public class CopycatStateModel implements DynamicBlockStateModel, CopycatQuads.Holder {
    private final BlockStateModel original;
    private final CopycatQuads quads;

    /^* @param original the model of the block state (its particle texture is the wireframe of empty slots) ^/
    public CopycatStateModel(BlockStateModel original) {
        this.original = original;
        this.quads = new CopycatQuads(original.particleMaterial().sprite());
    }

    @Override
    public CopycatQuads quads() {
        return quads;
    }

    @Override
    public void collectParts(
            BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        ModelData data = level.getModelData(pos);
        if (Boolean.TRUE.equals(data.get(CopycatBlockEntity.HIDDEN))) {
            return;
        }
        Map<String, Skin> skins = skins(data);
        parts.add(new Part(
                state,
                context(level, pos, state),
                skins,
                de.joernott.yacc.client.ConnectedTextures.textures(level, pos, state, skins),
                random));
    }

    @Override
    public Material.Baked particleMaterial() {
        return original.particleMaterial();
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return new Material.Baked(quads.particleIcon(skins(level.getModelData(pos))), false);
    }

    @Override
    public int materialFlags() {
        return original.materialFlags();
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return flags(CopycatQuads.layers(skins(level.getModelData(pos)), RandomSource.create(42)));
    }

    private static int context(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof de.joernott.yacc.block.CopycatBlock block ? block.context(level, pos, state) : 0;
    }

    /^* The material flags of quads in these layers: translucent if one of them is. ^/
    private static int flags(List<Layer> layers) {
        return layers.contains(Layer.TRANSLUCENT) ? BakedQuad.FLAG_TRANSLUCENT : 0;
    }

    private static Map<String, Skin> skins(ModelData data) {
        Map<String, Skin> skins = data.get(CopycatBlockEntity.SKINS);
        return skins == null ? Map.of() : skins;
    }

    /^* All quads of the block. ^/
    private final class Part implements BlockStateModelPart {
        private final BlockState state;
        private final int context;
        private final Map<String, Skin> skins;
        private final Map<String, List<List<CopycatQuads.Piece>>> textures;
        private final RandomSource random;

        Part(
                BlockState state,
                int context,
                Map<String, Skin> skins,
                Map<String, List<List<CopycatQuads.Piece>>> textures,
                RandomSource random) {
            this.state = state;
            this.context = context;
            this.skins = skins;
            this.textures = textures;
            this.random = random;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return quads.quads(state, context, skins, textures, direction, random, null).quads();
        }

        @Override
        public boolean useAmbientOcclusion() {
            return true;
        }

        @Override
        public Material.Baked particleMaterial() {
            return new Material.Baked(quads.particleIcon(skins), false);
        }

        @Override
        public int materialFlags() {
            return flags(CopycatQuads.layers(skins, random));
        }
    }
}
*///?} elif neoforge && >=1.21.11 {
/*import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.client.CopycatQuads;
import de.joernott.yacc.client.Layer;
import de.joernott.yacc.skin.Skin;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/^*
 * The model of all yacc blocks on NeoForge since 1.21.11 (sprint 15): one model part per layer with the quads of
 * {@link CopycatQuads}, with the skins from the model data of the block entity. Each quad says itself whether it is
 * smoothly lit.
 ^/
public class CopycatStateModel implements DynamicBlockStateModel, CopycatQuads.Holder {
    private final BlockStateModel original;
    private final CopycatQuads quads;

    /^* @param original the model of the block state (its particle texture is the wireframe of empty slots) ^/
    public CopycatStateModel(BlockStateModel original) {
        this.original = original;
        this.quads = new CopycatQuads(original.particleIcon());
    }

    @Override
    public CopycatQuads quads() {
        return quads;
    }

    @Override
    public void collectParts(
            BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts) {
        ModelData data = level.getModelData(pos);
        if (Boolean.TRUE.equals(data.get(CopycatBlockEntity.HIDDEN))) {
            return;
        }
        Map<String, Skin> skins = skins(data);
        Map<String, List<List<CopycatQuads.Piece>>> textures =
                de.joernott.yacc.client.ConnectedTextures.textures(level, pos, state, skins);
        for (Layer layer : CopycatQuads.layers(skins, random)) {
            parts.add(new Part(state, context(level, pos, state), skins, textures, random, layer));
        }
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return original.particleIcon();
    }

    @Override
    public TextureAtlasSprite particleIcon(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return quads.particleIcon(skins(level.getModelData(pos)));
    }

    private static Map<String, Skin> skins(ModelData data) {
        Map<String, Skin> skins = data.get(CopycatBlockEntity.SKINS);
        return skins == null ? Map.of() : skins;
    }

    private static int context(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof de.joernott.yacc.block.CopycatBlock block ? block.context(level, pos, state) : 0;
    }

    /^* The quads of one layer. ^/
    private final class Part implements BlockModelPart {
        private final BlockState state;
        private final int context;
        private final Map<String, Skin> skins;
        private final Map<String, List<List<CopycatQuads.Piece>>> textures;
        private final RandomSource random;
        private final Layer layer;

        Part(
                BlockState state,
                int context,
                Map<String, Skin> skins,
                Map<String, List<List<CopycatQuads.Piece>>> textures,
                RandomSource random,
                Layer layer) {
            this.state = state;
            this.context = context;
            this.skins = skins;
            this.textures = textures;
            this.random = random;
            this.layer = layer;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return quads.quads(state, context, skins, textures, direction, random, layer).quads();
        }

        @Override
        public boolean useAmbientOcclusion() {
            return true;
        }

        @Override
        public TextureAtlasSprite particleIcon() {
            return quads.particleIcon(skins);
        }

        @Override
        public ChunkSectionLayer getRenderType(BlockState state) {
            return layer.section();
        }
    }
}
*///?}
