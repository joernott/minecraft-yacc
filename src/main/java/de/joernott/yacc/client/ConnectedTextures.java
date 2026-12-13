package de.joernott.yacc.client;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.client.CopycatQuads.Piece;
import de.joernott.yacc.skin.Skin;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
//? if >=26.1 {
/*import net.minecraft.client.renderer.block.BlockAndTintGetter;
*///?} else {
import net.minecraft.world.level.BlockAndTintGetter;
//?}
//? if >=26.1 {
/*import net.minecraft.client.resources.model.geometry.BakedQuad;
*///?} else {
import net.minecraft.client.renderer.block.model.BakedQuad;
//?}

/**
 * Connected textures of skins (sprint 37). Mods like Create or Fusion (Rechiseled, Connected Glass) give blocks
 * textures that connect to their neighbours: the model of such a block looks at the world around it and chooses the
 * part of a larger texture for every side, or for every quarter of a side. A yacc block asks the model of its skin for
 * the quads at its own position, in a view of the world that shows only what the skin may connect to (decision C2:
 * the roofs at the same height), and takes the pieces of the texture of each side from them. Towards the models of
 * other blocks, yacc blocks appear as their skin ({@link CopycatBlock#appearance}).
 */
public final class ConnectedTextures {
    private ConnectedTextures() {}

    /**
     * The textures the skins of the block take from the world around it: per slot, for each side of the texture
     * (index of {@link Direction}), the pieces of the texture; none for the plain one. Empty for most blocks: the
     * models of ordinary skins don't look at the world.
     */
    public static Map<String, List<List<Piece>>> textures(
            BlockAndTintGetter level, BlockPos pos, BlockState state, Map<String, Skin> skins) {
        if (skins.isEmpty() || !(state.getBlock() instanceof CopycatBlock block) || !block.connectsTextures()) {
            return Map.of();
        }
        Map<String, List<List<Piece>>> result = null;
        Map<BlockState, List<List<Piece>>> perSkin = new HashMap<>();
        View view = new View(level, pos);
        for (Map.Entry<String, Skin> entry : skins.entrySet()) {
            BlockState skin = entry.getValue().blockState();
            if (skin == null) {
                continue;
            }
            List<List<Piece>> textures = perSkin.computeIfAbsent(skin, s -> ofSkin(view, pos, s));
            if (!textures.isEmpty()) {
                if (result == null) {
                    result = new HashMap<>();
                }
                result.put(entry.getKey(), textures);
            }
        }
        return result == null ? Map.of() : result;
    }

    /** The pieces on the six sides of a skin at the position, or an empty list if they are all the plain ones. */
    private static List<List<Piece>> ofSkin(View view, BlockPos pos, BlockState skin) {
        List<List<Piece>> connected = pieces(skin, view, true, pos);
        if (connected == null) {
            return List.of();
        }
        List<List<Piece>> plain = pieces(skin, view, false, pos);
        List<List<Piece>> textures = new ArrayList<>();
        boolean any = false;
        for (int side = 0; side < 6; side++) {
            List<Piece> pieces = connected.get(side);
            if (!pieces.isEmpty() && (plain == null || !pieces.equals(plain.get(side)))) {
                textures.add(pieces);
                any = true;
            } else {
                textures.add(List.of());
            }
        }
        return any ? textures : List.of();
    }

    /**
     * The pieces that the model of a skin draws on each of the six sides: in the world as the view shows it, or
     * ({@code world} false) on its own, without neighbours. Null if the model takes nothing from the world.
     */
    @Nullable
    private static List<List<Piece>> pieces(BlockState skin, View view, boolean world, BlockPos pos) {
        // The same random numbers with and without the world: models with variants choose the same one
        RandomSource rand = RandomSource.create(42);
        List<List<Piece>> sides = new ArrayList<>();
        //? if neoforge && >=26.1 {
        /*var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(skin);
        List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart> parts = new ArrayList<>();
        if (!world) {
            model.collectParts(rand, parts);
        } else {
            model.collectParts(view, pos, skin, rand, parts);
        }
        for (Direction side : Direction.values()) {
            List<Piece> pieces = new ArrayList<>();
            for (var part : parts) {
                addPieces(pieces, part.getQuads(side), side);
            }
            sides.add(pieces);
        }
        return sides;
        *///?} elif neoforge && >=1.21.11 {
        /*var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(skin);
        List<net.minecraft.client.renderer.block.model.BlockModelPart> parts = new ArrayList<>();
        if (!world) {
            model.collectParts(rand, parts);
        } else {
            model.collectParts(view, pos, skin, rand, parts);
        }
        for (Direction side : Direction.values()) {
            List<Piece> pieces = new ArrayList<>();
            for (var part : parts) {
                addPieces(pieces, part.getQuads(side), side);
            }
            sides.add(pieces);
        }
        return sides;
        *///?} elif neoforge {
        net.minecraft.client.resources.model.BakedModel model =
                Minecraft.getInstance().getBlockRenderer().getBlockModel(skin);
        net.neoforged.neoforge.client.model.data.ModelData none = net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
        net.neoforged.neoforge.client.model.data.ModelData data =
                world ? model.getModelData(view, pos, skin, none) : none;
        if (world && data == none) {
            return null;
        }
        net.minecraft.client.renderer.RenderType type = Layer.of(skin, rand).chunk();
        for (Direction side : Direction.values()) {
            List<Piece> pieces = new ArrayList<>();
            addPieces(pieces, model.getQuads(skin, side, rand, data, type), side);
            sides.add(pieces);
        }
        return sides;
        //?} elif >=1.21.11 {
        /*//? if >=26.1 {
        /^var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(skin);
        var mesh = net.fabricmc.fabric.api.client.renderer.v1.Renderer.get().mutableMesh();
        ^///?} else {
        var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(skin);
        var mesh = net.fabricmc.fabric.api.renderer.v1.Renderer.get().mutableMesh();
        //?}
        model.emitQuads(mesh.emitter(), world ? view : view.alone(), pos, skin, rand, side -> false);
        var finder = Minecraft.getInstance()
                .getAtlasManager()
                .getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS)
                .spriteFinder();
        for (int i = 0; i < 6; i++) {
            sides.add(new ArrayList<>());
        }
        mesh.forEach(quad -> {
            Direction side = quad.nominalFace();
            if (side == null) {
                return;
            }
            float[][] corners = new float[4][];
            for (int i = 0; i < 4; i++) {
                corners[i] = new float[] {quad.x(i), quad.y(i), quad.z(i), quad.u(i), quad.v(i)};
            }
            Piece piece = Piece.of(finder.find(quad), side, corners);
            if (piece != null) {
                sides.get(side.ordinal()).add(piece);
            }
        });
        return sides;
        *///?} else {
        /*net.minecraft.client.resources.model.BakedModel model =
                Minecraft.getInstance().getBlockRenderer().getBlockModel(skin);
        var renderer = net.fabricmc.fabric.api.renderer.v1.RendererAccess.INSTANCE.getRenderer();
        if (model.isVanillaAdapter() || renderer == null) {
            return null;
        }
        var builder = renderer.meshBuilder();
        var emitter = builder.getEmitter();
        var material = renderer.materialFinder().find();
        var context = new net.fabricmc.fabric.api.renderer.v1.render.RenderContext() {
            @Override
            public net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter getEmitter() {
                return emitter;
            }

            @Override
            public boolean hasTransform() {
                return false;
            }

            @Override
            public void pushTransform(QuadTransform transform) {}

            @Override
            public void popTransform() {}

            @SuppressWarnings("removal")
            @Override
            public BakedModelConsumer bakedModelConsumer() {
                return new BakedModelConsumer() {
                    @Override
                    public void accept(net.minecraft.client.resources.model.BakedModel vanilla) {
                        accept(vanilla, skin);
                    }

                    @Override
                    public void accept(net.minecraft.client.resources.model.BakedModel vanilla, @Nullable BlockState state) {
                        for (int i = 0; i <= 6; i++) {
                            Direction side = i == 6 ? null : Direction.values()[i];
                            for (BakedQuad quad : vanilla.getQuads(state, side, rand)) {
                                emitter.fromVanilla(quad, material, side);
                                emitter.emit();
                            }
                        }
                    }
                };
            }
        };
        model.emitBlockQuads(world ? view : view.alone(), skin, pos, () -> rand, context);
        var finder = net.fabricmc.fabric.api.renderer.v1.model.SpriteFinder.get(Minecraft.getInstance()
                .getModelManager()
                .getAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS));
        for (int i = 0; i < 6; i++) {
            sides.add(new ArrayList<>());
        }
        builder.build().forEach(quad -> {
            Direction side = quad.nominalFace();
            if (side == null) {
                return;
            }
            float[][] corners = new float[4][];
            for (int i = 0; i < 4; i++) {
                corners[i] = new float[] {quad.x(i), quad.y(i), quad.z(i), quad.u(i), quad.v(i)};
            }
            Piece piece = Piece.of(finder.find(quad), side, corners);
            if (piece != null) {
                sides.get(side.ordinal()).add(piece);
            }
        });
        return sides;
        *///?}
    }

    /** Adds the pieces that the quads of a model show on a side of the block. */
    private static void addPieces(List<Piece> pieces, List<BakedQuad> quads, Direction side) {
        for (BakedQuad quad : quads) {
            if (CopycatQuads.direction(quad) != side) {
                continue;
            }
            Piece piece = Piece.of(CopycatQuads.sprite(quad), side, CopycatQuads.corners(quad));
            if (piece != null) {
                pieces.add(piece);
            }
        }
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
        /** True for a view without any blocks: what the skin looks like on its own. */
        private final boolean alone;

        View(BlockAndTintGetter level, BlockPos origin) {
            this(level, origin.immutable(), false);
        }

        private View(BlockAndTintGetter level, BlockPos origin, boolean alone) {
            this.level = level;
            this.origin = origin;
            this.alone = alone;
        }

        /** The same place without its neighbours. */
        View alone() {
            return new View(level, origin, true);
        }

        private boolean shows(BlockPos pos, BlockState state) {
            return !alone
                    && pos.getY() == origin.getY()
                    && state.getBlock() instanceof CopycatBlock block
                    && block.connectsTextures();
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            if (alone || pos.getY() != origin.getY()) {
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

        //? if neoforge && >=1.21.11 {
        /*@Override
        public net.neoforged.neoforge.model.data.ModelData getModelData(BlockPos pos) {
            return pos.getY() == origin.getY()
                    ? level.getModelData(pos)
                    : net.neoforged.neoforge.model.data.ModelData.EMPTY;
        }
        *///?} elif neoforge {
        @Override
        public net.neoforged.neoforge.client.model.data.ModelData getModelData(BlockPos pos) {
            return pos.getY() == origin.getY()
                    ? level.getModelData(pos)
                    : net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
        }
        //?} else {
        /*@Nullable
        @Override
        public Object getBlockEntityRenderData(BlockPos pos) {
            return !alone && pos.getY() == origin.getY() ? level.getBlockEntityRenderData(pos) : null;
        }
        *///?}

        //? if >=26.1 {
        /*@Override
        public net.minecraft.world.level.CardinalLighting cardinalLighting() {
            return level.cardinalLighting();
        }
        *///?} else {
        @Override
        public float getShade(Direction direction, boolean shade) {
            return level.getShade(direction, shade);
        }
        //?}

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

        //? if >=1.21.11 {
        /*@Override
        public int getMinY() {
            return level.getMinY();
        }
        *///?} else {
        @Override
        public int getMinBuildHeight() {
            return level.getMinBuildHeight();
        }
        //?}
    }
}
