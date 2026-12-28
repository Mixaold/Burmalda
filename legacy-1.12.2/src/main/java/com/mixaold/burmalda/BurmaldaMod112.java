package com.mixaold.burmalda;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.*;

@Mod(modid = "burmalda", name = "Burmalda", version = "1.3.0", acceptedMinecraftVersions = "[1.12.2]")
public class BurmaldaMod112 {

    private static boolean awaitingConfirm = false;
    private static final Set<String> GUIDE_READY = new HashSet<>();

    @Mod.EventHandler
    public void onInit(FMLInitializationEvent e) {
        DebuffManager112.init();
        BurmaldaNetwork112.register();
        BurmaldaNetwork112.setServerHandler(BurmaldaMod112::handleC2S);
        MinecraftForge.EVENT_BUS.register(this);
        if (e.getSide() == Side.CLIENT) {
            BurmaldaClient112.init();
        }
    }

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent e) {
        e.registerServerCommand(new BurmaldaCommand112());
    }

    @Mod.EventHandler
    public void onServerStopping(FMLServerStoppingEvent e) {
        DebuffManager112.active = false;
        DebuffManager112.ACTIVE_SOLO.clear();
        DebuffManager112.activeGroup = null;
        awaitingConfirm = false;
        GUIDE_READY.clear();
    }

    public static void broadcast(MinecraftServer server, ITextComponent comp) {
        if (server != null) server.getPlayerList().sendMessage(comp);
    }

    private static void handleC2S(EntityPlayerMP p, BurmaldaNetwork112.C2SPacket pkt) {
        MinecraftServer server = p.getServer();
        switch (pkt.op) {
            case BurmaldaNetwork112.C2S_CASINO_SPIN:
                SoloDebuffs112.KolesoUdachi112.onSpinRequest(p);
                break;
            case BurmaldaNetwork112.C2S_GUIDE_READY:
                GUIDE_READY.add(p.getName());
                String readyCsv = String.join(",", GUIDE_READY);
                for (EntityPlayerMP o : server.getPlayerList().getPlayers()) BurmaldaNetwork112.sendReadyUpdate(o, readyCsv);
                if (GUIDE_READY.size() >= server.getPlayerList().getPlayers().size()) {
                    for (EntityPlayerMP o : server.getPlayerList().getPlayers()) BurmaldaNetwork112.sendStartCountdown(o);
                    GUIDE_READY.clear();
                    DebuffManager112.startMod(server, p.getName());
                }
                break;
            case BurmaldaNetwork112.C2S_GUIDE_CANCEL:
                GUIDE_READY.clear();
                for (EntityPlayerMP o : server.getPlayerList().getPlayers()) BurmaldaNetwork112.sendGuideCancelled(o);
                break;
            case BurmaldaNetwork112.C2S_MENU_ACTION:
                if ("next".equals(pkt.a)) DebuffManager112.nextCycle(server);
                else if ("repeat".equals(pkt.a)) DebuffManager112.nextCycle(server);
                else if ("reset".equals(pkt.a)) DebuffManager112.resetAll(server);
                break;
            case BurmaldaNetwork112.C2S_MENU_TRIGGER:
                DebuffManager112.triggerById(server, p, pkt.a);
                break;
            default:
                break;
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) DebuffManager112.onServerTick(server);
    }

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.player instanceof EntityPlayerMP) {
            DebuffManager112.syncPlayerOnJoin((EntityPlayerMP) e.player);
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent e) {
        if (e.getPlayer() instanceof EntityPlayerMP) {
            EntityPlayerMP sp = (EntityPlayerMP) e.getPlayer();
            Debuff112 d = DebuffManager112.ACTIVE_SOLO.get(sp.getUniqueID());
            if (d != null) d.onBlockBreak(sp, e.getPos(), e.getState());
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent e) {
        if (e.getEntityLiving() instanceof EntityPlayerMP) {
            EntityPlayerMP sp = (EntityPlayerMP) e.getEntityLiving();
            Debuff112 d = DebuffManager112.ACTIVE_SOLO.get(sp.getUniqueID());
            if (d != null) {
                d.onDamageTaken(sp, e.getAmount());
                if ("tryapichnaya_kukla".equals(d.id)) {
                    Entity atk = e.getSource().getTrueSource();
                    double dx = atk != null ? (sp.posX - atk.posX) : (Math.random() - 0.5);
                    double dz = atk != null ? (sp.posZ - atk.posZ) : (Math.random() - 0.5);
                    double len = Math.max(0.1, Math.hypot(dx, dz));
                    SoloDebuffs112.pushVel(sp, dx / len * 1.6, 0.75, dz / len * 1.6);
                }
            }
        }
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent e) {
        EntityPlayerMP sp = e.getPlayer();
        MinecraftServer server = sp.getServer();
        String raw = e.getMessage();
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        if (!DebuffManager112.active) {
            if (norm.equals("start") || norm.equals("\u043f\u043e\u0448\u043b\u0430 \u0432\u043e\u0437\u043d\u044f")) {
                awaitingConfirm = true;
                broadcast(server, new TextComponentString("\u00a76[Burmalda] \u00a7fType \u00a7e'burmalda'\u00a7f to confirm activation!"));
            } else if (awaitingConfirm && (norm.equals("burmalda") || norm.equals("\u0431\u0443\u0440\u043c\u0430\u043b\u0434\u0430"))) {
                awaitingConfirm = false;
                GUIDE_READY.clear();
                List<EntityPlayerMP> ps = server.getPlayerList().getPlayers();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < ps.size(); i++) {
                    if (i > 0) sb.append(',');
                    sb.append(ps.get(i).getName());
                }
                for (EntityPlayerMP o : ps) BurmaldaNetwork112.sendGuideOpen(o, ps.size() == 1, sb.toString());
            }
        } else {
            Debuff112 d = DebuffManager112.ACTIVE_SOLO.get(sp.getUniqueID());
            if (d != null) d.onChat(sp, raw, server);
            if (DebuffManager112.activeGroup != null) DebuffManager112.activeGroup.onChat(sp, raw, server);
        }
    }

    public static final class BurmaldaCommand112 extends CommandBase {
        @Override public String getName() { return "burmalda"; }
        @Override public String getUsage(ICommandSender s) { return "/burmalda <list|trigger <id>|next|reset|menu|start|guide>"; }
        @Override public int getRequiredPermissionLevel() { return 0; }

        @Override
        public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
            if (args.length == 0) {
                sender.sendMessage(new TextComponentString("\u00a76[Burmalda v1.3.0] \u00a77" + getUsage(sender)));
                return;
            }
            EntityPlayerMP sp = sender instanceof EntityPlayerMP ? (EntityPlayerMP) sender : null;
            if (sp == null && !server.getPlayerList().getPlayers().isEmpty()) {
                sp = server.getPlayerList().getPlayers().get(0);
            }
            String sub = args[0].toLowerCase(Locale.ROOT);
            if ("list".equals(sub)) {
                sender.sendMessage(new TextComponentString("\u00a7eSolo (" + DebuffManager112.allSolo().size() + "), Group (" + DebuffManager112.allGroup().size() + ")"));
            } else if ("start".equals(sub)) {
                DebuffManager112.startMod(server, sender.getName());
            } else if ("next".equals(sub)) {
                DebuffManager112.nextCycle(server);
            } else if ("reset".equals(sub)) {
                DebuffManager112.resetAll(server);
                sender.sendMessage(new TextComponentString("\u00a7a[Burmalda] Reset complete."));
            } else if ("menu".equals(sub) && sp != null) {
                BurmaldaNetwork112.sendOpenMenu(sp, true, "");
            } else if ("guide".equals(sub) && sp != null) {
                BurmaldaNetwork112.sendGuideOpen(sp, true, sp.getName());
            } else if ("trigger".equals(sub) && args.length >= 2 && sp != null) {
                DebuffManager112.triggerById(server, sp, args[1]);
            } else {
                sender.sendMessage(new TextComponentString("\u00a7cUsage: " + getUsage(sender)));
            }
        }
    }
}
