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
    public static boolean showArmor = true;
    public static boolean showDirection = false;
    public static boolean showSpeed = false;
    public static boolean showDurability = false;
    public static boolean showItemCount = false;
    public static boolean showCrosshair = false;
    public static boolean fpsLabel = true;
    public static boolean coordinateDecimals = true;
    public static boolean pingUnit = true;
    public static boolean clock24Hour = true;
    public static boolean keystrokesJump = true;
    public static boolean cpsLabel = true;
    public static int keystrokesX = -1;
    public static int keystrokesY = 18;
    public static int fpsX = -1, fpsY = -1;
    public static int cpsX = -1, cpsY = -1;
    public static int coordinatesX = -1, coordinatesY = -1;
    public static int pingX = -1, pingY = -1;
    public static int clockX = -1, clockY = -1;
    public static int brandX = -1, brandY = -1;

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
        showArmor = Boolean.parseBoolean(p.getProperty("hud.armor", "true"));
        showDirection = Boolean.parseBoolean(p.getProperty("hud.direction", "false"));
        showSpeed = Boolean.parseBoolean(p.getProperty("hud.speed", "false"));
        showDurability = Boolean.parseBoolean(p.getProperty("hud.durability", "false"));
        showItemCount = Boolean.parseBoolean(p.getProperty("hud.itemCount", "false"));
        showCrosshair = Boolean.parseBoolean(p.getProperty("hud.crosshair", "false"));
        fpsLabel = Boolean.parseBoolean(p.getProperty("settings.fpsLabel", "true"));
        coordinateDecimals = Boolean.parseBoolean(p.getProperty("settings.coordinateDecimals", "true"));
        pingUnit = Boolean.parseBoolean(p.getProperty("settings.pingUnit", "true"));
        clock24Hour = Boolean.parseBoolean(p.getProperty("settings.clock24Hour", "true"));
        keystrokesJump = Boolean.parseBoolean(p.getProperty("settings.keystrokesJump", "true"));
        cpsLabel = Boolean.parseBoolean(p.getProperty("settings.cpsLabel", "true"));
        keystrokesX = Integer.parseInt(p.getProperty("hud.keystrokesX", "-1"));
        keystrokesY = Integer.parseInt(p.getProperty("hud.keystrokesY", "18"));
        fpsX = Integer.parseInt(p.getProperty("hud.fpsX", "-1")); fpsY = Integer.parseInt(p.getProperty("hud.fpsY", "-1"));
        cpsX = Integer.parseInt(p.getProperty("hud.cpsX", "-1")); cpsY = Integer.parseInt(p.getProperty("hud.cpsY", "-1"));
        coordinatesX = Integer.parseInt(p.getProperty("hud.coordinatesX", "-1")); coordinatesY = Integer.parseInt(p.getProperty("hud.coordinatesY", "-1"));
        pingX = Integer.parseInt(p.getProperty("hud.pingX", "-1")); pingY = Integer.parseInt(p.getProperty("hud.pingY", "-1"));
        clockX = Integer.parseInt(p.getProperty("hud.clockX", "-1")); clockY = Integer.parseInt(p.getProperty("hud.clockY", "-1"));
        brandX = Integer.parseInt(p.getProperty("hud.brandX", "-1")); brandY = Integer.parseInt(p.getProperty("hud.brandY", "-1"));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud.fps", Boolean.toString(showFps));
        p.setProperty("hud.coordinates", Boolean.toString(showCoordinates));
        p.setProperty("hud.cps", Boolean.toString(showCps));
        p.setProperty("hud.ping", Boolean.toString(showPing));
        p.setProperty("hud.clock", Boolean.toString(showClock));
        p.setProperty("hud.keystrokes", Boolean.toString(showKeystrokes));
        p.setProperty("hud.armor", Boolean.toString(showArmor));
        p.setProperty("hud.direction", Boolean.toString(showDirection));
        p.setProperty("hud.speed", Boolean.toString(showSpeed));
        p.setProperty("hud.durability", Boolean.toString(showDurability));
        p.setProperty("hud.itemCount", Boolean.toString(showItemCount));
        p.setProperty("hud.crosshair", Boolean.toString(showCrosshair));
        p.setProperty("settings.fpsLabel", Boolean.toString(fpsLabel));
        p.setProperty("settings.coordinateDecimals", Boolean.toString(coordinateDecimals));
        p.setProperty("settings.pingUnit", Boolean.toString(pingUnit));
        p.setProperty("settings.clock24Hour", Boolean.toString(clock24Hour));
        p.setProperty("settings.keystrokesJump", Boolean.toString(keystrokesJump));
        p.setProperty("settings.cpsLabel", Boolean.toString(cpsLabel));
        p.setProperty("hud.keystrokesX", Integer.toString(keystrokesX));
        p.setProperty("hud.keystrokesY", Integer.toString(keystrokesY));
        p.setProperty("hud.fpsX", Integer.toString(fpsX)); p.setProperty("hud.fpsY", Integer.toString(fpsY));
        p.setProperty("hud.cpsX", Integer.toString(cpsX)); p.setProperty("hud.cpsY", Integer.toString(cpsY));
        p.setProperty("hud.coordinatesX", Integer.toString(coordinatesX)); p.setProperty("hud.coordinatesY", Integer.toString(coordinatesY));
        p.setProperty("hud.pingX", Integer.toString(pingX)); p.setProperty("hud.pingY", Integer.toString(pingY));
        p.setProperty("hud.clockX", Integer.toString(clockX)); p.setProperty("hud.clockY", Integer.toString(clockY));
        p.setProperty("hud.brandX", Integer.toString(brandX)); p.setProperty("hud.brandY", Integer.toString(brandY));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "Andosik Client settings");
            }
        } catch (IOException ignored) {
        }
    }
}