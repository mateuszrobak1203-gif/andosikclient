package pl.andosik.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AndosikConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("andosikclient.properties");

    public static boolean showFps = true;
    public static boolean showCoordinates = true;
    public static boolean showCps = true;
    public static boolean showPing = true;
    public static boolean showClock = false;
    public static boolean showKeystrokes = true;

    private AndosikConfig() {}

    public static void load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                p.load(in);
            } catch (IOException ignored) {
            }
        }
        showFps = Boolean.parseBoolean(p.getProperty("hud.fps", "true"));
        showCoordinates = Boolean.parseBoolean(p.getProperty("hud.coordinates", "true"));
        showCps = Boolean.parseBoolean(p.getProperty("hud.cps", "true"));
        showPing = Boolean.parseBoolean(p.getProperty("hud.ping", "true"));
        showClock = Boolean.parseBoolean(p.getProperty("hud.clock", "false"));
        showKeystrokes = Boolean.parseBoolean(p.getProperty("hud.keystrokes", "true"));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud.fps", Boolean.toString(showFps));
        p.setProperty("hud.coordinates", Boolean.toString(showCoordinates));
        p.setProperty("hud.cps", Boolean.toString(showCps));
        p.setProperty("hud.ping", Boolean.toString(showPing));
        p.setProperty("hud.clock", Boolean.toString(showClock));
        p.setProperty("hud.keystrokes", Boolean.toString(showKeystrokes));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "Andosik Client settings");
            }
        } catch (IOException ignored) {
        }
    }
}