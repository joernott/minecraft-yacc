package de.joernott.yacc.client.neoforge;

//? if neoforge && <1.21.11 {
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.client.CopycatQuads;
import de.joernott.yacc.client.Layer;
import de.joernott.yacc.skin.Skin;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/**
 * The model of all yacc blocks on NeoForge: the quads of {@link CopycatQuads} with the skins from the model data of
 * the block entity. The wrapped model of the block state (the neutral texture) is used for empty slots, items and
 * particles.
 */
public class CopycatModel extends BakedModelWrapper<BakedModel> implements CopycatQuads.Holder {
    /** Tint indices of skins (see {@link CopycatQuads#TINT_FACTOR}). */
    public static final int TINT_FACTOR = CopycatQuads.TINT_FACTOR;

    @Nullable
    private final BlockState itemState;

    private final CopycatQuads quads;

    /** The model of the block states of a yacc block. */
    public CopycatModel(BakedModel base) {
        this(base, null);
    }

    /**
     * @param itemState the block state shown by the item (without skins), or null for the model of a block state
     */
    public CopycatModel(BakedModel base, @Nullable BlockState itemState) {
        super(base);
        this.itemState = itemState;
        this.quads = new CopycatQuads(base.getParticleIcon());
    }

    /**
     * Items are drawn with the model that this method returns; the wrapped model applies the transform of the
     * display context (GUI, hand, frame) and would return itself (empty) instead of this one.
     */
    @Override
    public BakedModel applyTransform(
            net.minecraft.world.item.ItemDisplayContext context,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            boolean applyLeftHandTransform) {
        originalModel.applyTransform(context, poseStack, applyLeftHandTransform);
        return this;
    }

    /** Items are drawn in passes; the wrapped model would draw itself (empty) instead of this one. */
    @Override
    public List<BakedModel> getRenderPasses(net.minecraft.world.item.ItemStack stack, boolean fabulous) {
        return List.of(this);
    }

    /** Items ask for their quads without model data; they get the shape without skins. */
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return getQuads(state, side, rand, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData data,
            @Nullable RenderType renderType) {
        if (state == null) {
            state = itemState;
        }
        if (state == null || !(state.getBlock() instanceof CopycatBlock)) {
            return originalModel.getQuads(state, side, rand, data, renderType);
        }
        if (Boolean.TRUE.equals(data.get(CopycatBlockEntity.HIDDEN))) {
            return List.of();
        }
        Integer context = data.get(CONTEXT);
        Map<String, List<List<CopycatQuads.Piece>>> textures = data.get(TEXTURES);
        return quads.quads(
                        state,
                        context == null ? 0 : context,
                        skins(data),
                        textures == null ? Map.of() : textures,
                        side,
                        rand,
                        renderType == null ? null : Layer.of(renderType))
                .quads();
    }

    /** What the block takes from its neighbours ({@link CopycatBlock#context}, task 34.2), asked per position. */
    public static final net.neoforged.neoforge.client.model.data.ModelProperty<Integer> CONTEXT =
            new net.neoforged.neoforge.client.model.data.ModelProperty<>();

    /** The pieces of textures that the skins take from the world (connected textures, task 37.2), per position. */
    public static final net.neoforged.neoforge.client.model.data.ModelProperty<Map<String, List<List<CopycatQuads.Piece>>>>
            TEXTURES = new net.neoforged.neoforge.client.model.data.ModelProperty<>();

    @Override
    public ModelData getModelData(
            net.minecraft.world.level.BlockAndTintGetter level,
            net.minecraft.core.BlockPos pos,
            BlockState state,
            ModelData data) {
        int context = state.getBlock() instanceof CopycatBlock block ? block.context(level, pos, state) : 0;
        Map<String, List<List<CopycatQuads.Piece>>> textures =
                de.joernott.yacc.client.ConnectedTextures.textures(level, pos, state, skins(data));
        if (context == 0 && textures.isEmpty()) {
            return data;
        }
        return data.derive()
                .with(CONTEXT, context)
                .with(TEXTURES, textures)
                .build();
    }

    /** The quads of the block, also drawn by the renderer of swinging doors. */
    @Override
    public CopycatQuads quads() {
        return quads;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return ChunkRenderTypeSet.of(CopycatQuads.layers(skins(data), rand).stream().map(Layer::chunk).toList());
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        return quads.particleIcon(skins(data));
    }

    private static Map<String, Skin> skins(ModelData data) {
        Map<String, Skin> skins = data.get(CopycatBlockEntity.SKINS);
        return skins == null ? Map.of() : skins;
    }
}
//?}
