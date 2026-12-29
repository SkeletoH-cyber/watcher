package dev.watcher;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public static int provokeDay = 2, huntDay = 4, attackDay = 6, leashRadius = 180;
    public static float damage = 8f;
    public static boolean screenEffects = true;

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("watcher.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file)) { p.load(r); }
                provokeDay = Integer.parseInt(p.getProperty("provokeDay", "2").trim());
                huntDay = Integer.parseInt(p.getProperty("huntDay", "4").trim());
                attackDay = Integer.parseInt(p.getProperty("attackDay", "6").trim());
                leashRadius = Integer.parseInt(p.getProperty("leashRadius", "180").trim());
                damage = Float.parseFloat(p.getProperty("damage", "8").trim());
                screenEffects = Boolean.parseBoolean(p.getProperty("screenEffects", "true").trim());
            } else {
                p.setProperty("provokeDay", "2");
                p.setProperty("huntDay", "4");
                p.setProperty("attackDay", "6");
                p.setProperty("leashRadius", "180");
                p.setProperty("damage", "8");
                p.setProperty("screenEffects", "true");
                try (Writer w = Files.newBufferedWriter(file)) { p.store(w, "leashRadius=0 disables the forest boundary"); }
            }
        } catch (Exception e) {
            System.err.println("[watcher] config error: " + e.getMessage());
        }
    }
}
