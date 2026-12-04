package dev.fastplace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

/**
 * Stores the two block lists in config/fastplace.txt (plain text, one block id per line).
 *
 * HOLDING: no fast placing while you hold one of these blocks.
 * LOOKING: no fast placing while your crosshair is on one of these blocks.
 */
public final class FastPlaceConfig {
    /** Also skip chests, doors, buttons and other things that react to right-click. */
    public static boolean autoSkipInteractive = true;

    public static final Set<String> HOLDING = new TreeSet<>();
    public static final Set<String> LOOKING = new TreeSet<>();

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fastplace.txt");

    static {
        load();
    }

    private FastPlaceConfig() {
    }

    /** "obsidian" -> "minecraft:obsidian" */
    public static String normalize(String raw) {
        String text = raw.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        return text.contains(":") ? text : "minecraft:" + text;
    }

    public static String idOf(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    /** Every block id in the game, sorted (air variants left out). */
    public static List<String> allBlockIds() {
        List<String> ids = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            String id = idOf(block);
            if (id.equals("minecraft:air") || id.equals("minecraft:cave_air") || id.equals("minecraft:void_air")) {
                continue;
            }
            ids.add(id);
        }
        Collections.sort(ids);
        return ids;
    }

    private static void loadDefaults() {
        HOLDING.add("minecraft:obsidian");
        HOLDING.add("minecraft:respawn_anchor");

        LOOKING.add("minecraft:crafting_table");
        LOOKING.add("minecraft:cartography_table");
        LOOKING.add("minecraft:smithing_table");
        LOOKING.add("minecraft:loom");
        LOOKING.add("minecraft:stonecutter");
        LOOKING.add("minecraft:grindstone");
        LOOKING.add("minecraft:lever");
        LOOKING.add("minecraft:note_block");
        LOOKING.add("minecraft:repeater");
        LOOKING.add("minecraft:comparator");
        LOOKING.add("minecraft:cake");
        LOOKING.add("minecraft:respawn_anchor");
    }

    public static void load() {
        HOLDING.clear();
        LOOKING.clear();
        autoSkipInteractive = true;

        if (!Files.exists(FILE)) {
            loadDefaults();
            save();
            return;
        }
        try {
            for (String line : Files.readAllLines(FILE)) {
                String text = line.trim();
                if (text.isEmpty() || text.startsWith("#")) {
                    continue;
                }
                int eq = text.indexOf('=');
                if (eq < 0) {
                    continue;
                }
                String key = text.substring(0, eq).trim();
                String value = text.substring(eq + 1).trim();
                if (value.isEmpty()) {
                    continue;
                }
                switch (key) {
                    case "autoSkipInteractive" -> autoSkipInteractive = Boolean.parseBoolean(value);
                    case "holding" -> HOLDING.add(normalize(value));
                    case "looking" -> LOOKING.add(normalize(value));
                    default -> {
                    }
                }
            }
        } catch (IOException e) {
            // Keep whatever was read.
        }
    }

    public static void save() {
        List<String> lines = new ArrayList<>();
        lines.add("# Fast Place. Edit in-game via Mod Menu, or here (one block id per line).");
        lines.add("autoSkipInteractive=" + autoSkipInteractive);
        for (String id : HOLDING) {
            lines.add("holding=" + id);
        }
        for (String id : LOOKING) {
            lines.add("looking=" + id);
        }
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, lines);
        } catch (IOException e) {
            // Nothing sensible to do; the in-memory lists still work this session.
        }
    }
}
