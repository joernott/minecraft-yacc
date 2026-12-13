package de.joernott.yacc.client.neoforge;

//? if neoforge && <1.21.11 {
import de.joernott.yacc.Yacc;
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.skin.Skin;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Measures how long the copycat model needs to bake the quads of all states of all yacc blocks with skins, first
 * without and then with the cache (render check line {@code benchmark}, task 9.2).
 */
public final class ModelBenchmark {
    private ModelBenchmark() {}

    public static void run() {
        Minecraft minecraft = Minecraft.getInstance();
        RandomSource random = RandomSource.create(42);
        int states = 0;
        long first = 0;
        long second = 0;
        int quads = 0;
        for (CopycatBlock block : YaccBlocks.copycats()) {
            Map<String, Skin> skins = new HashMap<>();
            for (SkinSlot slot : block.slots()) {
                skins.put(slot.id(), Skin.EMPTY.withItem(new ItemStack(Items.STONE_BRICKS)));
            }
            ModelData data = ModelData.builder().with(CopycatBlockEntity.SKINS, skins).build();
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                BakedModel model = minecraft.getBlockRenderer().getBlockModel(state);
                states++;
                long start = System.nanoTime();
                quads += bakeAll(model, state, random, data);
                long middle = System.nanoTime();
                bakeAll(model, state, random, data);
                long end = System.nanoTime();
                first += middle - start;
                second += end - middle;
            }
        }
        Yacc.LOGGER.info(
                "Model benchmark: {} states, {} quads; baking {} ms, from the cache {} ms",
                states,
                quads,
                first / 1_000_000,
                second / 1_000_000);
    }

    /**
     * Measures what the block states of yacc cost when the game starts (task 33.2): computing the shapes from
     * {@code core} and the caches that Minecraft builds for every block state (collision, occlusion per side, sturdy
     * faces). Writes the number of states per block.
     */
    public static void states() {
        int states = 0;
        int shapes = 0;
        long shapeTime = 0;
        long cacheTime = 0;
        StringBuilder perBlock = new StringBuilder();
        for (CopycatBlock block : YaccBlocks.copycats()) {
            var all = block.getStateDefinition().getPossibleStates();
            block.forgetShapes();
            long start = System.nanoTime();
            for (BlockState state : all) {
                // What Minecraft asks for when it starts: the boxes, without the faces (task 36.2)
                block.solid(state);
            }
            long middle = System.nanoTime();
            for (BlockState state : all) {
                state.initCache();
            }
            long end = System.nanoTime();
            shapeTime += middle - start;
            cacheTime += end - middle;
            states += all.size();
            shapes += block.shapeCount();
            perBlock.append(' ')
                    .append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath())
                    .append('=')
                    .append(all.size());
        }
        Yacc.LOGGER.info(
                "State benchmark: {} states, {} shapes; computing the shapes {} ms, state caches {} ms (one thread)",
                states,
                shapes,
                shapeTime / 1_000_000,
                cacheTime / 1_000_000);
        Yacc.LOGGER.info("States per block:{}", perBlock);
    }

    private static int bakeAll(BakedModel model, BlockState state, RandomSource random, ModelData data) {
        int count = 0;
        for (RenderType type : model.getRenderTypes(state, random, data)) {
            count += model.getQuads(state, null, random, data, type).size();
            for (Direction side : Direction.values()) {
                count += model.getQuads(state, side, random, data, type).size();
            }
        }
        return count;
    }
}
//?}
