package de.joernott.yacc.client;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.block.DoorBlock;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.TexturedFace;
import de.joernott.yacc.core.geometry.Vec3;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.skin.Skin;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
import org.jetbrains.annotations.Nullable;

/**
 * The quads of yacc blocks, the same for all loaders (sprint 14): the faces of the block's shape from {@code core},
 * each with the texture of the skin of its slot. The model of the loader (NeoForge: {@code CopycatModel}, Fabric:
 * {@code FabricCopycatModel}) asks for them per side and render type. Empty slots show the texture of the wrapped
 * model, the wireframe.
 */
public final class CopycatQuads {
    /** Tint indices of skins: {@code (slot index + 1) · TINT_FACTOR + tint index of the skin's quad}. */
    public static final int TINT_FACTOR = 1000;

    /** Brightness of the edges of shingles and ridges (255 is the normal brightness). */
    private static final int EDGE_SHADE = 165;

    /** Integers per vertex of {@code DefaultVertexFormat.BLOCK}: position, color, texture, light, normal. */
    private static final int VERTEX_SIZE = 8;

    /**
     * The quads of a side and render type.
     *
     * @param flat the indices of the quads without smooth lighting
     */
    public record Built(List<BakedQuad> quads, BitSet flat) {
        public boolean ambientOcclusion(int index) {
            return !flat.get(index);
        }
    }

    private record SkinKey(@Nullable BlockState block, int rotation, boolean alternate) {}

    private record Key(
            BlockState state, Map<String, SkinKey> skins, @Nullable Direction side, @Nullable RenderType renderType) {}

    private final BakedModel original;

    /**
     * Built quads per block state, skins, side and render type. Chunks are rebuilt often, and the same roof with the
     * same skins is usually used many times. The cache belongs to the model, so a resource reload empties it.
     */
    private final Map<Key, Built> cache = Collections.synchronizedMap(new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, Built> eldest) {
            return size() > 20_000;
        }
    });

    /** @param original the model of the block state, whose texture is the wireframe of empty slots */
    public CopycatQuads(BakedModel original) {
        this.original = original;
    }

    /**
     * The quads of a yacc block state with its skins on one side ({@code null}: the faces inside the block), of one
     * render type ({@code null}: all).
     */
    public Built quads(
            BlockState state,
            Map<String, Skin> skins,
            @Nullable Direction side,
            RandomSource rand,
            @Nullable RenderType renderType) {
        if (!(state.getBlock() instanceof CopycatBlock block)) {
            return new Built(List.of(), new BitSet());
        }
        Map<String, Skin> shown = block instanceof DoorBlock ? DoorBlock.displaySkins(state, skins) : skins;
        Map<String, SkinKey> key = new HashMap<>();
        shown.forEach((slot, skin) -> key.put(slot, new SkinKey(skin.blockState(), skin.rotation(), skin.alternate())));
        return cache.computeIfAbsent(
                new Key(state, key, side, renderType), k -> build(block, state, shown, side, rand, renderType));
    }

    /** The render types of a block with these skins: solid, cutout for the wireframe, and those of the skins. */
    public static List<RenderType> renderTypes(Map<String, Skin> skins, RandomSource rand) {
        List<RenderType> types = new ArrayList<>();
        types.add(RenderType.solid());
        types.add(RenderType.cutout());
        for (Skin skin : skins.values()) {
            RenderType type = renderType(skin.blockState(), rand);
            if (!types.contains(type)) {
                types.add(type);
            }
        }
        return types;
    }

    /** The render type of a skin: the first chunk render type of its model; cutout for the wireframe of empty slots. */
    public static RenderType renderType(@Nullable BlockState skin, RandomSource rand) {
        if (skin == null) {
            return RenderType.cutout();
        }
        //? if neoforge {
        List<RenderType> types = modelOf(skin)
                .getRenderTypes(skin, rand, net.neoforged.neoforge.client.model.data.ModelData.EMPTY)
                .asList();
        return types.isEmpty() ? RenderType.solid() : types.get(0);
        //?} else {
        /*return net.minecraft.client.renderer.ItemBlockRenderTypes.getChunkRenderType(skin);
        *///?}
    }

    /** The sprite of particles of a block with these skins: the one of the first skin, else the wireframe. */
    public TextureAtlasSprite particleIcon(Map<String, Skin> skins) {
        for (Skin skin : skins.values()) {
            BlockState state = skin.blockState();
            if (state != null) {
                return modelOf(state).getParticleIcon();
            }
        }
        return original.getParticleIcon();
    }

    private Built build(
            CopycatBlock block,
            BlockState state,
            Map<String, Skin> skins,
            @Nullable Direction side,
            RandomSource rand,
            @Nullable RenderType renderType) {
        List<SkinSlot> slots = block.slots();
        Side cull = side == null ? null : Side.values()[side.ordinal()];
        List<BakedQuad> quads = new ArrayList<>();
        BitSet flat = new BitSet();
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
            // Smooth lighting extrapolates the light of faces reaching beyond the block, with dark or coloured
            // results (task 9.16): such faces, and the ridge tiles as a whole, are lit evenly
            boolean ambientOcclusion = !Face.isFlat(face.slot()) && insideBlock(face);
            List<TexturedFace> textured = new ArrayList<>();
            List<Integer> brightness = new ArrayList<>();
            if (edge) {
                // The edges of shingles and ridges always show the side texture, darker
                TexturedFace edgeFace = TexturedFace.of(face, skin.rotation(), false);
                if (!edgeFace.textureSide().isHorizontal()) {
                    edgeFace = new TexturedFace(face, edgeFace.uvs(), Side.NORTH);
                }
                textured.add(edgeFace);
                brightness.add(EDGE_SHADE);
            } else {
                // For doors the alternate texture is the upper half, not the top
                boolean alternate = skin.alternate() && !skin.isDoor();
                textured.add(TexturedFace.of(face, skin.rotation(), alternate));
                brightness.add(255);
            }
            if (skinState == null) {
                // The wireframe of an empty slot is seen through: its faces are drawn from both sides
                List<Vec3> corners = new ArrayList<>(face.positions());
                Collections.reverse(corners);
                Face back = Face.of(face.slot(), face.cull(), corners.toArray(Vec3[]::new));
                textured.add(TexturedFace.of(back, skin.rotation(), false));
                brightness.add(255);
            }
            for (int i = 0; i < textured.size(); i++) {
                if (!ambientOcclusion) {
                    flat.set(quads.size());
                }
                quads.add(bake(textured.get(i), skinState, index, rand, brightness.get(i), ambientOcclusion));
            }
        }
        return new Built(List.copyOf(quads), flat);
    }

    private static int slotIndex(List<SkinSlot> slots, String id) {
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).id().equals(id)) {
                return i;
            }
        }
        return 0;
    }

    private static BakedModel modelOf(BlockState state) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
    }

    private BakedQuad bake(
            TexturedFace textured,
            @Nullable BlockState skin,
            int slotIndex,
            RandomSource rand,
            int brightness,
            boolean ambientOcclusion) {
        TextureAtlasSprite sprite = original.getParticleIcon();
        int tint = -1;
        if (skin != null) {
            BakedQuad source = sourceQuad(skin, Direction.values()[textured.textureSide().ordinal()], rand);
            if (source != null) {
                sprite = source.getSprite();
                if (source.isTinted()) {
                    tint = (slotIndex + 1) * TINT_FACTOR + source.getTintIndex();
                }
            } else {
                sprite = modelOf(skin).getParticleIcon();
            }
        }
        Face face = textured.face();
        Vec3 normal = face.normal();
        int packedNormal = ((int) Math.round(normal.x() * 127) & 0xFF)
                | ((int) Math.round(normal.y() * 127) & 0xFF) << 8
                | ((int) Math.round(normal.z() * 127) & 0xFF) << 16;
        // Colors are stored as bytes R, G, B, A, read as a little-endian integer
        int color = 0xFF << 24 | brightness << 16 | brightness << 8 | brightness;
        int[] vertices = new int[4 * VERTEX_SIZE];
        List<Vec3> positions = face.positions();
        for (int i = 0; i < 4; i++) {
            // A triangle is a quad whose last corner repeats the third
            int corner = Math.min(i, positions.size() - 1);
            Vec3 p = positions.get(corner);
            TexturedFace.Uv uv = textured.uvs().get(corner);
            int offset = i * VERTEX_SIZE;
            vertices[offset] = Float.floatToRawIntBits((float) p.x());
            vertices[offset + 1] = Float.floatToRawIntBits((float) p.y());
            vertices[offset + 2] = Float.floatToRawIntBits((float) p.z());
            vertices[offset + 3] = color;
            vertices[offset + 4] = Float.floatToRawIntBits(sprite.getU((float) uv.u()));
            vertices[offset + 5] = Float.floatToRawIntBits(sprite.getV((float) uv.v()));
            vertices[offset + 6] = 0;
            vertices[offset + 7] = packedNormal;
        }
        Direction direction = Direction.getNearest(normal.x(), normal.y(), normal.z());
        //? if neoforge {
        return new BakedQuad(vertices, tint, direction, sprite, true, ambientOcclusion);
        //?} else {
        /*return new BakedQuad(vertices, tint, direction, sprite, true);
        *///?}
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
        //? if neoforge {
        RenderType type = renderType(skin, rand);
        net.neoforged.neoforge.client.model.data.ModelData empty = net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
        List<BakedQuad> quads = model.getQuads(skin, side, rand, empty, type);
        if (quads.isEmpty()) {
            quads = model.getQuads(skin, null, rand, empty, type);
        }
        //?} else {
        /*List<BakedQuad> quads = model.getQuads(skin, side, rand);
        if (quads.isEmpty()) {
            quads = model.getQuads(skin, null, rand);
        }
        *///?}
        for (BakedQuad quad : quads) {
            if (quad.getDirection() == side) {
                return quad;
            }
        }
        return quads.isEmpty() ? null : quads.get(0);
    }
}
