package de.joernott.yacc.client;

import de.joernott.yacc.Yacc;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/**
 * A development tool to look at the rendering of the blocks without a person at the computer: with the system
 * property {@code yacc.renderCheck=<script>} (Gradle: {@code ./gradlew :1.21.1-neoforge:runRenderCheck}), the
 * client creates a new flat creative world, runs the lines of the script and quits. The screenshots are in
 * {@code run/neoforge-rendercheck/screenshots}.
 *
 * <p>With the Gradle property {@code renderServer=<host:port>}, the client joins that server instead, e.g. the
 * test server on the VM, so that the blocks are checked on a dedicated server.
 *
 * <p>Script lines: {@code /<command>} runs a command as the player; {@code wait <ticks>}; {@code benchmark};
 * {@code sneak-use x y z}, {@code use x y z}, {@code attack x y z} and {@code sneak-attack x y z} click on the top of a
 * block;
 * {@code screenshot
 * <name>}; {@code quit}. Empty lines and lines starting with {@code #} are ignored. The script ends with quit.
 */
public final class RenderCheck {
    private static final String WORLD = "yacc-rendercheck";
    private static final int START_TICKS = 60;

    private static Deque<String> lines;
    /** Measures the baking of the models (set by the loader-specific client code). */
    public static Runnable benchmark = () -> {};
    private static boolean worldRequested;
    private static int waitTicks = START_TICKS;
    private static boolean muted;
    /** The key a {@code hold} line holds down until the next line. */
    private static net.minecraft.client.KeyMapping held;

    private RenderCheck() {}

    /**
     * True if the client connects to a server ({@code --quickPlayMultiplayer}, Gradle property
     * {@code renderServer}) instead of creating a world. The player must be an operator there.
     */
    private static boolean multiplayer() {
        return Boolean.getBoolean("yacc.renderCheck.multiplayer");
    }

    /** True if the client runs a render check. */
    public static boolean enabled() {
        return lines != null;
    }

    /** Reads the script named by the system property, if it is set. */
    public static void init() {
        String script = System.getProperty("yacc.renderCheck", "");
        if (script.isBlank()) {
            return;
        }
        try {
            lines = new ArrayDeque<>(Files.readAllLines(Path.of(script)));
            lines.add("quit");
            Yacc.LOGGER.info("Render check with {} lines from {}", lines.size(), script);
        } catch (IOException e) {
            Yacc.LOGGER.error("Can't read the render check script {}", script, e);
        }
    }

    /** Called at the end of every client tick. */
    public static void tick(Minecraft minecraft) {
        if (lines == null) {
            return;
        }
        if (!muted) {
            // The check runs on the desktop of a person: no music, no sounds. On the first tick, because Fabric
            // initializes the mod before the options exist
            muted = true;
            minecraft.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0);
            minecraft.options.save();
        }
        if (screen(minecraft) instanceof net.minecraft.client.gui.screens.DisconnectedScreen) {
            // Nobody is at the computer to press a button: give up instead of waiting forever
            Yacc.LOGGER.error("Render check: disconnected from the server, quitting");
            lines = null;
            minecraft.stop();
            return;
        }
        if (minecraft.level == null || minecraft.player == null) {
            if (!worldRequested
                    && !multiplayer()
                    && (screen(minecraft) instanceof TitleScreen
                            || screen(minecraft)
                                    instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)) {
                minecraft.options.onboardAccessibility = false;
                minecraft.options.save();
                worldRequested = true;
                createWorld(minecraft);
            }
            return;
        }
        //? if >=26.2 {
        /*if (!minecraft.gui.hud.isHidden()) {
            minecraft.gui.hud.toggle();
        }
        *///?} else {
        minecraft.options.hideGui = true;
        //?}
        // The window may lose the focus while the check runs; then Minecraft opens the pause menu
        minecraft.options.pauseOnLostFocus = false;
        if (screen(minecraft) instanceof net.minecraft.client.gui.screens.PauseScreen) {
            //? if >=26.2 {
            /*minecraft.gui.setScreen(null);
            *///?} else {
            minecraft.setScreen(null);
            //?}
        }
        // Creative players stay where the script puts them
        if (minecraft.player.getAbilities().mayfly && !minecraft.player.getAbilities().flying) {
            minecraft.player.getAbilities().flying = true;
            minecraft.player.onUpdateAbilities();
        }
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }
        if (held != null) {
            held.setDown(false);
            held = null;
        }
        while (!lines.isEmpty()) {
            String line = lines.poll().trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            Yacc.LOGGER.info("Render check: {}", line);
            if (line.startsWith("/")) {
                minecraft.player.connection.sendCommand(line.substring(1));
                waitTicks = 2;
            } else if (line.startsWith("wait ")) {
                waitTicks = Integer.parseInt(line.substring(5).trim());
            } else if (line.startsWith("screenshot ")) {
                String name = line.substring(11).trim() + ".png";
                //? if >=26.2 {
                /*Screenshot.grab(minecraft.gameDirectory, name, minecraft.gameRenderer.mainRenderTarget(), 1, message -> Yacc.LOGGER
                        .info("Render check: {}", message.getString()));
                *///?} elif >=1.21.11 {
                /*Screenshot.grab(minecraft.gameDirectory, name, minecraft.getMainRenderTarget(), 1, message -> Yacc.LOGGER
                        .info("Render check: {}", message.getString()));
                *///?} else {
                Screenshot.grab(minecraft.gameDirectory, name, minecraft.getMainRenderTarget(), message -> Yacc.LOGGER
                        .info("Render check: {}", message.getString()));
                //?}
                waitTicks = 5;
            } else if (line.startsWith("sneak-use ")) {
                // Shift-right-click with an empty hand on a block: opens the dialog of a yacc block
                String[] parts = line.substring(10).trim().split("\\s+");
                net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(
                        Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                var player = minecraft.player;
                sneak(player, true);
                minecraft.gameMode.useItemOn(
                        player,
                        net.minecraft.world.InteractionHand.MAIN_HAND,
                        new net.minecraft.world.phys.BlockHitResult(
                                net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
                sneak(player, false);
                waitTicks = 10;
            } else if (line.startsWith("use ") || line.startsWith("attack ") || line.startsWith("sneak-attack ")) {
                // Right- or left-click on the top of a block with the item in the hand, like a player (sprint 24)
                String[] parts = line.substring(line.indexOf(' ') + 1).trim().split("\\s+");
                net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(
                        Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                var player = minecraft.player;
                boolean sneaking = line.startsWith("sneak-");
                if (sneaking) {
                    sneak(player, true);
                }
                if (line.startsWith("use ")) {
                    minecraft.gameMode.useItemOn(
                            player,
                            net.minecraft.world.InteractionHand.MAIN_HAND,
                            new net.minecraft.world.phys.BlockHitResult(
                                    net.minecraft.world.phys.Vec3.atCenterOf(pos),
                                    net.minecraft.core.Direction.UP,
                                    pos,
                                    false));
                } else {
                    minecraft.gameMode.startDestroyBlock(pos, net.minecraft.core.Direction.UP);
                }
                if (sneaking) {
                    sneak(player, false);
                }
                waitTicks = 10;
            } else if (line.startsWith("hold ")) {
                // Holds the jump or sneak key for some ticks, like a player (sprint 28: elevators)
                String[] parts = line.substring(5).trim().split("\\s+");
                held = parts[0].equals("jump") ? minecraft.options.keyJump : minecraft.options.keyShift;
                held.setDown(true);
                waitTicks = Integer.parseInt(parts[1]);
            } else if (line.equals("position")) {
                Yacc.LOGGER.info(
                        "Render check: position {} {} {}",
                        minecraft.player.getX(),
                        minecraft.player.getY(),
                        minecraft.player.getZ());
            } else if (line.equals("close")) {
                minecraft.player.closeContainer();
                waitTicks = 2;
            } else if (line.equals("benchmark")) {
                benchmark.run();
            } else if (line.equals("silhouettes")) {
                //? if <1.21.11
                Silhouettes.write(minecraft);
            } else if (line.equals("quit")) {
                lines = null;
                minecraft.stop();
            } else {
                Yacc.LOGGER.warn("Render check: unknown line {}", line);
            }
            return;
        }
    }

    /** The open screen, or null. */
    private static net.minecraft.client.gui.screens.Screen screen(Minecraft minecraft) {
        //? if >=26.2 {
        /*return minecraft.gui.screen();
        *///?} else {
        return minecraft.screen;
        //?}
    }

    /** The player starts or stops sneaking, on the client and the server. */
    private static void sneak(net.minecraft.client.player.LocalPlayer player, boolean sneaking) {
        //? if >=1.21.11 {
        /*player.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerInputPacket(
                new net.minecraft.world.entity.player.Input(false, false, false, false, false, sneaking, false)));
        *///?} else {
        player.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(
                player,
                sneaking
                        ? net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY
                        : net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
        //?}
        player.setShiftKeyDown(sneaking);
    }

    private static void createWorld(Minecraft minecraft) {
        Path saves = minecraft.gameDirectory.toPath().resolve("saves").resolve(WORLD);
        try {
            if (Files.exists(saves)) {
                try (var paths = Files.walk(saves)) {
                    paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
                }
            }
        } catch (IOException e) {
            Yacc.LOGGER.warn("Can't delete the old render check world", e);
        }
        //? if >=1.21.11 {
        /*var rules = new net.minecraft.world.level.gamerules.GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures());
        rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME, false, null);
        rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_WEATHER, false, null);
        rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS, false, null);
        *///?} else {
        var rules = new net.minecraft.world.level.GameRules();
        rules.getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, null);
        rules.getRule(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE).set(false, null);
        rules.getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, null);
        //?}
        //? if >=26.1 {
        /*LevelSettings settings = new LevelSettings(
                WORLD,
                GameType.CREATIVE,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false),
                true,
                WorldDataConfiguration.DEFAULT);
        *///?} else {
        LevelSettings settings = new LevelSettings(
                WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT);
        //?}
        minecraft.createWorldOpenFlows()
                .createFreshLevel(
                        WORLD,
                        settings,
                        new WorldOptions(1L, false, false),
                        //? if >=1.21.2 {
                        /*registries -> registries
                                .lookupOrThrow(Registries.WORLD_PRESET)
                                .getOrThrow(WorldPresets.FLAT)
                                .value()
                                .createWorldDimensions(),
                        *///?} else {
                        registries -> registries
                                .registryOrThrow(Registries.WORLD_PRESET)
                                .getHolderOrThrow(WorldPresets.FLAT)
                                .value()
                                .createWorldDimensions(),
                        //?}
                        new TitleScreen());
    }
}
