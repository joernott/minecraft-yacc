package de.joernott.yacc.client.neoforge;

//? if neoforge && <1.21.11 {
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.client.CopycatQuads;
import de.joernott.yacc.client.Layer;
import de.joernott.yacc.skin.Skin;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

/**
 * Connected textures of skins (sprint 37). Mods like Create give blocks textures that connect to their neighbours:
 * the model of such a block looks at the world around it and chooses the part of a larger texture for every face.
 * A yacc block asks the model of its skin for the quads at its own position, in a view of the world that shows only
 * what the skin may connect to (decision C2: the roofs at the same height), and takes the texture of each side from
 * them. Towards the models of other blocks, yacc blocks appear as their skin ({@link CopycatBlock#getAppearance}).
 */
public final class ConnectedTextures {
    private ConnectedTextures() {}

    /** The textures of the faces per slot and side of the texture, where they differ from the plain skin. */
    public static final ModelProperty<Map<String, List<CopycatQuads.Texture>>> TEXTURES = new ModelProperty<>();

    /**
     * The textures the skins of the block take from the world around it: per slot, for each side of the texture
     * (index of {@link Direction}), the texture or null for the plain one. Empty for most blocks: the models of
     * ordinary skins don't look at the world.
     */
    public static Map<String, List<CopycatQuads.Texture>> textures(
            BlockAndTintGetter level, BlockPos pos, BlockState state, Map<String, Skin> skins) {
        if (skins.isEmpty() || !(state.getBlock() instanceof CopycatBlock block) || !block.connectsTextures()) {
            return Map.of();
        }
        Map<String, List<CopycatQuads.Texture>> result = null;
        Map<BlockState, List<CopycatQuads.Texture>> perSkin = new HashMap<>();
        View view = new View(level, pos);
        for (Map.Entry<String, Skin> entry : skins.entrySet()) {
            BlockState skin = entry.getValue().blockState();
            if (skin == null) {
                continue;
            }
            List<CopycatQuads.Texture> textures = perSkin.computeIfAbsent(skin, s -> ofSkin(view, pos, s));
            if (!textures.isEmpty()) {
                if (result == null) {
                    result = new HashMap<>();
                }
                result.put(entry.getKey(), textures);
            }
        }
        return result == null ? Map.of() : result;
    }

    /** The textures of the six sides of a skin at the position, or an empty list if they are all the plain ones. */
    private static List<CopycatQuads.Texture> ofSkin(View view, BlockPos pos, BlockState skin) {
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(skin);
        ModelData data = model.getModelData(view, pos, skin, ModelData.EMPTY);
        if (data == ModelData.EMPTY) {
            // The model takes nothing from the world
            return List.of();
        }
        RandomSource rand = RandomSource.create(42);
        RenderType type = Layer.of(skin, rand).chunk();
        List<CopycatQuads.Texture> textures = new ArrayList<>();
        boolean any = false;
        for (Direction side : Direction.values()) {
            CopycatQuads.Texture plain = texture(model.getQuads(skin, side, rand, ModelData.EMPTY, type), side);
            CopycatQuads.Texture connected = texture(model.getQuads(skin, side, rand, data, type), side);
            if (connected != null && !connected.equals(plain)) {
                textures.add(connected);
                any = true;
            } else {
                textures.add(null);
            }
        }
        return any ? textures : List.of();
    }

    /** The texture of the first quad on that side: its sprite and the rectangle its corners span on the atlas. */
    @Nullable
    private static CopycatQuads.Texture texture(List<BakedQuad> quads, Direction side) {
        for (BakedQuad quad : quads) {
            if (quad.getDirection() != side) {
                continue;
            }
            int[] vertices = quad.getVertices();
            int size = vertices.length / 4;
            float u0 = Float.MAX_VALUE;
            float v0 = Float.MAX_VALUE;
            float u1 = -Float.MAX_VALUE;
            float v1 = -Float.MAX_VALUE;
            for (int i = 0; i < 4; i++) {
                float u = Float.intBitsToFloat(vertices[i * size + 4]);
                float v = Float.intBitsToFloat(vertices[i * size + 5]);
                u0 = Math.min(u0, u);
                v0 = Math.min(v0, v);
                u1 = Math.max(u1, u);
                v1 = Math.max(v1, v);
            }
            return new CopycatQuads.Texture(quad.getSprite(), u0, v0, u1, v1);
        }
        return null;
    }

    /**
     * The world as the model of a skin sees it from a yacc block (decision C2): the block itself and the yacc blocks
     * at the same height that connect textures (roofs); everything else is air. So a skin connects along a row of
     * roofs and around a flat corner, but not to the row above or below it, whose slope lies at another height, and
     * not to ordinary blocks next to the roof.
     */
    private static final class View implements BlockAndTintGetter {
        private final BlockAndTintGetter level;
        private final BlockPos origin;

        View(BlockAndTintGetter level, BlockPos origin) {
            this.level = level;
            this.origin = origin.immutable();
        }

        private boolean shows(BlockPos pos, BlockState state) {
            return pos.getY() == origin.getY()
                    && state.getBlock() instanceof CopycatBlock block
                    && block.connectsTextures();
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            if (pos.getY() != origin.getY()) {
                return Blocks.AIR.defaultBlockState();
            }
            BlockState state = level.getBlockState(pos);
            return shows(pos, state) ? state : Blocks.AIR.defaultBlockState();
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return Fluids.EMPTY.defaultFluidState();
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return pos.getY() == origin.getY() && shows(pos, level.getBlockState(pos))
                    ? level.getBlockEntity(pos)
                    : null;
        }

        @Override
        public ModelData getModelData(BlockPos pos) {
            return pos.getY() == origin.getY() ? level.getModelData(pos) : ModelData.EMPTY;
        }

        @Override
        public float getShade(Direction direction, boolean shade) {
            return level.getShade(direction, shade);
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return level.getLightEngine();
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver resolver) {
            return level.getBlockTint(pos, resolver);
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinBuildHeight() {
            return level.getMinBuildHeight();
        }
    }
}
//?}
