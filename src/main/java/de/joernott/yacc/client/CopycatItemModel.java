package de.joernott.yacc.client;

//? if >=1.21.11 {
/*import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.joernott.yacc.Yacc;
import de.joernott.yacc.block.CopycatBlock;
import java.util.List;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/^*
 * The item model of the yacc blocks since 1.21.11 (sprint 15), type {@code yacc:copycat} in the item model definitions
 * ({@code assets/yacc/items}): the quads of the block state that the item shows, without skins, with the display
 * transforms and wireframe texture of the block model {@code yacc:block/copycat}.
 ^/
public record CopycatItemModel(ResourceLocation block) implements ItemModel.Unbaked {
    /^* The ID of the item model type. ^/
    public static final ResourceLocation TYPE = Yacc.id("copycat");

    public static final MapCodec<CopycatItemModel> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(ResourceLocation.CODEC.fieldOf("block").forGetter(CopycatItemModel::block))
            .apply(instance, CopycatItemModel::new));

    /^* The block model with the display transforms and the wireframe texture. ^/
    private static final ResourceLocation MODEL = Yacc.id("block/copycat");

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(MODEL);
    }

    //? if >=26.1 {
    /^@Override
    public ItemModel bake(ItemModel.BakingContext context, org.joml.Matrix4fc transformation) {
        ModelBaker baker = context.blockModelBaker();
        ResolvedModel model = baker.getModel(MODEL);
        TextureSlots slots = model.getTopTextureSlots();
        ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, model, slots);
        if (!(BuiltInRegistries.BLOCK.getValue(block) instanceof CopycatBlock copycat)) {
            return context.missingItemModel();
        }
        var quads = new net.minecraft.client.resources.model.geometry.QuadCollection.Builder();
        var metal = baker.materials().resolveSlot(slots, "metal", () -> "yacc:copycat item").sprite();
        var arrow = baker.materials().resolveSlot(slots, "arrow", () -> "yacc:copycat item").sprite();
        new CopycatQuads(properties.particleMaterial().sprite(), metal, arrow)
                .allQuads(copycat.itemState())
                .forEach(quads::addUnculledFace);
        return new net.minecraft.client.renderer.item.CuboidItemModelWrapper(
                List.of(), quads.build(), properties, transformation);
    }
    ^///?} else {
    @Override
    public ItemModel bake(ItemModel.BakingContext context) {
        ModelBaker baker = context.blockModelBaker();
        ResolvedModel model = baker.getModel(MODEL);
        TextureSlots slots = model.getTopTextureSlots();
        ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, model, slots);
        if (!(BuiltInRegistries.BLOCK.getValue(block) instanceof CopycatBlock copycat)) {
            return context.missingItemModel();
        }
        List<net.minecraft.client.renderer.block.model.BakedQuad> quads =
                new CopycatQuads(
                                properties.particleIcon(),
                                baker.sprites().resolveSlot(slots, "metal", () -> "yacc:copycat item"),
                                baker.sprites().resolveSlot(slots, "arrow", () -> "yacc:copycat item"))
                        .allQuads(copycat.itemState());
        return new net.minecraft.client.renderer.item.BlockModelWrapper(
                List.of(), quads, properties, stack -> Sheets.cutoutBlockSheet());
    }
    //?}

    @Override
    public MapCodec<CopycatItemModel> type() {
        return MAP_CODEC;
    }
}
*///?}
