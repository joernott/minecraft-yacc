package de.joernott.yacc.core.skin;

import java.util.Objects;

/**
 * A skin slot of a yacc block: it holds the block item whose texture is shown on the faces of the slot.
 *
 * @param id the ID of the slot, used in the faces of the shapes, in saved data and in the translation keys
 *     ({@code yacc.slot.<id>})
 * @param kind which blocks the slot accepts
 */
public record SkinSlot(String id, Kind kind) {
    public SkinSlot {
        Objects.requireNonNull(id);
        Objects.requireNonNull(kind);
    }

    public static SkinSlot normal(String id) {
        return new SkinSlot(id, Kind.NORMAL);
    }

    /** Which blocks a slot accepts. */
    public enum Kind {
        /** Full blocks without block entity. */
        NORMAL,
        /** Like {@link #NORMAL}, and glass panes (the window of the window roof). */
        GLASS,
        /** Like {@link #NORMAL}, and doors, trapdoors, panes and bars (door blocks, sprint 12). */
        DOOR,
        /** Like {@link #NORMAL}; the hinges of doors keep their own skin while the block is linked (sprint 19). */
        HINGE;

        /** True for slots that keep their own skin while the block is linked: glass and hinges. */
        public boolean independent() {
            return this == GLASS || this == HINGE;
        }
    }
}
