package com.mixaold.burmalda;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.StringTextComponent;

import java.util.*;

public final class DebuffManager116 {
    public static final int CYCLE_TICKS = 3600;
    private static final List<Debuff116> SOLO = new ArrayList<>();
    private static final List<Debuff116> GROUP = new ArrayList<>();
    private static final Map<String, Debuff116> SOLO_BY_ID = new HashMap<>();
    private static final Map<String, Debuff116> GROUP_BY_ID = new HashMap<>();
    private static final Random R = new Random();

    public static boolean active = false;
    public static int ticksInCycle = 0, cycleCount = 0;
    public static final Map<UUID, Debuff116> ACTIVE_SOLO = new HashMap<>();
    public static Debuff116 activeGroup = null;
    private static int soloTicks = 0, groupTicks = 0;

    public static void init() {
        SOLO.clear(); GROUP.clear(); SOLO_BY_ID.clear(); GROUP_BY_ID.clear();
        Debuffs116.registerAll(SOLO, GROUP);
        for (Debuff116 d : SOLO) SOLO_BY_ID.put(d.id, d);
        for (Debuff116 d : GROUP) GROUP_BY_ID.put(d.id, d);
    }

    public static List<Debuff116> allSolo() { return SOLO; }
    public static List<Debuff116> allGroup() { return GROUP; }
    public static Debuff116 getSoloById(String id) { return SOLO_BY_ID.get(id); }
    public static Debuff116 getGroupById(String id) { return GROUP_BY_ID.get(id); }
    public static Debuff116 randomSolo() { return SOLO.get(R.nextInt(SOLO.size())); }
    public static Debuff116 randomGroup() { return GROUP.get(R.nextInt(GROUP.size())); }

    public static void startMod(MinecraftServer server, String activator) {
        active = true; ticksInCycle = 0; cycleCount = 0;
        for (ServerPlayerEntity p : server.getPlayerList().getPlayers())
            BurmaldaNetwork116.sendTo(p, new BurmaldaNetwork116.S2CPacket(BurmaldaNetwork116.S2C_MOD_ACTIVATED, activator, "", "", "", 0, 0, false));
        nextCycle(server);
    }

    public static void resetAll(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            Debuff116 d = ACTIVE_SOLO.remove(p.getUUID());
            if (d != null) d.onEnd(p);
            BurmaldaNetwork116.sendDebuffCleared(p);
            BurmaldaNetwork116.sendGroupDebuffEnded(p);
            BurmaldaNetwork116.sendTimerSync(p, 0);
        }
        ACTIVE_SOLO.clear();
        if (activeGroup != null) { activeGroup.onGroupEnd(server); activeGroup = null; }
        active = false; ticksInCycle = 0; soloTicks = 0; groupTicks = 0;
    }

    public static void nextCycle(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            Debuff116 old = ACTIVE_SOLO.remove(p.getUUID());
            if (old != null) old.onEnd(p);
        }
        if (activeGroup != null) {
            activeGroup.onGroupEnd(server); activeGroup = null;
            for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) BurmaldaNetwork116.sendGroupDebuffEnded(p);
        }
        cycleCount++; ticksInCycle = 0; soloTicks = 0; groupTicks = 0;
        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) assignSolo(p, randomSolo());
        if (cycleCount % 2 == 0) forceGroup(server, randomGroup());
    }

    public static void assignSolo(ServerPlayerEntity p, Debuff116 d) {
        Debuff116 old = ACTIVE_SOLO.remove(p.getUUID());
        if (old != null) old.onEnd(p);
        ACTIVE_SOLO.put(p.getUUID(), d);
        soloTicks = 0;
        d.onStart(p);
        BurmaldaNetwork116.sendDebuffAssigned(p, d.id, d.name, d.description);
        BurmaldaNetwork116.sendAnnouncement(p, "burmalda.debuff." + d.id + ".name", "burmalda.debuff." + d.id + ".desc", false);
    }

    public static void forceGroup(MinecraftServer server, Debuff116 g) {
        if (activeGroup != null) activeGroup.onGroupEnd(server);
        activeGroup = g; groupTicks = 0;
        g.onGroupStart(server);
        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            BurmaldaNetwork116.sendGroupDebuffStart(p, g.id, g.name, g.description);
            BurmaldaNetwork116.sendAnnouncement(p, "burmalda.debuff." + g.id + ".name", "burmalda.debuff." + g.id + ".desc", true);
        }
    }

    public static void triggerById(MinecraftServer server, ServerPlayerEntity sender, String id) {
        Debuff116 s = getSoloById(id);
        if (s != null) { active = true; assignSolo(sender, s); sender.displayClientMessage(new StringTextComponent("\u00a7a[Burmalda] Triggered solo: " + s.id), false); return; }
        Debuff116 g = getGroupById(id);
        if (g != null) { active = true; forceGroup(server, g); sender.displayClientMessage(new StringTextComponent("\u00a7d[Burmalda] Triggered group: " + g.id), false); return; }
        sender.displayClientMessage(new StringTextComponent("\u00a7c[Burmalda] Unknown debuff id: " + id), false);
    }

    public static void onServerTick(MinecraftServer server) {
        if (!active) return;
        ticksInCycle++; soloTicks++;
        if (ticksInCycle % 20 == 0) {
            int rem = Math.max(0, CYCLE_TICKS - ticksInCycle);
            for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) BurmaldaNetwork116.sendTimerSync(p, rem);
        }
        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            Debuff116 d = ACTIVE_SOLO.get(p.getUUID());
            if (d != null) { try { d.onPlayerTick(p, soloTicks); } catch (Throwable ignored) {} }
        }
        if (activeGroup != null) {
            groupTicks++;
            try { activeGroup.onGroupTick(server, groupTicks); } catch (Throwable ignored) {}
        }
        if (ticksInCycle >= CYCLE_TICKS) nextCycle(server);
    }

    public static void syncOnJoin(ServerPlayerEntity p) {
        if (!active) return;
        Debuff116 d = ACTIVE_SOLO.get(p.getUUID());
        if (d != null) BurmaldaNetwork116.sendDebuffAssigned(p, d.id, d.name, d.description);
        if (activeGroup != null) BurmaldaNetwork116.sendGroupDebuffStart(p, activeGroup.id, activeGroup.name, activeGroup.description);
        BurmaldaNetwork116.sendTimerSync(p, Math.max(0, CYCLE_TICKS - ticksInCycle));
    }
}
