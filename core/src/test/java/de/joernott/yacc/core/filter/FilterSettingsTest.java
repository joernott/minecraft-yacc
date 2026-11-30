package de.joernott.yacc.core.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.filter.FilterSettings.Age;
import de.joernott.yacc.core.filter.FilterSettings.Kind;
import de.joernott.yacc.core.filter.FilterSettings.Mode;
import de.joernott.yacc.core.filter.FilterSettings.Subject;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FilterSettingsTest {
    private static final Subject COW = new Subject("minecraft:cow", null, Set.of(Kind.FRIENDLY), Age.ADULT);
    private static final Subject CALF = new Subject("minecraft:cow", null, Set.of(Kind.FRIENDLY), Age.CHILD);
    private static final Subject ZOMBIE = new Subject("minecraft:zombie", null, Set.of(Kind.HOSTILE), Age.ADULT);
    private static final Subject BABY_ZOMBIE = new Subject("minecraft:zombie", null, Set.of(Kind.HOSTILE), Age.CHILD);
    private static final Subject STEVE = new Subject("minecraft:player", "Steve", Set.of(Kind.PLAYER), Age.ADULT);
    private static final Subject ARROW = new Subject("minecraft:arrow", null, Set.of(Kind.PROJECTILE), null);
    private static final Subject ITEM = new Subject("minecraft:item", null, Set.of(Kind.ITEM), null);

    @Test
    void theDefaultBlocksEverything() {
        for (Subject subject : Set.of(COW, ZOMBIE, STEVE, ARROW, ITEM)) {
            assertFalse(FilterSettings.DEFAULT.passes(subject, false), subject.toString());
        }
    }

    @Test
    void onlyBabyCowsPass() {
        FilterSettings settings = FilterSettings.DEFAULT
                .withMode(Mode.PASS)
                .withEntityTypes(Set.of("minecraft:cow"))
                .toggled(Age.CHILD);
        assertTrue(settings.passes(CALF, false));
        assertFalse(settings.passes(COW, false));
        assertFalse(settings.passes(BABY_ZOMBIE, false));
        assertFalse(settings.passes(STEVE, false));
    }

    @Test
    void onlyBabyZombiesAreBlocked() {
        FilterSettings settings = FilterSettings.DEFAULT
                .withEntityTypes(Set.of("minecraft:zombie"))
                .toggled(Age.CHILD);
        assertFalse(settings.passes(BABY_ZOMBIE, false));
        assertTrue(settings.passes(ZOMBIE, false));
        assertTrue(settings.passes(CALF, false));
    }

    @Test
    void anyValueOfAGroupIsEnough() {
        FilterSettings settings =
                FilterSettings.DEFAULT.withMode(Mode.PASS).toggled(Kind.PLAYER).toggled(Kind.ITEM);
        assertTrue(settings.passes(STEVE, false));
        assertTrue(settings.passes(ITEM, false));
        assertFalse(settings.passes(ARROW, false));
        assertFalse(settings.passes(COW, false));
        // Toggling again removes the kind
        assertFalse(settings.toggled(Kind.ITEM).passes(ITEM, false));
    }

    @Test
    void entitiesWithoutAgeDontMatchAnAge() {
        FilterSettings adults = FilterSettings.DEFAULT.withMode(Mode.PASS).toggled(Age.ADULT);
        assertTrue(adults.passes(COW, false));
        assertFalse(adults.passes(ARROW, false));
    }

    @Test
    void playersByNameWithoutCase() {
        FilterSettings settings = FilterSettings.DEFAULT.withMode(Mode.PASS).withPlayerNames(Set.of("steve"));
        assertTrue(settings.passes(STEVE, false));
        assertFalse(settings.passes(new Subject("minecraft:player", "Alex", Set.of(Kind.PLAYER), Age.ADULT), false));
        // A listed player and a listed type: either is enough
        FilterSettings both = settings.withEntityTypes(Set.of("minecraft:cow"));
        assertTrue(both.passes(COW, false));
        assertTrue(both.passes(STEVE, false));
    }

    @Test
    void redstoneInvertsTheBlock() {
        FilterSettings settings = FilterSettings.DEFAULT.withMode(Mode.PASS).toggled(Kind.PLAYER);
        assertTrue(settings.passes(STEVE, true));
        FilterSettings inverted = settings.withInvertWhenPowered(true);
        assertTrue(inverted.passes(STEVE, false));
        assertFalse(inverted.passes(STEVE, true));
        assertTrue(inverted.passes(COW, true));
    }

    @Test
    void theEntityListIsParsedFromText() {
        FilterSettings settings = FilterSettings.DEFAULT.withEntityList(
                " cow, minecraft:zombie, Steve ,, create:contraption", type -> type.equals("minecraft:cow"));
        assertEquals(Set.of("minecraft:cow", "minecraft:zombie", "create:contraption"), settings.entityTypes());
        assertEquals(Set.of("steve"), settings.playerNames());
        assertEquals("minecraft:cow, minecraft:zombie, create:contraption, steve", settings.entityList());
    }
}
