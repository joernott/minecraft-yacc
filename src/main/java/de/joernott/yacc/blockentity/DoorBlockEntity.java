package de.joernott.yacc.blockentity;

import de.joernott.yacc.content.YaccBlockEntities;
import de.joernott.yacc.door.DoorAnimations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import de.joernott.yacc.compat.Nbt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The block entity of door blocks: the skin, and the swing of the last move (task 11.4). The server sets the swing
 * when a door opens or closes; the client draws the block turning from where it was to where it is now, and hides
 * the static model meanwhile.
 */
public class DoorBlockEntity extends CopycatBlockEntity {
    /** How long a door takes to swing, in ticks. */
    public static final int SWING_TICKS = 10;

    private Swing swing;
    /**
     * False on the client until the data of the block has arrived: a block that a door moved there is drawn only
     * then, so that it does not flash at its new place before it starts to swing (task 13.10).
     */
    private boolean received;

    /**
     * A swing that ends at the current position of the block.
     *
     * @param axisX the axis of the swing, relative to the block's corner
     * @param axisY see axisX
     * @param axisZ see axisX
     * @param axis the direction of the axis
     * @param angle the angle in degrees around the axis (right-hand rule) from the current position to where the block
     *     was when the swing started
     * @param start the game time when the swing started
     */
    public record Swing(float axisX, float axisY, float axisZ, Direction axis, float angle, long start) {
        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putFloat("x", axisX);
            tag.putFloat("y", axisY);
            tag.putFloat("z", axisZ);
            tag.putInt("axis", axis.get3DDataValue());
            tag.putFloat("angle", angle);
            tag.putLong("start", start);
            return tag;
        }

        static Swing load(CompoundTag tag) {
            return new Swing(
                    Nbt.floatValue(tag, "x"),
                    Nbt.floatValue(tag, "y"),
                    Nbt.floatValue(tag, "z"),
                    Direction.from3DDataValue(Nbt.integer(tag, "axis")),
                    Nbt.floatValue(tag, "angle"),
                    Nbt.longValue(tag, "start"));
        }

        /**
         * The game time when the swing ends. The renderer keeps drawing the block a little longer, until the static
         * model is built again.
         */
        public long end() {
            return start + SWING_TICKS;
        }
    }

    public DoorBlockEntity(BlockPos pos, BlockState state) {
        super(YaccBlockEntities.DOOR.get(), pos, state);
    }

    /** The last swing, or null. */
    public Swing swing() {
        return swing;
    }

    /** True while the block swings. */
    public boolean swinging() {
        return swing != null && level != null && level.getGameTime() < swing.end();
    }

    /** Sets the swing; it reaches the clients with the next update (set it before the skins). */
    public void setSwing(Swing swing) {
        this.swing = swing;
    }

    /** The swing only goes to the clients; it is not saved with the world. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        if (swinging()) {
            tag.put("swing", swing.save());
        }
        return tag;
    }

    @Override
    protected void load(CompoundTag tag, HolderLookup.Provider registries) {
        received = true;
        if (tag.contains("swing")) {
            swing = Swing.load(Nbt.compound(tag, "swing"));
            if (level != null && level.isClientSide()) {
                DoorAnimations.started(this);
            }
        }
        super.load(tag, registries);
    }

    /** Hidden while it swings, and on the client until its data arrived (task 13.10). */
    @Override
    protected boolean modelHidden() {
        return swinging() || (level != null && level.isClientSide() && !received);
    }
}
