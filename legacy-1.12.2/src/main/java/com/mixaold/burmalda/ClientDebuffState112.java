package com.mixaold.burmalda;

public final class ClientDebuffState112 {
    public static String activeDebuffId = null;
    public static String activeDebuffName = "";
    public static String activeDebuffDesc = "";

    public static String activeGroupDebuffId = null;
    public static String activeGroupDebuffName = "";
    public static String activeGroupDebuffDesc = "";
    public static boolean groupDebuffDone = false;
    public static boolean soloDebuffFailed = false;

    public static int ticksRemaining = 0;

    public static String announceTitle = "";
    public static String announceBody = "";
    public static boolean announceGroup = false;
    public static long announceStartMs = 0L;

    public static boolean wheelSkipActive = false;
    public static long wheelSkipStartMs = 0L;

    public static String eventTimerLabel = "";
    public static float eventTimerProgress = 0f;
    public static int eventTimerColor = 0xFFFFAA00;
    public static long eventTimerExpiresMs = 0L;

    public static void setDebuff(String id, String name, String desc) {
        activeDebuffId = (id == null || id.isEmpty()) ? null : id;
        activeDebuffName = name == null ? "" : name;
        activeDebuffDesc = desc == null ? "" : desc;
        soloDebuffFailed = false;
    }

    public static void clearDebuff() {
        activeDebuffId = null;
        activeDebuffName = "";
        activeDebuffDesc = "";
        soloDebuffFailed = false;
    }

    public static void setGroupDebuff(String id, String name, String desc) {
        activeGroupDebuffId = (id == null || id.isEmpty()) ? null : id;
        activeGroupDebuffName = name == null ? "" : name;
        activeGroupDebuffDesc = desc == null ? "" : desc;
        groupDebuffDone = false;
    }

    public static void clearGroupDebuff() {
        activeGroupDebuffId = null;
        activeGroupDebuffName = "";
        activeGroupDebuffDesc = "";
        groupDebuffDone = false;
    }

    public static void showAnnouncement(String title, String body, boolean group) {
        announceTitle = title == null ? "" : title;
        announceBody = body == null ? "" : body;
        announceGroup = group;
        announceStartMs = System.currentTimeMillis();
    }

    public static void setEventTimer(String label, float progress, int color) {
        eventTimerLabel = label == null ? "" : label;
        eventTimerProgress = Math.max(0f, Math.min(1f, progress));
        eventTimerColor = color;
        eventTimerExpiresMs = System.currentTimeMillis() + 3000L;
    }

    public static void reset() {
        clearDebuff();
        clearGroupDebuff();
        ticksRemaining = 0;
        announceStartMs = 0L;
        wheelSkipActive = false;
        eventTimerExpiresMs = 0L;
    }

    public static boolean isInvertedMovement() {
        return "zerkalnyy_mir".equals(activeDebuffId) || "inversiya_khoda".equals(activeGroupDebuffId);
    }

    public static boolean isSwapClicks() {
        return "chuzhie_ruki".equals(activeDebuffId);
    }

    public static boolean hideHotbar() {
        return "slepoe_doverie".equals(activeDebuffId);
    }

    public static boolean hideHealth() {
        return "obratnaya_zhizn".equals(activeDebuffId) || "kot_shrodingera".equals(activeDebuffId);
    }

    public static boolean hideInventory() {
        return "kvantovy_ryukzak".equals(activeDebuffId);
    }

    public static boolean disableJump() {
        return "net".equals(activeDebuffId);
    }
}
