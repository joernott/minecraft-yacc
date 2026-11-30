package de.joernott.yacc.core.filter;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * The settings of a filter block (concept, "Filter block"; task 13.1): which entities match, and whether matching
 * entities pass or are blocked. An entity matches if all groups agree (AND): the entity list is empty or contains
 * its type or its player name, no kind is selected or it has one of the selected kinds, and no age is selected or it
 * has one of the selected ages. Within a group, any value is enough.
 *
 * @param mode whether matching entities are blocked or pass
 * @param entityTypes entity type IDs ({@code minecraft:cow})
 * @param playerNames player names, compared without case
 * @param kinds the selected kinds
 * @param ages the selected ages
 * @param invertWhenPowered true if the block does the opposite while it is powered by redstone
 */
public record FilterSettings(
        Mode mode,
        Set<String> entityTypes,
        Set<String> playerNames,
        Set<Kind> kinds,
        Set<Age> ages,
        boolean invertWhenPowered) {

    /** A new filter block: it blocks everything that matches, and with nothing selected, everything matches. */
    public static final FilterSettings DEFAULT =
            new FilterSettings(Mode.BLOCK, Set.of(), Set.of(), Set.of(), Set.of(), false);

    /** The most entries of the entity list, so that the data of a block stays small. */
    public static final int MAX_ENTRIES = 64;

    public FilterSettings {
        Objects.requireNonNull(mode);
        entityTypes = copy(entityTypes, false);
        playerNames = copy(playerNames, true);
        kinds = kinds.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(kinds));
        ages = ages.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(ages));
    }

    private static Set<String> copy(Set<String> values, boolean lowerCase) {
        Set<String> result = new LinkedHashSet<>();
        for (String value : values) {
            String trimmed = value.trim();
            if (!trimmed.isEmpty() && result.size() < MAX_ENTRIES) {
                result.add(lowerCase ? trimmed.toLowerCase(Locale.ROOT) : trimmed);
            }
        }
        return java.util.Collections.unmodifiableSet(result);
    }

    /** What happens to the entities that match. */
    public enum Mode {
        /** Matching entities are blocked, all others pass. */
        BLOCK,
        /** Matching entities pass, all others are blocked. */
        PASS
    }

    /** The kinds of entities. An entity can have several (an enderman is hostile and neutral). */
    public enum Kind {
        PLAYER,
        HOSTILE,
        NEUTRAL,
        FRIENDLY,
        PROJECTILE,
        ITEM,
        VEHICLE
    }

    /** The age of living entities; other entities have none. */
    public enum Age {
        CHILD,
        ADULT
    }

    /**
     * An entity as the filter sees it.
     *
     * @param type its entity type ID
     * @param playerName the name of a player, or null
     * @param kinds its kinds
     * @param age its age, or null for entities without age (items, projectiles, vehicles)
     */
    public record Subject(String type, String playerName, Set<Kind> kinds, Age age) {}

    /** True if the entity matches the filter (all groups agree). */
    public boolean matches(Subject subject) {
        boolean listed = (entityTypes.isEmpty() && playerNames.isEmpty())
                || entityTypes.contains(subject.type())
                || (subject.playerName() != null
                        && playerNames.contains(subject.playerName().toLowerCase(Locale.ROOT)));
        boolean kind = kinds.isEmpty() || subject.kinds().stream().anyMatch(kinds::contains);
        boolean age = ages.isEmpty() || (subject.age() != null && ages.contains(subject.age()));
        return listed && kind && age;
    }

    /** True if the entity may pass through the block; {@code powered} is the redstone signal at the block. */
    public boolean passes(Subject subject, boolean powered) {
        boolean matches = matches(subject);
        boolean passes = mode == Mode.PASS ? matches : !matches;
        return invertWhenPowered && powered ? !passes : passes;
    }

    public FilterSettings withMode(Mode newMode) {
        return new FilterSettings(newMode, entityTypes, playerNames, kinds, ages, invertWhenPowered);
    }

    public FilterSettings withEntityTypes(Set<String> types) {
        return new FilterSettings(mode, types, playerNames, kinds, ages, invertWhenPowered);
    }

    public FilterSettings withPlayerNames(Set<String> names) {
        return new FilterSettings(mode, entityTypes, names, kinds, ages, invertWhenPowered);
    }

    /** The settings with the kind switched on or off. */
    public FilterSettings toggled(Kind kind) {
        Set<Kind> newKinds = kinds.isEmpty() ? EnumSet.noneOf(Kind.class) : EnumSet.copyOf(kinds);
        if (!newKinds.remove(kind)) {
            newKinds.add(kind);
        }
        return new FilterSettings(mode, entityTypes, playerNames, newKinds, ages, invertWhenPowered);
    }

    /** The settings with the age switched on or off. */
    public FilterSettings toggled(Age age) {
        Set<Age> newAges = ages.isEmpty() ? EnumSet.noneOf(Age.class) : EnumSet.copyOf(ages);
        if (!newAges.remove(age)) {
            newAges.add(age);
        }
        return new FilterSettings(mode, entityTypes, playerNames, kinds, newAges, invertWhenPowered);
    }

    public FilterSettings withInvertWhenPowered(boolean invert) {
        return new FilterSettings(mode, entityTypes, playerNames, kinds, ages, invert);
    }

    /** The entity list as text: types and player names, separated by commas (the dialog's text field). */
    public String entityList() {
        List<String> entries = new ArrayList<>(entityTypes);
        entries.addAll(playerNames);
        return String.join(", ", entries);
    }

    /**
     * The settings with the entity list from a text: entries with a namespace or a known type are entity types,
     * the others player names.
     *
     * @param isEntityType tells whether an entry without namespace is an entity type of Minecraft ({@code cow})
     */
    public FilterSettings withEntityList(String text, java.util.function.Predicate<String> isEntityType) {
        Set<String> types = new LinkedHashSet<>();
        Set<String> names = new LinkedHashSet<>();
        for (String entry : text.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.contains(":")) {
                types.add(trimmed.toLowerCase(Locale.ROOT));
            } else if (isEntityType.test("minecraft:" + trimmed.toLowerCase(Locale.ROOT))) {
                types.add("minecraft:" + trimmed.toLowerCase(Locale.ROOT));
            } else {
                names.add(trimmed);
            }
        }
        return new FilterSettings(mode, types, names, kinds, ages, invertWhenPowered);
    }
}
