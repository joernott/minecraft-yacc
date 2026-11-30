package de.joernott.yacc.client.neoforge;

//? if neoforge {
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.TexturedFace;
import de.joernott.yacc.core.geometry.Vec3;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.skin.Skin;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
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
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.Nullable;

/**
 * The model of all yacc blocks: it builds the faces of the block's shape from {@code core} and gives each face
 * the texture of the skin of its slot. The wrapped model of the block state (the neutral texture) is used for
 * empty slots, items and particles.
 */
public class CopycatModel extends BakedModelWrapper<BakedModel> {
    /** Tint indices of skins: {@code (slot index + 1) · TINT_FACTOR + tint index of the skin's quad}. */
    public static final int TINT_FACTOR = 1000;

    @Nullable
    private final BlockState itemState;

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
        if (state == null || !(state.getBlock() instanceof CopycatBlock block)) {
            return originalModel.getQuads(state, side, rand, data, renderType);
        }
        if (Boolean.TRUE.equals(data.get(CopycatBlockEntity.HIDDEN))) {
            return List.of();
        }
        Map<String, Skin> skins = block instanceof de.joernott.yacc.block.DoorBlock
                ? de.joernott.yacc.block.DoorBlock.displaySkins(state, skins(data))
                : skins(data);
        Map<String, SkinKey> key = new java.util.HashMap<>();
        skins.forEach((slot, skin) -> key.put(slot, new SkinKey(skin.blockState(), skin.rotation(), skin.alternate())));
        BlockState shapeState = state;
        return cache.computeIfAbsent(
                new QuadKey(state, key, side, renderType), k -> build(block, shapeState, skins, side, rand, renderType));
    }

    /**
     * Baked quads per block state, skins, side and render type. Chunks are rebuilt often, and the same roof with the
     * same skins is usually used many times. The cache belongs to the model, so a resource reload empties it.
     */
    private final Map<QuadKey, List<BakedQuad>> cache = java.util.Collections.synchronizedMap(
            new java.util.LinkedHashMap<>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<QuadKey, List<BakedQuad>> eldest) {
                    return size() > 20_000;
                }
            });

    private record SkinKey(@Nullable BlockState block, int rotation, boolean alternate) {}

    private record QuadKey(
            BlockState state, Map<String, SkinKey> skins, @Nullable Direction side, @Nullable RenderType renderType) {}

    private List<BakedQuad> build(
            CopycatBlock block,
            BlockState state,
            Map<String, Skin> skins,
            @Nullable Direction side,
            RandomSource rand,
            @Nullable RenderType renderType) {
        List<SkinSlot> slots = block.slots();
        Side cull = side == null ? null : Side.values()[side.ordinal()];
        List<BakedQuad> quads = new ArrayList<>();
        for (Face face : block.shape(state).faces()) {
            if (face.cull() != cull) {
                continue;
            }
            String slot = Face.skinSlot(face.slot());
            boolean edge = Face.isEdge(face.slot());
            Skin skin = skins.getOrDefault(slot, Skin.EMPTY);
            BlockState skinState = skin.blockState();
            if (renderType != null && renderType != renderType(skinState, rand)) {
                continue;
            }
            int index = slotIndex(slots, slot);
            if (edge) {
                // The edges of shingles and ridges always show the side texture, darker
                TexturedFace textured = TexturedFace.of(face, skin.rotation(), false);
                if (!textured.textureSide().isHorizontal()) {
                    textured = new TexturedFace(face, textured.uvs(), Side.NORTH);
                }
                quads.add(bake(textured, skinState, index, rand, EDGE_SHADE));
            } else {
                // For doors the alternate texture is the upper half, not the top
                boolean alternate = skin.alternate() && !skin.isDoor();
                quads.add(bake(TexturedFace.of(face, skin.rotation(), alternate), skinState, index, rand, 255));
            }
            if (skinState == null) {
                // The wireframe of an empty slot is seen through: its faces are drawn from both sides
                java.util.List<Vec3> corners = new java.util.ArrayList<>(face.positions());
                java.util.Collections.reverse(corners);
                Face back = Face.of(face.slot(), face.cull(), corners.toArray(Vec3[]::new));
                quads.add(bake(TexturedFace.of(back, skin.rotation(), false), null, index, rand, 255));
            }
        }
        return List.copyOf(quads);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        Map<String, Skin> skins = skins(data);
        List<RenderType> types = new ArrayList<>();
        types.add(RenderType.solid());
        // The wireframe of empty slots
        types.add(RenderType.cutout());
        for (Skin skin : skins.values()) {
            types.add(renderType(skin.blockState(), rand));
        }
        return ChunkRenderTypeSet.of(types);
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        for (Skin skin : skins(data).values()) {
            BlockState state = skin.blockState();
            if (state != null) {
                return modelOf(state).getParticleIcon(ModelData.EMPTY);
            }
        }
        return originalModel.getParticleIcon(data);
    }

    private static Map<String, Skin> skins(ModelData data) {
        Map<String, Skin> skins = data.get(CopycatBlockEntity.SKINS);
        return skins == null ? Map.of() : skins;
    }

    private static int slotIndex(List<SkinSlot> slots, String id) {
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).id().equals(id)) {
                return i;
            }
        }
        return 0;
    }

    /** The render type of a skin: the first chunk render type of its model; cutout for the wireframe of empty slots. */
    private static RenderType renderType(@Nullable BlockState skin, RandomSource rand) {
        if (skin == null) {
            return RenderType.cutout();
        }
        List<RenderType> types = modelOf(skin).getRenderTypes(skin, rand, ModelData.EMPTY).asList();
        return types.isEmpty() ? RenderType.solid() : types.get(0);
    }

    private static BakedModel modelOf(BlockState state) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
    }

    /** Brightness of the edges of shingles and ridges (255 is the normal brightness). */
    private static final int EDGE_SHADE = 165;

    private BakedQuad bake(
            TexturedFace textured, @Nullable BlockState skin, int slotIndex, RandomSource rand, int brightness) {
        TextureAtlasSprite sprite = originalModel.getParticleIcon(ModelData.EMPTY);
        int tint = -1;
        if (skin != null) {
            BakedQuad source = sourceQuad(skin, Direction.values()[textured.textureSide().ordinal()], rand);
            if (source != null) {
                sprite = source.getSprite();
                if (source.isTinted()) {
                    tint = (slotIndex + 1) * TINT_FACTOR + source.getTintIndex();
                }
            } else {
                sprite = modelOf(skin).getParticleIcon(ModelData.EMPTY);
            }
        }
        Face face = textured.face();
        Vec3 normal = face.normal();
        QuadBakingVertexConsumer builder = new QuadBakingVertexConsumer();
        builder.setSprite(sprite);
        builder.setTintIndex(tint);
        builder.setShade(true);
        // Smooth lighting extrapolates the light of faces reaching beyond the block, with dark or coloured results
        // (task 9.16): such faces, and the ridge tiles as a whole, are lit evenly
        builder.setHasAmbientOcclusion(!Face.isFlat(face.slot()) && insideBlock(face));
        builder.setDirection(Direction.getNearest(normal.x(), normal.y(), normal.z()));
        List<Vec3> positions = face.positions();
        for (int i = 0; i < 4; i++) {
            // A triangle is a quad whose last corner repeats the third
            int corner = Math.min(i, positions.size() - 1);
            Vec3 p = positions.get(corner);
            TexturedFace.Uv uv = textured.uvs().get(corner);
            builder.addVertex((float) p.x(), (float) p.y(), (float) p.z())
                    .setColor(brightness, brightness, brightness, 255)
                    .setUv(sprite.getU((float) uv.u()), sprite.getV((float) uv.v()))
                    .setUv2(0, 0)
                    .setNormal((float) normal.x(), (float) normal.y(), (float) normal.z());
        }
        return builder.bakeQuad();
    }

    private static boolean insideBlock(Face face) {
        double e = 1e-4;
        for (Vec3 p : face.positions()) {
            if (p.x() < -e || p.x() > 1 + e || p.y() < -e || p.y() > 1 + e || p.z() < -e || p.z() > 1 + e) {
                return false;
            }
        }
        return true;
    }

    /** The first quad of the skin's model on that side, or of the unculled quads if there is none. */
    @Nullable
    private static BakedQuad sourceQuad(BlockState skin, Direction side, RandomSource rand) {
        BakedModel model = modelOf(skin);
        RenderType type = renderType(skin, rand);
        List<BakedQuad> quads = model.getQuads(skin, side, rand, ModelData.EMPTY, type);
        if (quads.isEmpty()) {
            quads = model.getQuads(skin, null, rand, ModelData.EMPTY, type);
        }
        for (BakedQuad quad : quads) {
            if (quad.getDirection() == side) {
                return quad;
            }
        }
        return quads.isEmpty() ? null : quads.get(0);
    }
}
//?}
