package de.joernott.yacc.core.skin;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * What the paintbrush carries (sprint 24, concept review 0.7): the skins of the slots of the block it was loaded from,
 * in the order of the slots, and whether that block was linked. The brush never carries shape settings (B1). An empty
 * brush is neutral: it paints blocks bare.
 *
 * @param <T> the type of a skin (Minecraft's {@code Skin} in the mod, strings in the tests)
 * @param skins the skins by slot, the first slot first; empty skins of unlinked blocks are included, because painting
 *     copies them too
 * @param linked true if the first skin covers all faces
 */
public record Brush<T>(Map<String, T> skins, boolean linked) {
    /** The slot name under which the eyedropper keeps the block it picked up (B5). */
    public static final String ANY = "*";

    public Brush {
        skins = Collections.unmodifiableMap(new LinkedHashMap<>(skins));
    }

    /** The neutral brush: white bristles, paints the camouflage away. */
    public static <T> Brush<T> neutral() {
        return new Brush<>(Map.of(), true);
    }

    /** A brush with one block for all faces, linked (the eyedropper, B5). */
    public static <T> Brush<T> of(T skin) {
        return new Brush<>(Map.of(ANY, skin), true);
    }

    public boolean isNeutral() {
        return skins.isEmpty();
    }

    /** The first skin: the one a linked brush paints onto all faces, and the color of the bristles. */
    public Optional<T> first() {
        return skins.values().stream().findFirst();
    }

    /**
     * Loads the brush from a block (B1, B4).
     *
     * @param slots the slots of the block
     * @param shown the skin the faces of a slot show
     * @param linked whether the block is linked
     * @param isEmpty whether a skin is empty
     * @return the brush; neutral if the block shows no skin
     */
    public static <T> Brush<T> pickUp(
            List<SkinSlot> slots, Function<String, T> shown, boolean linked, Predicate<T> isEmpty) {
        Map<String, T> skins = new LinkedHashMap<>();
        boolean any = false;
        for (int i = 0; i < slots.size(); i++) {
            SkinSlot slot = slots.get(i);
            T skin = shown.apply(slot.id());
            any |= !isEmpty.test(skin);
            // A linked block keeps only the first skin and those of glass and hinges (they are not linked)
            if (!linked || i == 0 || (slot.kind().independent() && !isEmpty.test(skin))) {
                skins.put(slot.id(), skin);
            }
        }
        return any ? new Brush<>(skins, linked) : neutral();
    }

    /**
     * The skins a block gets when it is painted with this brush (B2, P4).
     *
     * <ul>
     *   <li>Neutral brush: all slots empty, the block linked.
     *   <li>Linked brush: the first slot gets the first skin of the brush; glass and hinges the skin of the slot of the
     *       same name, if the brush has one, else they keep theirs; the other slots are empty (the first skin covers
     *       them). The block is linked.
     *   <li>Unlinked brush: every slot gets the skin of the slot of the same name, if the brush has one, else it keeps
     *       its skin. The block is unlinked.
     * </ul>
     *
     * A slot keeps its skin if the brush's skin is not allowed there.
     *
     * @param slots the slots of the painted block
     * @param current the skins the slots have now
     * @param empty the empty skin
     * @param allowed whether a skin may go into a slot
     * @return the new skin of every slot, in the order of the slots
     */
    public Map<String, T> paint(
            List<SkinSlot> slots, Function<String, T> current, T empty, BiPredicate<SkinSlot, T> allowed) {
        Map<String, T> result = new LinkedHashMap<>();
        for (int i = 0; i < slots.size(); i++) {
            SkinSlot slot = slots.get(i);
            T wanted;
            if (isNeutral()) {
                wanted = empty;
            } else if (linked && i == 0) {
                wanted = first().orElse(empty);
            } else if (skins.containsKey(slot.id())) {
                wanted = skins.get(slot.id());
            } else if (linked && !slot.kind().independent()) {
                wanted = empty;
            } else {
                wanted = current.apply(slot.id());
            }
            if (wanted != empty && !wanted.equals(empty) && !allowed.test(slot, wanted)) {
                wanted = current.apply(slot.id());
            }
            result.put(slot.id(), wanted);
        }
        return result;
    }

    /** Whether a block painted with this brush is linked. */
    public boolean paintsLinked() {
        return linked || isNeutral();
    }
}
