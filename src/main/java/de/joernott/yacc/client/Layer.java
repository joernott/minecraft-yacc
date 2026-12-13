package de.joernott.yacc.client;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The chunk render layers that yacc blocks draw in, the same on all Minecraft versions (sprint 15): 1.21.1 names
 * them with {@code RenderType}, 1.21.11 with {@code ChunkSectionLayer}, where cutout and cutout mipped are one layer.
 */
public enum Layer {
    SOLID,
    CUTOUT_MIPPED,
    CUTOUT,
    TRANSLUCENT;

    /** The layer of a skin: the one of the first part of its model; cutout for the wireframe of empty slots. */
    public static Layer of(@Nullable BlockState skin, RandomSource rand) {
        if (skin == null) {
            return CUTOUT;
        }
        //? if >=26.1 {
        /*var parts = new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
        net.minecraft.client.Minecraft.getInstance()
                .getModelManager()
                .getBlockStateModelSet()
                .get(skin)
                .collectParts(rand, parts);
        // Minecraft chooses the layer of a quad by the pixels it shows; a skin shows the whole texture
        for (var part : parts) {
            for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
                for (var quad : part.getQuads(side)) {
                    return of(quad);
                }
            }
            for (var quad : part.getQuads(null)) {
                return of(quad);
            }
        }
        return SOLID;
        *///?} elif >=1.21.11 && neoforge {
        /*// Asked like for a block in an empty world: the models of some mods (Fusion) name the layer only there
        var parts = net.minecraft.client.Minecraft.getInstance()
                .getBlockRenderer()
                .getBlockModel(skin)
                .collectParts(
                        net.minecraft.world.level.EmptyBlockAndTintGetter.INSTANCE,
                        net.minecraft.core.BlockPos.ZERO,
                        skin,
                        rand);
        return parts.isEmpty() ? SOLID : of(parts.get(0).getRenderType(skin));
        *///?} elif >=1.21.11 {
        /*return of(net.minecraft.client.renderer.ItemBlockRenderTypes.getChunkRenderType(skin));
        *///?} elif neoforge {
        java.util.List<net.minecraft.client.renderer.RenderType> types = net.minecraft.client.Minecraft.getInstance()
                .getBlockRenderer()
                .getBlockModel(skin)
                .getRenderTypes(skin, rand, net.neoforged.neoforge.client.model.data.ModelData.EMPTY)
                .asList();
        return types.isEmpty() ? SOLID : of(types.get(0));
        //?} else {
        /*return of(net.minecraft.client.renderer.ItemBlockRenderTypes.getChunkRenderType(skin));
        *///?}
    }

    //? if >=26.1 {
    /*/^* The layer of a quad that shows the whole texture of its sprite. ^/
    private static Layer of(net.minecraft.client.resources.model.geometry.BakedQuad quad) {
        if (quad.materialInfo().layer() == net.minecraft.client.renderer.chunk.ChunkSectionLayer.TRANSLUCENT) {
            return TRANSLUCENT;
        }
        return of(net.minecraft.client.renderer.chunk.ChunkSectionLayer.byTransparency(
                quad.materialInfo().sprite().contents().transparency()));
    }
    *///?}

    //? if >=1.21.11 {
    /*public static Layer of(net.minecraft.client.renderer.chunk.ChunkSectionLayer layer) {
        return switch (layer) {
            case SOLID -> SOLID;
            case TRANSLUCENT -> TRANSLUCENT;
            // TRIPWIRE until 26.1
            default -> layer.name().equals("TRIPWIRE") ? TRANSLUCENT : CUTOUT;
        };
    }

    /^* The chunk section layer of the layer. ^/
    public net.minecraft.client.renderer.chunk.ChunkSectionLayer section() {
        return switch (this) {
            case SOLID -> net.minecraft.client.renderer.chunk.ChunkSectionLayer.SOLID;
            case TRANSLUCENT -> net.minecraft.client.renderer.chunk.ChunkSectionLayer.TRANSLUCENT;
            default -> net.minecraft.client.renderer.chunk.ChunkSectionLayer.CUTOUT;
        };
    }

    /^* The render type that block entity renderers use for quads of this layer. ^/
    public net.minecraft.client.renderer.rendertype.RenderType entity() {
        return switch (this) {
            // Solid quads are drawn like cutout ones (26.1 has no solid sheet)
            case TRANSLUCENT -> net.minecraft.client.renderer.Sheets.translucentBlockItemSheet();
            // Since 26.2 the item sheet of the block atlas
            default -> net.minecraft.client.renderer.Sheets.cutoutBlockSheet();
        };
    }
    *///?} else {
    public static Layer of(net.minecraft.client.renderer.RenderType type) {
        if (type == net.minecraft.client.renderer.RenderType.solid()) {
            return SOLID;
        }
        if (type == net.minecraft.client.renderer.RenderType.cutoutMipped()) {
            return CUTOUT_MIPPED;
        }
        if (type == net.minecraft.client.renderer.RenderType.translucent()
                || type == net.minecraft.client.renderer.RenderType.tripwire()) {
            return TRANSLUCENT;
        }
        return CUTOUT;
    }

    /** The chunk render type of the layer. */
    public net.minecraft.client.renderer.RenderType chunk() {
        return switch (this) {
            case SOLID -> net.minecraft.client.renderer.RenderType.solid();
            case CUTOUT_MIPPED -> net.minecraft.client.renderer.RenderType.cutoutMipped();
            case CUTOUT -> net.minecraft.client.renderer.RenderType.cutout();
            case TRANSLUCENT -> net.minecraft.client.renderer.RenderType.translucent();
        };
    }

    /** The render type that block entity renderers use for quads of this layer, like NeoForge's RenderTypeHelper. */
    public net.minecraft.client.renderer.RenderType entity() {
        return switch (this) {
            case SOLID -> net.minecraft.client.renderer.Sheets.solidBlockSheet();
            case TRANSLUCENT -> net.minecraft.client.renderer.Sheets.translucentCullBlockSheet();
            default -> net.minecraft.client.renderer.Sheets.cutoutBlockSheet();
        };
    }
    //?}
}
