package de.joernott.yacc.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The block state property {@code part} of door blocks (task 11.1): the middle block of an open door with two hinges
 * and an odd width is split into two halves, one in each wing. Both show the skin, but only the owner holds it: the
 * copy drops neither the skin nor itself, so splitting a block creates no items.
 */
public enum DoorPartState implements StringRepresentable {
    FULL,
    HALF,
    HALF_COPY;

    public static final EnumProperty<DoorPartState> PROPERTY = EnumProperty.create("part", DoorPartState.class);

    public boolean isHalf() {
        return this != FULL;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
