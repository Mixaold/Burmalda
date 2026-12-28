package com.mixaold.burmalda;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.Commands;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;
import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

import java.util.*;

@Mod("burmalda")
public class BurmaldaMod116 {
    private static boolean awaitingConfirm = false;
    private static final Set<String> GUIDE_READY = new HashSet<>();

    public BurmaldaMod116() {
        DebuffManager116.init();
        BurmaldaNetwork116.register();
        BurmaldaNetwork116.setServerHandler(BurmaldaMod116::handleC2S);
        wireEvents();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BurmaldaClient116.init();
        }
    }

    public static void broadcast(MinecraftServer server, ITextComponent comp) {
        if (server != null) server.getPlayerList().broadcastMessage(comp, ChatType.SYSTEM, Util.NIL_UUID);
    }

    private static void handleC2S(ServerPlayerEntity p, BurmaldaNetwork116.C2SPacket pkt) {
        MinecraftServer s = p.getServer();
        if (s == null) return;
        switch (pkt.op) {
            case BurmaldaNetwork116.C2S_CASINO_SPIN: Debuffs116.KolesoUdachi.onSpin(p); break;
            case BurmaldaNetwork116.C2S_GUIDE_READY:
                GUIDE_READY.add(p.getName().getString());
                String csv = String.join(",", GUIDE_READY);
                for (ServerPlayerEntity o : s.getPlayerList().getPlayers()) BurmaldaNetwork116.sendReadyUpdate(o, csv);
                if (GUIDE_READY.size() >= s.getPlayerList().getPlayers().size()) {
                    for (ServerPlayerEntity o : s.getPlayerList().getPlayers()) BurmaldaNetwork116.sendStartCountdown(o);
                    GUIDE_READY.clear();
                    DebuffManager116.startMod(s, p.getName().getString());
                }
                break;
            case BurmaldaNetwork116.C2S_GUIDE_CANCEL:
                GUIDE_READY.clear();
                for (ServerPlayerEntity o : s.getPlayerList().getPlayers()) BurmaldaNetwork116.sendGuideCancelled(o);
                break;
            case BurmaldaNetwork116.C2S_MENU_ACTION:
                if ("next".equals(pkt.a)) DebuffManager116.nextCycle(s);
                else if ("reset".equals(pkt.a)) DebuffManager116.resetAll(s);
                break;
            case BurmaldaNetwork116.C2S_MENU_TRIGGER:
                DebuffManager116.triggerById(s, p, pkt.a);
                break;
            default: break;
        }
    }

    private static void wireEvents() {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> {
            if (e.phase != TickEvent.Phase.END) return;
            MinecraftServer s = ServerLifecycleHooks.getCurrentServer();
            if (s != null) DebuffManager116.onServerTick(s);
        });
        MinecraftForge.EVENT_BUS.addListener((FMLServerStoppingEvent e) -> {
            DebuffManager116.active = false; DebuffManager116.ACTIVE_SOLO.clear(); DebuffManager116.activeGroup = null;
            awaitingConfirm = false; GUIDE_READY.clear();
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getPlayer() instanceof ServerPlayerEntity) DebuffManager116.syncOnJoin((ServerPlayerEntity) e.getPlayer());
        });
        MinecraftForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            if (e.getPlayer() instanceof ServerPlayerEntity) {
                ServerPlayerEntity sp = (ServerPlayerEntity) e.getPlayer();
                Debuff116 d = DebuffManager116.ACTIVE_SOLO.get(sp.getUUID());
                if (d != null) d.onBlockBreak(sp, e.getPos(), e.getState());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((LivingHurtEvent e) -> {
            if (e.getEntityLiving() instanceof ServerPlayerEntity) {
                ServerPlayerEntity sp = (ServerPlayerEntity) e.getEntityLiving();
                Debuff116 d = DebuffManager116.ACTIVE_SOLO.get(sp.getUUID());
                if (d != null) {
                    d.onDamageTaken(sp, e.getAmount());
                    if ("tryapichnaya_kukla".equals(d.id)) {
                        Entity atk = e.getSource().getEntity();
                        double dx = atk != null ? (sp.getX() - atk.getX()) : (Math.random() - 0.5);
                        double dz = atk != null ? (sp.getZ() - atk.getZ()) : (Math.random() - 0.5);
                        double len = Math.max(0.1, Math.hypot(dx, dz));
                        Debuffs116.pushVel(sp, dx / len * 1.6, 0.75, dz / len * 1.6);
                    }
                }
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ServerChatEvent e) -> {
            ServerPlayerEntity sp = e.getPlayer();
            MinecraftServer s = sp.getServer();
            if (s == null) return;
            String raw = e.getMessage(), norm = raw.trim().toLowerCase(Locale.ROOT);
            if (!DebuffManager116.active) {
                if (norm.equals("start") || norm.equals("\u043f\u043e\u0448\u043b\u0430 \u0432\u043e\u0437\u043d\u044f")) {
                    awaitingConfirm = true;
                    broadcast(s, new StringTextComponent("\u00a76[Burmalda] \u00a7fType \u00a7e'burmalda'\u00a7f to confirm activation!"));
                } else if (awaitingConfirm && (norm.equals("burmalda") || norm.equals("\u0431\u0443\u0440\u043c\u0430\u043b\u0434\u0430"))) {
                    awaitingConfirm = false; GUIDE_READY.clear();
                    List<ServerPlayerEntity> ps = s.getPlayerList().getPlayers();
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < ps.size(); i++) { if (i > 0) sb.append(','); sb.append(ps.get(i).getName().getString()); }
                    for (ServerPlayerEntity o : ps) BurmaldaNetwork116.sendGuideOpen(o, ps.size() == 1, sb.toString());
                }
            } else {
                Debuff116 d = DebuffManager116.ACTIVE_SOLO.get(sp.getUUID());
                if (d != null) d.onChat(sp, raw, s);
                if (DebuffManager116.activeGroup != null) DebuffManager116.activeGroup.onChat(sp, raw, s);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> {
            e.getDispatcher().register(Commands.literal("burmalda")
                    .then(Commands.literal("list").executes(ctx -> {
                        ctx.getSource().sendSuccess(new StringTextComponent("\u00a7eSolo (" + DebuffManager116.allSolo().size() + "), Group (" + DebuffManager116.allGroup().size() + ")"), false);
                        return 1;
                    }))
                    .then(Commands.literal("start").executes(ctx -> { DebuffManager116.startMod(ctx.getSource().getServer(), ctx.getSource().getTextName()); return 1; }))
                    .then(Commands.literal("next").executes(ctx -> { DebuffManager116.nextCycle(ctx.getSource().getServer()); return 1; }))
                    .then(Commands.literal("reset").executes(ctx -> { DebuffManager116.resetAll(ctx.getSource().getServer()); return 1; }))
                    .then(Commands.literal("menu").executes(ctx -> { BurmaldaNetwork116.sendOpenMenu(ctx.getSource().getPlayerOrException(), true, ""); return 1; }))
                    .then(Commands.literal("trigger").then(Commands.argument("id", StringArgumentType.word()).executes(ctx -> {
                        DebuffManager116.triggerById(ctx.getSource().getServer(), ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "id"));
                        return 1;
                    }))));
        });
    }
}
