package de.joernott.yacc.content;

import de.joernott.yacc.skin.Paintbrush;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The paintbrush (sprint 24). Clicks on blocks are handled by {@code YaccInteractions}, which sees them before the
 * blocks do; this class handles the shift-right-click into the air, which resets the brush (I2).
 */
public class PaintbrushItem extends Item {
    public PaintbrushItem(Properties properties) {
        super(properties);
    }

    //? if >=1.21.2 {
    /*@Override
    public net.minecraft.world.InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }
        Paintbrush.reset(level, player, player.getItemInHand(hand));
        return net.minecraft.world.InteractionResult.SUCCESS;
    }
    *///?} else {
    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }
        Paintbrush.reset(level, player, stack);
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
    //?}
}
