plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.1-neoforge"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    // Version- and loader-specific properties from `stonecutter.properties.toml`
    properties {
        tags(version, loader)
    }

    // Constants for Stonecutter comments, e.g. `//? if neoforge {`
    constants {
        match(loader, "fabric", "neoforge")
    }

    swaps["mod_version"] = "\"${properties.get("mod.version")}\";"
    swaps["minecraft"] = "\"${node.metadata.version}\";"

    replacements {
        // Replacements work in both directions (when the active node changes), so they must be unambiguous
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
            replace(".location()", ".identifier()")
            replace(".getNormal()", ".getUnitVec3i()")
            replace("import net.minecraft.world.entity.animal.Cow;", "import net.minecraft.world.entity.animal.cow.Cow;")
            replace("import net.minecraft.world.entity.monster.Zombie;", "import net.minecraft.world.entity.monster.zombie.Zombie;")
        }
        string(current.parsed >= "1.21.11" && loader == "neoforge") {
            replace("net.neoforged.neoforge.client.model.data.", "net.neoforged.neoforge.model.data.")
            replace("net.neoforged.neoforge.common.util.TriState", "net.minecraft.util.TriState")
        }
        // The GameTest framework was rewritten in 1.21.5; Fabric has an annotation of its own
        string(current.parsed >= "1.21.5" && loader == "fabric") {
            replace("import net.minecraft.gametest.framework.GameTest;", "import net.fabricmc.fabric.api.gametest.v1.GameTest;")
            replace("@GameTest(template = ", "@GameTest(structure = ")
        }
        // NeoForge registers the tests of YaccGameTests itself since 1.21.11 (GameTestRegistration)
        string(current.parsed >= "1.21.11" && loader == "neoforge") {
            replace("import net.minecraft.gametest.framework.GameTest;", "import de.joernott.yacc.gametest.neoforge.GameTestRegistration.GameTest;")
            replace("@net.neoforged.neoforge.gametest.GameTestHolder(", "@de.joernott.yacc.gametest.neoforge.GameTestRegistration.GameTestHolder(")
            replace("@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(", "@de.joernott.yacc.gametest.neoforge.GameTestRegistration.PrefixGameTestTemplate(")
        }
    }
}
