package de.joernott.yacc.client.fabric;

//? if fabric && <1.21.11 {
/*import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.client.CopycatQuads;
import de.joernott.yacc.client.Layer;
import de.joernott.yacc.skin.Skin;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.MaterialFinder;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/^*
 * The model of all yacc blocks on Fabric (task 14.2): the quads of {@link CopycatQuads} with the skins from the render
 * data of the block entity, emitted with the Fabric Renderer API. Each quad gets the blend mode of its render type,
 * so one block has solid, cutout and translucent parts.
 ^/
public class FabricCopycatModel extends ForwardingBakedModel implements CopycatQuads.Holder {
    private static final Direction[] SIDES = {
        null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    @Nullable
    private final BlockState itemState;

    private final CopycatQuads quads;

    /^*
     * @param base the model of the block state or item (the neutral texture of empty slots)
     * @param itemState the block state shown by the item (without skins), or null for the model of a block state
     ^/
    public FabricCopycatModel(BakedModel base, @Nullable BlockState itemState) {
        this.wrapped = base;
        this.itemState = itemState;
        this.quads = new CopycatQuads(base.getParticleIcon());
    }

    /^* The quads of the block, also drawn by the renderer of swinging doors. ^/
    @Override
    public CopycatQuads quads() {
        return quads;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(
            BlockAndTintGetter level,
            BlockState state,
            BlockPos pos,
            Supplier<RandomSource> random,
            RenderContext context) {
        CopycatBlockEntity.RenderData data = level.getBlockEntityRenderData(pos) instanceof CopycatBlockEntity.RenderData d
                ? d
                : CopycatBlockEntity.RenderData.EMPTY;
        if (!data.hidden()) {
            int neighbours =
                    state.getBlock() instanceof de.joernott.yacc.block.CopycatBlock block ? block.context(level, pos, state) : 0;
            emit(
                    state,
                    neighbours,
                    data.skins(),
                    de.joernott.yacc.client.ConnectedTextures.textures(level, pos, state, data.skins()),
                    random.get(),
                    context);
        }
    }

    /^* Items get the shape without skins. ^/
    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> random, RenderContext context) {
        if (itemState == null) {
            super.emitItemQuads(stack, random, context);
        } else {
            emit(itemState, 0, Map.of(), Map.of(), random.get(), context);
        }
    }

    private void emit(
            BlockState state,
            int neighbours,
            Map<String, Skin> skins,
            Map<String, java.util.List<java.util.List<CopycatQuads.Piece>>> textures,
            RandomSource random,
            RenderContext context) {
        QuadEmitter emitter = context.getEmitter();
        MaterialFinder finder = RendererAccess.INSTANCE.getRenderer().materialFinder();
        for (Layer layer : CopycatQuads.layers(skins, random)) {
            BlendMode blend = BlendMode.fromRenderLayer(layer.chunk());
            RenderMaterial smooth = finder.clear().blendMode(blend).find();
            // Faces reaching beyond the block are lit evenly (task 9.16)
            RenderMaterial flat = finder.clear().blendMode(blend).ambientOcclusion(TriState.FALSE).find();
            for (Direction side : SIDES) {
                CopycatQuads.Built built = quads.quads(state, neighbours, skins, textures, side, random, layer);
                for (int i = 0; i < built.quads().size(); i++) {
                    emitter.fromVanilla(built.quads().get(i), built.ambientOcclusion(i) ? smooth : flat, side);
                    emitter.emit();
                }
            }
        }
    }
}
*///?}
