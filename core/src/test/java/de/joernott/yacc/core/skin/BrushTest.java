package de.joernott.yacc.core.skin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BrushTest {
    private static final List<SkinSlot> ROOF = List.of(
            SkinSlot.normal("slope"), SkinSlot.normal("bottom"), SkinSlot.normal("back"), SkinSlot.normal("anchor"));
    private static final List<SkinSlot> DOOR = List.of(
            new SkinSlot("front", SkinSlot.Kind.DOOR),
            new SkinSlot("back", SkinSlot.Kind.DOOR),
            new SkinSlot("hinge", SkinSlot.Kind.HINGE));

    private static Brush<String> pick(List<SkinSlot> slots, Map<String, String> skins, boolean linked) {
        return Brush.pickUp(slots, id -> skins.getOrDefault(id, ""), linked, String::isEmpty);
    }

    private static Map<String, String> paint(Brush<String> brush, List<SkinSlot> slots, Map<String, String> current) {
        return brush.paint(slots, id -> current.getOrDefault(id, ""), "", (slot, skin) -> !skin.equals("forbidden"));
    }

    @Test
    void aLinkedBlockGivesItsFirstSkin() {
        Brush<String> brush = pick(ROOF, Map.of("slope", "oak", "bottom", "stale"), true);
        assertTrue(brush.linked());
        assertEquals(Map.of("slope", "oak"), brush.skins());
        assertEquals("oak", brush.first().orElseThrow());
    }

    @Test
    void anUnlinkedBlockGivesAllSlotsInOrder() {
        Brush<String> brush = pick(ROOF, Map.of("slope", "oak", "back", "stone"), false);
        assertFalse(brush.linked());
        assertEquals(
                List.of("slope", "bottom", "back", "anchor"),
                List.copyOf(brush.skins().keySet()));
        assertEquals("", brush.skins().get("bottom"));
    }

    @Test
    void aBareBlockGivesTheNeutralBrush() {
        assertTrue(pick(ROOF, Map.of(), false).isNeutral());
        assertTrue(pick(ROOF, Map.of(), true).isNeutral());
    }

    @Test
    void hingesComeAlongWithALinkedDoor() {
        Brush<String> brush = pick(DOOR, Map.of("front", "oak", "hinge", "gold"), true);
        assertEquals(Map.of("front", "oak", "hinge", "gold"), brush.skins());
    }

    @Test
    void theNeutralBrushPaintsAllSlotsEmpty() {
        Map<String, String> result = paint(Brush.neutral(), DOOR, Map.of("front", "oak", "hinge", "gold"));
        assertEquals(Map.of("front", "", "back", "", "hinge", ""), result);
        assertTrue(Brush.neutral().paintsLinked());
    }

    @Test
    void aLinkedBrushPaintsItsFirstSkinOntoOtherKinds() {
        Brush<String> brush = pick(ROOF, Map.of("slope", "oak"), true);
        Map<String, String> result = paint(brush, DOOR, Map.of("back", "birch", "hinge", "gold"));
        // The first slot gets the skin, the linked others are emptied, the hinge keeps its own
        assertEquals(Map.of("front", "oak", "back", "", "hinge", "gold"), result);
        assertTrue(brush.paintsLinked());
    }

    @Test
    void aLinkedBrushGivesItsHingeToHinges() {
        Brush<String> brush = pick(DOOR, Map.of("front", "oak", "hinge", "copper"), true);
        Map<String, String> result = paint(brush, DOOR, Map.of("hinge", "gold"));
        assertEquals("copper", result.get("hinge"));
    }

    @Test
    void anUnlinkedBrushCopiesSlotsOfTheSameName() {
        Brush<String> brush = pick(ROOF, Map.of("slope", "oak", "back", "stone"), false);
        Map<String, String> current = new HashMap<>(Map.of("front", "birch", "back", "dirt", "hinge", "gold"));
        Map<String, String> result = paint(brush, DOOR, current);
        // "back" exists in both; the door's other slots keep their skins
        assertEquals(Map.of("front", "birch", "back", "stone", "hinge", "gold"), result);
        assertFalse(brush.paintsLinked());
    }

    @Test
    void anUnlinkedBrushCopiesEmptySlotsToo() {
        Brush<String> brush = pick(ROOF, Map.of("slope", "oak"), false);
        Map<String, String> result = paint(brush, ROOF, Map.of("slope", "dirt", "bottom", "stone"));
        assertEquals(Map.of("slope", "oak", "bottom", "", "back", "", "anchor", ""), result);
    }

    @Test
    void theEyedropperPaintsAllFaces() {
        Brush<String> brush = Brush.of("bricks");
        Map<String, String> result = paint(brush, ROOF, Map.of("bottom", "stone"));
        assertEquals(Map.of("slope", "bricks", "bottom", "", "back", "", "anchor", ""), result);
    }

    @Test
    void aSkinThatIsNotAllowedLeavesTheSlot() {
        Brush<String> brush = Brush.of("forbidden");
        Map<String, String> result = paint(brush, ROOF, Map.of("slope", "oak"));
        assertEquals("oak", result.get("slope"));
    }
}
