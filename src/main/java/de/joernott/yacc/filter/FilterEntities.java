package de.joernott.yacc.filter;

import de.joernott.yacc.core.filter.FilterSettings;
import de.joernott.yacc.core.filter.FilterSettings.Age;
import de.joernott.yacc.core.filter.FilterSettings.Kind;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.VehicleEntity;

/** Entities and filter settings in Minecraft terms (sprint 13): the subject of an entity, and saving the settings. */
public final class FilterEntities {
    private FilterEntities() {}

    /** The entity as the filter sees it: its type, player name, kinds and age (concept, "Filter block"). */
    public static FilterSettings.Subject subject(Entity entity) {
        Set<Kind> kinds = EnumSet.noneOf(Kind.class);
        String playerName = null;
        if (entity instanceof Player player) {
            kinds.add(Kind.PLAYER);
            playerName = de.joernott.yacc.compat.Compat.name(player.getGameProfile());
        }
        if (entity instanceof Enemy) {
            kinds.add(Kind.HOSTILE);
        }
        if (entity instanceof NeutralMob) {
            kinds.add(Kind.NEUTRAL);
        }
        if (entity instanceof Projectile) {
            kinds.add(Kind.PROJECTILE);
        }
        if (entity instanceof ItemEntity) {
            kinds.add(Kind.ITEM);
        }
        if (entity instanceof VehicleEntity) {
            kinds.add(Kind.VEHICLE);
        }
        if (kinds.isEmpty() && entity instanceof LivingEntity) {
            // Animals, villagers, golems and other living entities that are neither hostile nor neutral
            kinds.add(Kind.FRIENDLY);
        }
        Age age = entity instanceof LivingEntity living ? (living.isBaby() ? Age.CHILD : Age.ADULT) : null;
        String type = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        return new FilterSettings.Subject(type, playerName, kinds, age);
    }

    /** True if the ID is a registered entity type. */
    public static boolean isEntityType(String id) {
        net.minecraft.resources.ResourceLocation location = net.minecraft.resources.ResourceLocation.tryParse(id);
        return location != null && BuiltInRegistries.ENTITY_TYPE.containsKey(location);
    }

    public static CompoundTag save(FilterSettings settings) {
        CompoundTag tag = new CompoundTag();
        tag.putString("mode", settings.mode().name().toLowerCase(Locale.ROOT));
        tag.put("types", strings(settings.entityTypes()));
        tag.put("players", strings(settings.playerNames()));
        tag.put("kinds", strings(settings.kinds().stream().map(k -> k.name().toLowerCase(Locale.ROOT)).toList()));
        tag.put("ages", strings(settings.ages().stream().map(a -> a.name().toLowerCase(Locale.ROOT)).toList()));
        tag.putBoolean("invert", settings.invertWhenPowered());
        return tag;
    }

    /** The settings saved in the tag; unknown values are left out. */
    public static FilterSettings load(CompoundTag tag) {
        FilterSettings.Mode mode = "pass".equals(de.joernott.yacc.compat.Nbt.string(tag, "mode")) ? FilterSettings.Mode.PASS : FilterSettings.Mode.BLOCK;
        Set<Kind> kinds = EnumSet.noneOf(Kind.class);
        for (String kind : list(tag, "kinds")) {
            for (Kind value : Kind.values()) {
                if (value.name().equalsIgnoreCase(kind)) {
                    kinds.add(value);
                }
            }
        }
        Set<Age> ages = EnumSet.noneOf(Age.class);
        for (String age : list(tag, "ages")) {
            for (Age value : Age.values()) {
                if (value.name().equalsIgnoreCase(age)) {
                    ages.add(value);
                }
            }
        }
        return new FilterSettings(
                mode,
                Set.copyOf(list(tag, "types")),
                Set.copyOf(list(tag, "players")),
                kinds,
                ages,
                de.joernott.yacc.compat.Nbt.bool(tag, "invert"));
    }

    private static ListTag strings(java.util.Collection<String> values) {
        ListTag list = new ListTag();
        values.forEach(value -> list.add(StringTag.valueOf(value)));
        return list;
    }

    private static java.util.List<String> list(CompoundTag tag, String key) {
        ListTag list = de.joernott.yacc.compat.Nbt.list(tag, key, Tag.TAG_STRING);
        java.util.List<String> values = new java.util.ArrayList<>();
        for (Tag value : list) {
            values.add(de.joernott.yacc.compat.Nbt.text(value));
        }
        return values;
    }
}
