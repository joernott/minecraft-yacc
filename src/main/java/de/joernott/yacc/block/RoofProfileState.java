package de.joernott.yacc.block;

import de.joernott.yacc.core.roof.RoofProfile;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The block state property {@code partner} of roof blocks: the profile of the roof on the other side of a corner.
 * For straight roofs and corners within one family, it is the roof's own profile; otherwise the corner is a mixed
 * corner.
 */
public enum RoofProfileState implements StringRepresentable {
    ROOF(RoofProfile.ROOF),
    STEEP_LOWER(RoofProfile.STEEP_LOWER),
    STEEP_UPPER(RoofProfile.STEEP_UPPER),
    WIDE_LOWER(RoofProfile.WIDE_LOWER),
    WIDE_UPPER(RoofProfile.WIDE_UPPER);

    /** The profiles of the roofs at the eaves: only they form corners with roofs of another profile (task 36.4). */
    public static final EnumProperty<RoofProfileState> PROPERTY =
            EnumProperty.create("partner", RoofProfileState.class, ROOF, STEEP_LOWER, WIDE_LOWER);

    private final RoofProfile profile;

    RoofProfileState(RoofProfile profile) {
        this.profile = profile;
    }

    public RoofProfile profile() {
        return profile;
    }

    public static RoofProfileState of(RoofProfile profile) {
        return valueOf(profile.name());
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
