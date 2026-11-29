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
    public static boolean fpsLabel = true;
    public static boolean coordinateDecimals = true;
    public static boolean pingUnit = true;
    public static boolean clock24Hour = true;
    public static boolean keystrokesJump = true;
    public static boolean cpsLabel = true;
    public static int keystrokesX = -1;
    public static int keystrokesY = 18;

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
        fpsLabel = Boolean.parseBoolean(p.getProperty("settings.fpsLabel", "true"));
        coordinateDecimals = Boolean.parseBoolean(p.getProperty("settings.coordinateDecimals", "true"));
        pingUnit = Boolean.parseBoolean(p.getProperty("settings.pingUnit", "true"));
        clock24Hour = Boolean.parseBoolean(p.getProperty("settings.clock24Hour", "true"));
        keystrokesJump = Boolean.parseBoolean(p.getProperty("settings.keystrokesJump", "true"));
        cpsLabel = Boolean.parseBoolean(p.getProperty("settings.cpsLabel", "true"));
        keystrokesX = Integer.parseInt(p.getProperty("hud.keystrokesX", "-1"));
        keystrokesY = Integer.parseInt(p.getProperty("hud.keystrokesY", "18"));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud.fps", Boolean.toString(showFps));
        p.setProperty("hud.coordinates", Boolean.toString(showCoordinates));
        p.setProperty("hud.cps", Boolean.toString(showCps));
        p.setProperty("hud.ping", Boolean.toString(showPing));
        p.setProperty("hud.clock", Boolean.toString(showClock));
        p.setProperty("hud.keystrokes", Boolean.toString(showKeystrokes));
        p.setProperty("settings.fpsLabel", Boolean.toString(fpsLabel));
        p.setProperty("settings.coordinateDecimals", Boolean.toString(coordinateDecimals));
        p.setProperty("settings.pingUnit", Boolean.toString(pingUnit));
        p.setProperty("settings.clock24Hour", Boolean.toString(clock24Hour));
        p.setProperty("settings.keystrokesJump", Boolean.toString(keystrokesJump));
        p.setProperty("settings.cpsLabel", Boolean.toString(cpsLabel));
        p.setProperty("hud.keystrokesX", Integer.toString(keystrokesX));
        p.setProperty("hud.keystrokesY", Integer.toString(keystrokesY));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "Andosik Client settings");
            }
        } catch (IOException ignored) {
        }
    }
}