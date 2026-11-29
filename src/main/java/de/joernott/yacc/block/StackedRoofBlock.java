package de.joernott.yacc.block;

import de.joernott.yacc.core.roof.RoofProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * One half of a roof whose slope needs two blocks: the steep roof (halves on top of each other) and the wide roof
 * (halves next to each other). Placed onto (or under) its other half, it takes over its {@code facing}.
 */
public class StackedRoofBlock extends RoofBlock {
    private final String partnerFamily;
    private final boolean upper;
    private final boolean vertical;

    /**
     * @param profile the profile of this half, e.g. {@link RoofProfile#STEEP_LOWER}
     * @param partner the profile of the other half
     * @param upper true for the upper half of the slope
     * @param vertical true if the halves are on top of each other (steep), false if next to each other (wide)
     */
    public StackedRoofBlock(
            Properties properties, RoofProfile profile, RoofProfile partner, boolean upper, boolean vertical) {
        this(properties, profile, partner, upper, vertical, false);
    }

    /** @param shingled true for the shingled version */
    public StackedRoofBlock(
            Properties properties,
            RoofProfile profile,
            RoofProfile partner,
            boolean upper,
            boolean vertical,
            boolean shingled) {
        super(properties, profile, shingled);
        this.partnerFamily = partner.family();
        this.upper = upper;
        this.vertical = vertical;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return state;
        }
        if (!vertical) {
            return alignedNextTo(state, context);
        }
        // Upside down, the upper half hangs below the lower half
        boolean up = upper == (state.getValue(HALF) == Half.TOP);
        BlockPos partnerPos = up ? context.getClickedPos().above() : context.getClickedPos().below();
        BlockState partner = context.getLevel().getBlockState(partnerPos);
        if (partner.getBlock() instanceof RoofBlock roof
                && roof.family().equals(partnerFamily)
                && partner.getValue(HALF) == state.getValue(HALF)) {
            BlockState aligned = state.setValue(FACING, partner.getValue(FACING));
            return withCorner(aligned, context.getLevel(), context.getClickedPos());
        }
        return state;
    }

    /**
     * A wide half placed next to its other half takes over its facing: the upper half lies on the high side of the
     * lower half.
     */
    private BlockState alignedNextTo(BlockState state, BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState partner = context.getLevel().getBlockState(pos.relative(side));
            if (partner.getBlock() instanceof RoofBlock roof
                    && roof.family().equals(partnerFamily)
                    && partner.getValue(HALF) == state.getValue(HALF)) {
                Direction facing = partner.getValue(FACING);
                // A lower half next to it has its high side here, an upper half its low side
                Direction towardsUs = upper ? facing : facing.getOpposite();
                if (towardsUs == side.getOpposite()) {
                    BlockState aligned = state.setValue(FACING, facing);
                    return withCorner(aligned, context.getLevel(), pos);
                }
            }
        }
        return state;
    }
}
