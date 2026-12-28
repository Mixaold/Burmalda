package com.mixaold.burmalda;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

import java.util.*;

public final class DebuffManager112 {
    public static final int CYCLE_TICKS = 3600; // 3 minutes

    private static final List<Debuff112> SOLO = new ArrayList<>();
    private static final List<Debuff112> GROUP = new ArrayList<>();
    private static final Map<String, Debuff112> SOLO_BY_ID = new HashMap<>();
    private static final Map<String, Debuff112> GROUP_BY_ID = new HashMap<>();
    private static final Random R = new Random();

    public static boolean active = false;
    public static int ticksInCycle = 0;
    public static int cycleCount = 0;
    public static final Map<UUID, Debuff112> ACTIVE_SOLO = new HashMap<>();
    public static Debuff112 activeGroup = null;
    private static int soloTicks = 0;
    private static int groupTicks = 0;

    public static void init() {
        SOLO.clear(); GROUP.clear(); SOLO_BY_ID.clear(); GROUP_BY_ID.clear();
        SoloDebuffs112.registerAll(SOLO);
        GroupDebuffs112.registerAll(GROUP);
        for (Debuff112 d : SOLO) SOLO_BY_ID.put(d.id, d);
        for (Debuff112 d : GROUP) GROUP_BY_ID.put(d.id, d);
    }

    public static List<Debuff112> allSolo() { return SOLO; }
    public static List<Debuff112> allGroup() { return GROUP; }
    public static Debuff112 getSoloById(String id) { return SOLO_BY_ID.get(id); }
    public static Debuff112 getGroupById(String id) { return GROUP_BY_ID.get(id); }
    public static Debuff112 randomSolo() { return SOLO.get(R.nextInt(SOLO.size())); }
    public static Debuff112 randomGroup() { return GROUP.get(R.nextInt(GROUP.size())); }

    public static void startMod(MinecraftServer server, String activator) {
        active = true;
        ticksInCycle = 0;
        cycleCount = 0;
        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            BurmaldaNetwork112.sendTo(p, new BurmaldaNetwork112.S2CPacket(
                    BurmaldaNetwork112.S2C_MOD_ACTIVATED, activator, "", "", "", 0, 0, false));
        }
        nextCycle(server);
    }

    public static void resetAll(MinecraftServer server) {
        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            Debuff112 d = ACTIVE_SOLO.remove(p.getUniqueID());
            if (d != null) d.onEnd(p);
            BurmaldaNetwork112.sendDebuffCleared(p);
            BurmaldaNetwork112.sendGroupDebuffEnded(p);
            BurmaldaNetwork112.sendTimerSync(p, 0);
        }
        ACTIVE_SOLO.clear();
        if (activeGroup != null) {
            activeGroup.onGroupEnd(server);
            activeGroup = null;
        }
        active = false;
        ticksInCycle = 0;
        soloTicks = 0;
        groupTicks = 0;
    }

    public static void nextCycle(MinecraftServer server) {
        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            Debuff112 old = ACTIVE_SOLO.remove(p.getUniqueID());
            if (old != null) old.onEnd(p);
        }
        if (activeGroup != null) {
            activeGroup.onGroupEnd(server);
            activeGroup = null;
            for (EntityPlayerMP p : server.getPlayerList().getPlayers()) BurmaldaNetwork112.sendGroupDebuffEnded(p);
        }
        cycleCount++;
        ticksInCycle = 0;
        soloTicks = 0;
        groupTicks = 0;

        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            Debuff112 d = randomSolo();
            assignSolo(p, d);
        }
        if (cycleCount % 2 == 0) {
            forceGroup(server, randomGroup());
        }
    }

    public static void assignSolo(EntityPlayerMP p, Debuff112 d) {
        Debuff112 old = ACTIVE_SOLO.remove(p.getUniqueID());
        if (old != null) old.onEnd(p);
        ACTIVE_SOLO.put(p.getUniqueID(), d);
        soloTicks = 0;
        d.onStart(p);
        BurmaldaNetwork112.sendDebuffAssigned(p, d.id, d.name, d.description);
        BurmaldaNetwork112.sendAnnouncement(p, "burmalda.debuff." + d.id + ".name", "burmalda.debuff." + d.id + ".desc", false);
    }

    public static void forceGroup(MinecraftServer server, Debuff112 g) {
        if (activeGroup != null) activeGroup.onGroupEnd(server);
        activeGroup = g;
        groupTicks = 0;
        g.onGroupStart(server);
        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            BurmaldaNetwork112.sendGroupDebuffStart(p, g.id, g.name, g.description);
            BurmaldaNetwork112.sendAnnouncement(p, "burmalda.debuff." + g.id + ".name", "burmalda.debuff." + g.id + ".desc", true);
        }
    }

    public static void triggerById(MinecraftServer server, EntityPlayerMP sender, String id) {
        Debuff112 s = getSoloById(id);
        if (s != null) {
            active = true;
            assignSolo(sender, s);
            sender.sendMessage(new TextComponentString("\u00a7a[Burmalda] Triggered solo debuff: " + s.id));
            return;
        }
        Debuff112 g = getGroupById(id);
        if (g != null) {
            active = true;
            forceGroup(server, g);
            sender.sendMessage(new TextComponentString("\u00a7d[Burmalda] Triggered group debuff: " + g.id));
            return;
        }
        sender.sendMessage(new TextComponentString("\u00a7c[Burmalda] Unknown debuff id: " + id));
    }

    public static void onServerTick(MinecraftServer server) {
        if (!active) return;
        ticksInCycle++;
        soloTicks++;
        if (ticksInCycle % 20 == 0) {
            int rem = Math.max(0, CYCLE_TICKS - ticksInCycle);
            for (EntityPlayerMP p : server.getPlayerList().getPlayers()) BurmaldaNetwork112.sendTimerSync(p, rem);
        }
        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            Debuff112 d = ACTIVE_SOLO.get(p.getUniqueID());
            if (d != null) {
                try { d.onPlayerTick(p, soloTicks); } catch (Throwable ignored) {}
            }
        }
        if (activeGroup != null) {
            groupTicks++;
            try { activeGroup.onGroupTick(server, groupTicks); } catch (Throwable ignored) {}
        }
        if (ticksInCycle >= CYCLE_TICKS) {
            nextCycle(server);
        }
    }

    public static void syncPlayerOnJoin(EntityPlayerMP p) {
        if (!active) return;
        Debuff112 d = ACTIVE_SOLO.get(p.getUniqueID());
        if (d != null) BurmaldaNetwork112.sendDebuffAssigned(p, d.id, d.name, d.description);
        if (activeGroup != null) BurmaldaNetwork112.sendGroupDebuffStart(p, activeGroup.id, activeGroup.name, activeGroup.description);
        BurmaldaNetwork112.sendTimerSync(p, Math.max(0, CYCLE_TICKS - ticksInCycle));
    }
}
