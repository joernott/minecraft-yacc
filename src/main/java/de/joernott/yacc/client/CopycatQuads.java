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
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The quads of yacc blocks, the same for all loaders (sprint 14) and Minecraft versions (sprint 15): the faces of the
 * block's shape from {@code core}, each with the texture of the skin of its slot. The model of the loader asks for
 * them per side and layer. Empty slots show the wireframe texture.
 */
public final class CopycatQuads {
    /**
     * Tint indices of skins: {@code (slot index + 1) · TINT_FACTOR + tint index of the skin's quad}. Since 26.1 the
     * tint index is the index into a list of tint sources, so the factor is small.
     */
    //? if >=26.1 {
    /*public static final int TINT_FACTOR = 4;
    *///?} else {
    public static final int TINT_FACTOR = 1000;
    //?}

    /** Brightness of the edges of shingles and ridges (255 is the normal brightness). */
    private static final int EDGE_SHADE = 165;

    /** A model that draws yacc blocks with these quads (the door renderer uses them too). */
    public interface Holder {
        CopycatQuads quads();
    }

    /**
     * The quads of a side and layer.
     *
     * @param flat the indices of the quads without smooth lighting
     * @param edges the indices of the darker quads of the edges of shingles and ridges
     */
    public record Built(List<BakedQuad> quads, BitSet flat, BitSet edges) {
        public boolean ambientOcclusion(int index) {
            return !flat.get(index);
        }

        /** The color of the quad (ARGB): white, or grey for edges. */
        public int color(int index) {
            int b = edges.get(index) ? EDGE_SHADE : 255;
            return 0xFF << 24 | b << 16 | b << 8 | b;
        }
    }

    private record SkinKey(@Nullable BlockState block, int rotation, boolean alternate) {}

    /**
     * The texture that the faces of a slot take from the model of their skin in the world (connected textures, task
     * 37.2), instead of the whole sprite of the plain skin: a sprite and the rectangle of the atlas the quad of the
     * skin shows of it.
     */
    public record Texture(TextureAtlasSprite sprite, float u0, float v0, float u1, float v1) {}

    /**
     * @param sprites the textures of the model that built the quads (compared by identity)
     * @param textures the textures from the world per slot and side of the texture (see {@link Texture})
     */
    private record Key(
            List<Object> sprites,
            BlockState state,
            int context,
            Map<String, SkinKey> skins,
            Map<String, List<Texture>> textures,
            @Nullable Direction side,
            @Nullable Layer layer) {}

    private final TextureAtlasSprite wireframe;
    /**
     * The texture of empty hinges, rods and figures (sprint 19, task 23.3): given for item models, else taken from the
     * block atlas when it is first needed.
     */
    @Nullable
    private TextureAtlasSprite metal;

    /** The slots that show solid dark iron while they are empty: the wireframe would make parts hover (task 23.3). */
    private static final java.util.Set<String> METAL_SLOTS = java.util.Set.of(
            de.joernott.yacc.core.door.DoorShapes.HINGE_SLOT,
            de.joernott.yacc.core.rod.RodShapes.ROD,
            de.joernott.yacc.core.rod.RodShapes.KNOB,
            de.joernott.yacc.core.vane.VaneShapes.FIGURE);

    /**
     * Built quads per block state, context, skins, side and layer. Chunks are rebuilt often, and the same roof with
     * the same skins is usually used many times. One cache for all models (task 36.5): every block state has its own
     * model, and a cache per model had no common limit. When it is full it is emptied; what is still shown is built
     * again when its chunk is next rebuilt. The models of a resource reload have new textures and so new keys.
     */
    private static final Map<Key, Built> CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    private static final int CACHE_LIMIT = 60_000;

    /** Empties the cache of the quads (after a resource reload: the old quads show the old textures). */
    public static void forget() {
        CACHE.clear();
    }

    /** The textures the model was created with, as part of the key of the cache. */
    private final List<Object> sprites;

    /** @param wireframe the texture of empty slots, the particle texture of the block's model */
    public CopycatQuads(TextureAtlasSprite wireframe) {
        this(wireframe, null);
    }

    /**
     * @param metal the texture of empty hinges, rods and figures, or null to take it from the block atlas when it is
     *     first needed. Item models since 1.21.11 are baked during a resource reload, when the atlas still has its
     *     old sprites: they give it from the texture slot {@code metal} of the copycat model.
     */
    public CopycatQuads(TextureAtlasSprite wireframe, @Nullable TextureAtlasSprite metal) {
        this(wireframe, metal, null);
    }

    /** @param arrow the arrow of the elevator (sprint 28), or null to take it from the block atlas, like metal */
    public CopycatQuads(
            TextureAtlasSprite wireframe, @Nullable TextureAtlasSprite metal, @Nullable TextureAtlasSprite arrow) {
        this.wireframe = wireframe;
        this.metal = metal;
        this.arrow = arrow;
        this.sprites = java.util.Arrays.asList(new Identity(wireframe), new Identity(metal), new Identity(arrow));
    }

    /** An object that equals only itself, whatever its class says. */
    private record Identity(@Nullable Object object) {
        @Override
        public boolean equals(Object other) {
            return other instanceof Identity identity && identity.object == object;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(object);
        }
    }

    /** The up/down arrow on the sides of bare elevators (sprint 28). */
    @Nullable
    private TextureAtlasSprite arrow;

    private TextureAtlasSprite arrowSprite() {
        if (arrow == null) {
            arrow = blockSprite(de.joernott.yacc.Yacc.id("block/elevator_arrow"));
        }
        return arrow;
    }

    /** The texture of empty slots: dark iron for hinges, rods and figures, else the wireframe. */
    private TextureAtlasSprite emptySprite(String slot) {
        if (!METAL_SLOTS.contains(slot)) {
            return wireframe;
        }
        if (metal == null) {
            metal = blockSprite(de.joernott.yacc.Yacc.id("block/dark_iron"));
        }
        return metal;
    }

    /** A sprite of the block atlas. */
    private static TextureAtlasSprite blockSprite(net.minecraft.resources.ResourceLocation id) {
        //? if >=1.21.11 {
        /*return Minecraft.getInstance()
                .getAtlasManager()
                .getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS)
                .getSprite(id);
        *///?} else {
        return Minecraft.getInstance()
                .getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)
                .apply(id);
        //?}
    }

    /**
     * The quads of a yacc block state with its skins on one side ({@code null}: the faces inside the block), of one
     * layer ({@code null}: all).
     */
    public Built quads(
            BlockState state, Map<String, Skin> skins, @Nullable Direction side, RandomSource rand, @Nullable Layer layer) {
        return quads(state, 0, skins, side, rand, layer);
    }

    /**
     * The quads of a block state in a context of its neighbours ({@link CopycatBlock#context}, task 34.2), which adds
     * faces like the ridge between two shingled roofs.
     */
    public Built quads(
            BlockState state,
            int context,
            Map<String, Skin> skins,
            @Nullable Direction side,
            RandomSource rand,
            @Nullable Layer layer) {
        return quads(state, context, skins, Map.of(), side, rand, layer);
    }

    /**
     * The quads of a block state whose skins take textures from the world around the block (connected textures, task
     * 37.2).
     *
     * @param textures per slot, for each side of the texture (index of {@link Direction}), the texture or null for the
     *     plain one
     */
    public Built quads(
            BlockState state,
            int context,
            Map<String, Skin> skins,
            Map<String, List<Texture>> textures,
            @Nullable Direction side,
            RandomSource rand,
            @Nullable Layer layer) {
        if (!(state.getBlock() instanceof CopycatBlock block)) {
            return new Built(List.of(), new BitSet(), new BitSet());
        }
        Map<String, Skin> shown =
                block instanceof DoorBlock ? DoorBlock.displaySkins((context & DoorBlock.UPPER) != 0, skins) : skins;
        Map<String, SkinKey> key = new HashMap<>();
        shown.forEach((slot, skin) -> key.put(slot, new SkinKey(skin.blockState(), skin.rotation(), skin.alternate())));
        Key cacheKey = new Key(sprites, state, context, key, textures, side, layer);
        Built built = CACHE.get(cacheKey);
        if (built == null) {
            // Not computeIfAbsent: building asks the models of the skins, which may come back here
            built = build(block, state, context, shown, textures, side, rand, layer);
            if (CACHE.size() >= CACHE_LIMIT) {
                CACHE.clear();
            }
            Built other = CACHE.putIfAbsent(cacheKey, built);
            if (other != null) {
                built = other;
            }
        }
        return built;
    }

    /** All quads of a block state without skins (items): the faces of all sides. */
    public List<BakedQuad> allQuads(BlockState state) {
        RandomSource rand = RandomSource.create(42);
        List<BakedQuad> all = new ArrayList<>(quads(state, Map.of(), null, rand, null).quads());
        for (Direction side : Direction.values()) {
            all.addAll(quads(state, Map.of(), side, rand, null).quads());
        }
        return all;
    }

    /** The layers of a block with these skins: solid, cutout for the wireframe, and those of the skins. */
    public static List<Layer> layers(Map<String, Skin> skins, RandomSource rand) {
        List<Layer> layers = new ArrayList<>();
        layers.add(Layer.SOLID);
        layers.add(Layer.CUTOUT);
        for (Skin skin : skins.values()) {
            Layer layer = Layer.of(skin.blockState(), rand);
            if (!layers.contains(layer)) {
                layers.add(layer);
            }
        }
        return layers;
    }

    /** The sprite of particles of a block with these skins: the one of the first skin, else the wireframe. */
    public TextureAtlasSprite particleIcon(Map<String, Skin> skins) {
        for (Skin skin : skins.values()) {
            BlockState state = skin.blockState();
            if (state != null) {
                return particle(state);
            }
        }
        return wireframe;
    }

    private Built build(
            CopycatBlock block,
            BlockState state,
            int context,
            Map<String, Skin> skins,
            Map<String, List<Texture>> textures,
            @Nullable Direction side,
            RandomSource rand,
            @Nullable Layer layer) {
        List<SkinSlot> slots = block.slots();
        Side cull = side == null ? null : Side.values()[side.ordinal()];
        List<BakedQuad> quads = new ArrayList<>();
        BitSet flat = new BitSet();
        BitSet edges = new BitSet();
        for (Face face : block.shape(state, context).faces()) {
            if (face.cull() != cull) {
                continue;
            }
            String slot = Face.skinSlot(face.slot());
            boolean edge = Face.isEdge(face.slot());
            Skin skin = skins.getOrDefault(slot, Skin.EMPTY);
            BlockState skinState = skin.blockState();
            if (layer != null && layer != Layer.of(skinState, rand)) {
                continue;
            }
            int index = slotIndex(slots, slot);
            // Smooth lighting extrapolates the light of faces reaching beyond the block, with dark or coloured
            // results (task 9.16): such faces, and the ridge tiles as a whole, are lit evenly
            boolean ambientOcclusion = !Face.isFlat(face.slot()) && insideBlock(face);
            List<TexturedFace> textured = new ArrayList<>();
            if (edge) {
                // The edges of shingles and ridges always show the side texture, darker
                TexturedFace edgeFace = TexturedFace.of(face, skin.rotation(), false);
                if (!edgeFace.textureSide().isHorizontal()) {
                    edgeFace = new TexturedFace(face, edgeFace.uvs(), Side.NORTH);
                }
                textured.add(edgeFace);
            } else {
                // For doors the alternate texture is the upper half, not the top
                boolean alternate = skin.alternate() && !skin.isDoor();
                textured.add(TexturedFace.of(face, skin.rotation(), alternate));
            }
            boolean wireframeFace = skinState == null && emptySprite(slot) == wireframe;
            if (wireframeFace) {
                // The wireframe of an empty slot is seen through: its faces are drawn from both sides
                List<Vec3> corners = new ArrayList<>(face.positions());
                Collections.reverse(corners);
                Face back = Face.of(face.slot(), face.cull(), corners.toArray(Vec3[]::new));
                textured.add(TexturedFace.of(back, skin.rotation(), false));
            }
            for (TexturedFace texturedFace : textured) {
                if (!ambientOcclusion) {
                    flat.set(quads.size());
                }
                if (edge) {
                    edges.set(quads.size());
                }
                List<Texture> fromWorld = textures.get(slot);
                quads.add(bake(
                        texturedFace,
                        emptySprite(slot),
                        skinState,
                        fromWorld == null ? null : fromWorld.get(texturedFace.textureSide().ordinal()),
                        Layer.of(skinState, rand),
                        index,
                        rand,
                        edge ? EDGE_SHADE : 255,
                        ambientOcclusion));
            }
        }
        if (block instanceof de.joernott.yacc.block.ElevatorBlock) {
            // The arrows of an elevator, on the sides without a skin (decision E4)
            for (Side arrowSide : de.joernott.yacc.core.elevator.Elevators.ARROW_SIDES) {
                Face arrowFace = de.joernott.yacc.core.elevator.Elevators.arrow(arrowSide);
                Skin skin = skins.getOrDefault(arrowFace.slot(), Skin.EMPTY);
                if (arrowFace.cull() != cull || !skin.isEmpty() || (layer != null && layer != Layer.of(null, rand))) {
                    continue;
                }
                quads.add(bake(
                        TexturedFace.of(arrowFace, 0, false),
                        arrowSprite(),
                        null,
                        null,
                        Layer.of(null, rand),
                        slotIndex(slots, arrowFace.slot()),
                        rand,
                        255,
                        true));
            }
        }
        return new Built(List.copyOf(quads), flat, edges);
    }

    private static int slotIndex(List<SkinSlot> slots, String id) {
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).id().equals(id)) {
                return i;
            }
        }
        return 0;
    }

    /** The particle sprite of a skin block. */
    private static TextureAtlasSprite particle(BlockState state) {
        //? if >=26.1 {
        /*return Minecraft.getInstance()
                .getModelManager()
                .getBlockStateModelSet()
                .get(state)
                .particleMaterial()
                .sprite();
        *///?} elif >=1.21.11 {
        /*return Minecraft.getInstance().getBlockRenderer().getBlockModel(state).particleIcon();
        *///?} else {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state).getParticleIcon();
        //?}
    }

    private BakedQuad bake(
            TexturedFace textured,
            TextureAtlasSprite empty,
            @Nullable BlockState skin,
            @Nullable Texture fromWorld,
            Layer layer,
            int slotIndex,
            RandomSource rand,
            int brightness,
            boolean ambientOcclusion) {
        TextureAtlasSprite sprite = empty;
        int tint = -1;
        if (skin != null) {
            BakedQuad source = sourceQuad(skin, Direction.values()[textured.textureSide().ordinal()], rand);
            if (source != null) {
                sprite = sprite(source);
                if (tintIndex(source) >= 0) {
                    tint = (slotIndex + 1) * TINT_FACTOR + tintIndex(source);
                }
            } else {
                sprite = particle(skin);
            }
        }
        // The part of its sprite that the face spans from 0 to 16: all of it, or what the skin shows in the world
        float u0 = sprite.getU0();
        float v0 = sprite.getV0();
        float u1 = sprite.getU1();
        float v1 = sprite.getV1();
        float uScale = 1;
        float vScale = 1;
        if (fromWorld != null && sprite.getU1() != sprite.getU0() && sprite.getV1() != sprite.getV0()) {
            uScale = (fromWorld.u1() - fromWorld.u0()) / (sprite.getU1() - sprite.getU0());
            vScale = (fromWorld.v1() - fromWorld.v0()) / (sprite.getV1() - sprite.getV0());
            u0 = fromWorld.u0();
            v0 = fromWorld.v0();
            u1 = fromWorld.u1();
            v1 = fromWorld.v1();
        }
        Face face = textured.face();
        Vec3 normal = face.normal();
        List<Vec3> positions = face.positions();
        float[] x = new float[4];
        float[] y = new float[4];
        float[] z = new float[4];
        float[] u = new float[4];
        float[] v = new float[4];
        for (int i = 0; i < 4; i++) {
            // A triangle is a quad whose last corner repeats the third
            int corner = Math.min(i, positions.size() - 1);
            Vec3 p = positions.get(corner);
            TexturedFace.Uv uv = textured.uvs().get(corner);
            x[i] = (float) p.x();
            y[i] = (float) p.y();
            z[i] = (float) p.z();
            // As a part of the plain sprite first, so that the unit of its coordinates doesn't matter
            u[i] = u0 + (sprite.getU((float) uv.u()) - sprite.getU0()) * uScale;
            v[i] = v0 + (sprite.getV((float) uv.v()) - sprite.getV0()) * vScale;
        }
        if (fromWorld != null) {
            sprite = fromWorld.sprite();
        }
        //? if >=1.21.11 {
        /*Direction direction =
                Direction.getApproximateNearest((float) normal.x(), (float) normal.y(), (float) normal.z());
        org.joml.Vector3fc[] corners = new org.joml.Vector3fc[4];
        long[] uvs = new long[4];
        for (int i = 0; i < 4; i++) {
            corners[i] = new org.joml.Vector3f(x[i], y[i], z[i]);
            uvs[i] = net.minecraft.client.model.geom.builders.UVPair.pack(u[i], v[i]);
        }
        *///?} else {
        Direction direction = Direction.getNearest(normal.x(), normal.y(), normal.z());
        //?}
        //? if >=26.3 {
        /*var material = new net.minecraft.client.resources.model.sprite.Material.Baked(sprite, false);
        var transparency = switch (layer) {
            case SOLID -> com.mojang.blaze3d.platform.Transparency.NONE;
            case TRANSLUCENT -> com.mojang.blaze3d.platform.Transparency.TRANSLUCENT;
            default -> com.mojang.blaze3d.platform.Transparency.TRANSPARENT;
        };
        *///?} elif >=26.1 {
        /*var itemRenderType = layer == Layer.TRANSLUCENT
                ? net.minecraft.client.renderer.Sheets.translucentBlockItemSheet()
                : net.minecraft.client.renderer.Sheets.cutoutBlockItemSheet();
        *///?}
        //? if >=26.3 && neoforge {
        /*int color = 0xFF << 24 | brightness << 16 | brightness << 8 | brightness;
        return new BakedQuad(
                corners[0], corners[1], corners[2], corners[3], uvs[0], uvs[1], uvs[2], uvs[3],
                direction,
                BakedQuad.MaterialInfo.of(material, transparency, tint, null, 0, ambientOcclusion),
                net.neoforged.neoforge.client.model.quad.BakedNormals.of(
                        net.neoforged.neoforge.client.model.quad.BakedNormals.pack(
                                (float) normal.x(), (float) normal.y(), (float) normal.z())),
                net.neoforged.neoforge.client.model.quad.BakedColors.of(color));
        *///?} elif >=26.3 {
        /*return new BakedQuad(
                corners[0], corners[1], corners[2], corners[3], uvs[0], uvs[1], uvs[2], uvs[3],
                direction,
                BakedQuad.MaterialInfo.of(material, transparency, tint, null, 0));
        *///?} elif >=26.1 && neoforge {
        /*int color = 0xFF << 24 | brightness << 16 | brightness << 8 | brightness;
        return new BakedQuad(
                corners[0], corners[1], corners[2], corners[3], uvs[0], uvs[1], uvs[2], uvs[3],
                direction,
                new BakedQuad.MaterialInfo(sprite, layer.section(), itemRenderType, tint, true, 0, ambientOcclusion),
                net.neoforged.neoforge.client.model.quad.BakedNormals.of(
                        net.neoforged.neoforge.client.model.quad.BakedNormals.pack(
                                (float) normal.x(), (float) normal.y(), (float) normal.z())),
                net.neoforged.neoforge.client.model.quad.BakedColors.of(color));
        *///?} elif >=26.1 {
        /*// The color of edges and smooth light are set when the quads are emitted (Built)
        return new BakedQuad(
                corners[0], corners[1], corners[2], corners[3], uvs[0], uvs[1], uvs[2], uvs[3],
                direction,
                new BakedQuad.MaterialInfo(sprite, layer.section(), itemRenderType, tint, true, 0));
        *///?} elif >=1.21.11 && neoforge {
        /*int color = 0xFF << 24 | brightness << 16 | brightness << 8 | brightness;
        return new BakedQuad(
                corners[0], corners[1], corners[2], corners[3], uvs[0], uvs[1], uvs[2], uvs[3],
                tint, direction, sprite, true, 0,
                net.neoforged.neoforge.client.model.quad.BakedNormals.of(
                        net.neoforged.neoforge.client.model.quad.BakedNormals.pack(
                                (float) normal.x(), (float) normal.y(), (float) normal.z())),
                net.neoforged.neoforge.client.model.quad.BakedColors.of(color),
                ambientOcclusion);
        *///?} elif >=1.21.11 {
        /*// The color of edges is set when the quads are emitted (Built.color)
        return new BakedQuad(
                corners[0], corners[1], corners[2], corners[3], uvs[0], uvs[1], uvs[2], uvs[3],
                tint, direction, sprite, true, 0);
        *///?} else {
        return legacyQuad(x, y, z, u, v, normal, brightness, tint, direction, sprite, ambientOcclusion);
        //?}
    }

    //? if <1.21.11 {
    /** Integers per vertex of {@code DefaultVertexFormat.BLOCK}: position, color, texture, light, normal. */
    private static final int VERTEX_SIZE = 8;

    /** A quad in the vertex format of Minecraft before 1.21.5: eight integers per vertex. */
    private static BakedQuad legacyQuad(
            float[] x,
            float[] y,
            float[] z,
            float[] u,
            float[] v,
            Vec3 normal,
            int brightness,
            int tint,
            Direction direction,
            TextureAtlasSprite sprite,
            boolean ambientOcclusion) {
        int packedNormal = ((int) Math.round(normal.x() * 127) & 0xFF)
                | ((int) Math.round(normal.y() * 127) & 0xFF) << 8
                | ((int) Math.round(normal.z() * 127) & 0xFF) << 16;
        // Colors are stored as bytes R, G, B, A, read as a little-endian integer
        int color = 0xFF << 24 | brightness << 16 | brightness << 8 | brightness;
        int[] vertices = new int[4 * VERTEX_SIZE];
        for (int i = 0; i < 4; i++) {
            int offset = i * VERTEX_SIZE;
            vertices[offset] = Float.floatToRawIntBits(x[i]);
            vertices[offset + 1] = Float.floatToRawIntBits(y[i]);
            vertices[offset + 2] = Float.floatToRawIntBits(z[i]);
            vertices[offset + 3] = color;
            vertices[offset + 4] = Float.floatToRawIntBits(u[i]);
            vertices[offset + 5] = Float.floatToRawIntBits(v[i]);
            vertices[offset + 6] = 0;
            vertices[offset + 7] = packedNormal;
        }
        //? if neoforge {
        return new BakedQuad(vertices, tint, direction, sprite, true, ambientOcclusion);
        //?} else {
        /*return new BakedQuad(vertices, tint, direction, sprite, true);
        *///?}
    }
    //?}

    private static boolean insideBlock(Face face) {
        double e = 1e-4;
        for (Vec3 p : face.positions()) {
            if (p.x() < -e || p.x() > 1 + e || p.y() < -e || p.y() > 1 + e || p.z() < -e || p.z() > 1 + e) {
                return false;
            }
        }
        return true;
    }

    /** The sprite of a quad. */
    public static TextureAtlasSprite sprite(BakedQuad quad) {
        //? if >=26.1 {
        /*return quad.materialInfo().sprite();
        *///?} elif >=1.21.11 {
        /*return quad.sprite();
        *///?} else {
        return quad.getSprite();
        //?}
    }

    /** The tint index of a quad, -1 if it is not tinted. */
    public static int tintIndex(BakedQuad quad) {
        //? if >=26.1 {
        /*return quad.materialInfo().tintIndex();
        *///?} elif >=1.21.11 {
        /*return quad.tintIndex();
        *///?} else {
        return quad.getTintIndex();
        //?}
    }

    /** The direction of a quad. */
    public static Direction direction(BakedQuad quad) {
        //? if >=1.21.11 {
        /*return quad.direction();
        *///?} else {
        return quad.getDirection();
        //?}
    }

    /** The first quad of the skin's model on that side, or of the unculled quads if there is none. */
    @Nullable
    private static BakedQuad sourceQuad(BlockState skin, Direction side, RandomSource rand) {
        //? if >=26.1 {
        /*List<BakedQuad> quads = new ArrayList<>();
        List<BakedQuad> inside = new ArrayList<>();
        var parts = new ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(skin).collectParts(rand, parts);
        for (var part : parts) {
            quads.addAll(part.getQuads(side));
            inside.addAll(part.getQuads(null));
        }
        if (quads.isEmpty()) {
            quads = inside;
        }
        *///?} elif >=1.21.11 {
        /*List<BakedQuad> quads = new ArrayList<>();
        List<BakedQuad> inside = new ArrayList<>();
        for (var part : Minecraft.getInstance().getBlockRenderer().getBlockModel(skin).collectParts(rand)) {
            quads.addAll(part.getQuads(side));
            inside.addAll(part.getQuads(null));
        }
        if (quads.isEmpty()) {
            quads = inside;
        }
        *///?} elif neoforge {
        net.minecraft.client.resources.model.BakedModel model =
                Minecraft.getInstance().getBlockRenderer().getBlockModel(skin);
        net.minecraft.client.renderer.RenderType type = Layer.of(skin, rand).chunk();
        net.neoforged.neoforge.client.model.data.ModelData empty = net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
        List<BakedQuad> quads = model.getQuads(skin, side, rand, empty, type);
        if (quads.isEmpty()) {
            quads = model.getQuads(skin, null, rand, empty, type);
        }
        //?} else {
        /*net.minecraft.client.resources.model.BakedModel model =
                Minecraft.getInstance().getBlockRenderer().getBlockModel(skin);
        List<BakedQuad> quads = model.getQuads(skin, side, rand);
        if (quads.isEmpty()) {
            quads = model.getQuads(skin, null, rand);
        }
        *///?}
        for (BakedQuad quad : quads) {
            if (direction(quad) == side) {
                return quad;
            }
        }
        return quads.isEmpty() ? null : quads.get(0);
    }
}
