package com.mixaold.burmalda.menu;

import com.mixaold.burmalda.util.BurmaldaPlatform;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

public final class MenuWhitelist {
    private MenuWhitelist() {}

    private static final Set<String> NAMES = new LinkedHashSet<>();
    private static boolean loaded = false;

    private static Path file() {
        return BurmaldaPlatform.configDir().resolve("burmalda_menu_whitelist.txt");
    }

    private static synchronized void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        try {
            Path f = file();
            if (Files.exists(f)) {
                for (String line : Files.readAllLines(f, StandardCharsets.UTF_8)) {
                    String n = line.trim();
                    if (!n.isEmpty()) NAMES.add(n);
                }
            }
        } catch (IOException ignored) {}
    }

    public static synchronized boolean contains(String name) {
        ensureLoaded();
        return NAMES.contains(name);
    }

    public static synchronized boolean toggle(String name) {
        ensureLoaded();
        boolean now;
        if (NAMES.contains(name)) { NAMES.remove(name); now = false; }
        else { NAMES.add(name); now = true; }
        save();
        return now;
    }

    public static synchronized String csv() {
        ensureLoaded();
        return String.join(",", NAMES);
    }

    private static void save() {
        try {
            Path f = file();
            Files.createDirectories(f.getParent());
            Files.write(f, NAMES, StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }
}
