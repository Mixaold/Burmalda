package com.mixaold.burmalda;

import com.mixaold.burmalda.debuff.ClientDebuffState;
import com.mixaold.burmalda.hud.AnnouncementOverlay;
import com.mixaold.burmalda.hud.BurmaldaHud;
import com.mixaold.burmalda.hud.BurmaldaMenuScreen;
import com.mixaold.burmalda.hud.CasinoScreen;
import com.mixaold.burmalda.hud.GuideScreen;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import com.mixaold.burmalda.util.BurmaldaCompat;
import com.mixaold.burmalda.util.BurmaldaRenderCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

//? if fabric {
public class BurmaldaClient implements net.fabricmc.api.ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerCommonClient();
        BurmaldaNetwork.registerClientReceiver();
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(ClientDebuffState::reset));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(BurmaldaClient::onClientTick);
        //? if >=26.4 {
        /*net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
                BurmaldaCompat.id("burmalda", "hud"), ctx -> renderAllHud(ctx));
        *///? } elif >=1.21.6 {
        /*net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
                BurmaldaCompat.id("burmalda", "hud"), (ctx, delta) -> renderAllHud(ctx));
        *///? } else {
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((ctx, delta) -> renderAllHud(ctx));
        //? }
    }
//? } elif forge {
/*public class BurmaldaClient {
    //? if >=1.21.4 {
    public static void initForge(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext ctx) {
        registerCommonClient();
        //? if >=1.21.10 {
        net.minecraftforge.client.event.AddGuiOverlayLayersEvent.BUS.addListener(e ->
                e.getLayeredDraw().add(BurmaldaCompat.id("burmalda", "hud"), (g, delta) -> renderAllHud(g)));
        //? } elif >=1.21.6 {
        net.minecraftforge.client.event.AddGuiOverlayLayersEvent.getBus(ctx.getModBusGroup()).addListener(e ->
                e.getLayeredDraw().add(BurmaldaCompat.id("burmalda", "hud"), (g, delta) -> renderAllHud(g)));
        //? } else {
        ctx.getModEventBus().addListener((net.minecraftforge.client.event.AddGuiOverlayLayersEvent e) ->
                e.getLayeredDraw().add(BurmaldaCompat.id("burmalda", "hud"), (g, delta) -> renderAllHud(g)));
        //? }
        wireForgeClientBus();
    }
    //? } else {
    public static void initForgeLegacy() {
        registerCommonClient();
        net.minecraftforge.eventbus.api.IEventBus modBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        //? if >=1.21 {
        modBus.addListener((net.minecraftforge.client.event.AddGuiOverlayLayersEvent e) ->
                e.getLayeredDraw().add(BurmaldaCompat.id("burmalda", "hud"), (g, delta) -> renderAllHud(g)));
        //? } elif >=1.19.2 {
        modBus.addListener((net.minecraftforge.client.event.RegisterGuiOverlaysEvent e) ->
                e.registerAboveAll("hud", (gui, g, pt, w, h) -> renderAllHud(g)));
        //? } else {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderGameOverlayEvent.Post e) -> {
            if (e.getType() == net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType.ALL) {
                renderAllHud(e.getMatrixStack());
            }
        });
        //? }
        wireForgeClientBus();
    }
    //? }

    private static void wireForgeClientBus() {
        //? if >=1.21.6 {
        net.minecraftforge.event.TickEvent.ClientTickEvent.Post.BUS.addListener(e -> onClientTick(Minecraft.getInstance()));
        net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(e -> ClientDebuffState.reset());
        //? } else {
        //? if >=1.21 {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent.Post e) ->
                onClientTick(Minecraft.getInstance()));
        //? } else {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent e) -> {
            if (e.phase == net.minecraftforge.event.TickEvent.Phase.END) onClientTick(Minecraft.getInstance());
        });
        //? }
        //? if >=1.19.2 {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) ->
                ClientDebuffState.reset());
        //? } else {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggedOutEvent e) ->
                ClientDebuffState.reset());
        //? }
        //? }
    }
*///? } elif neoforge {
/*public class BurmaldaClient {
    public static void initNeoForge(net.neoforged.bus.api.IEventBus modBus) {
        registerCommonClient();
        //? if >=26.4 {
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterHudLayersEvent e) ->
                e.registerAboveAll(BurmaldaCompat.id("burmalda", "hud"), BurmaldaClient::renderAllHud));
        //? } elif >=1.21 {
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterGuiLayersEvent e) ->
                e.registerAboveAll(BurmaldaCompat.id("burmalda", "hud"), (g, delta) -> renderAllHud(g)));
        //? } else {
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterGuiOverlaysEvent e) ->
                e.registerAboveAll("hud", (gui, g, pt, w, h) -> renderAllHud(g)));
        //? }
        //? if >=1.21 {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) ->
                onClientTick(Minecraft.getInstance()));
        //? } else {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TickEvent.ClientTickEvent e) -> {
            if (e.phase == net.neoforged.neoforge.event.TickEvent.Phase.END) onClientTick(Minecraft.getInstance());
        });
        //? }
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) ->
                ClientDebuffState.reset());
    }
*///? }

    private static void onClientTick(Minecraft client) {
        if (ClientDebuffState.hideInventory() && BurmaldaRenderCompat.currentScreen(client) instanceof AbstractContainerScreen) {
            BurmaldaRenderCompat.setScreen(client, null);
        }
    }

    private static void renderAllHud(Object ctx) {
        BurmaldaHud.render(ctx);
        AnnouncementOverlay.render(ctx);
    }

    private static void registerCommonClient() {
        BurmaldaNetwork.setClientHandler(BurmaldaClient::handleS2C);
    }

    private static void handleS2C(BurmaldaNetwork.S2CPacket pkt) {
        Minecraft mc = Minecraft.getInstance();
        switch (pkt.op) {
            case BurmaldaNetwork.S2C_DEBUFF_ASSIGNED:
                ClientDebuffState.setDebuff(pkt.a, pkt.b, pkt.c);
                break;
            case BurmaldaNetwork.S2C_DEBUFF_CLEARED:
                ClientDebuffState.clearDebuff();
                break;
            case BurmaldaNetwork.S2C_GROUP_START:
                ClientDebuffState.setGroupDebuff(pkt.a, pkt.b, pkt.c);
                break;
            case BurmaldaNetwork.S2C_GROUP_ENDED:
                ClientDebuffState.clearGroupDebuff();
                break;
            case BurmaldaNetwork.S2C_GROUP_DONE:
                ClientDebuffState.groupDebuffDone = true;
                break;
            case BurmaldaNetwork.S2C_TIMER_SYNC:
                ClientDebuffState.ticksRemaining = pkt.i1;
                break;
            case BurmaldaNetwork.S2C_MOD_ACTIVATED:
                ClientDebuffState.showAnnouncement("Burmalda", "Activated by player " + pkt.a);
                break;
            case BurmaldaNetwork.S2C_OBSHCHAGA_LINK:
                ClientDebuffState.obshchagaLinkedNames = pkt.a;
                ClientDebuffState.showAnnouncement("\u041e\u0431\u0449\u0430\u0433\u0430", pkt.a);
                break;
            case BurmaldaNetwork.S2C_ANNOUNCEMENT: {
                String title = BurmaldaCompat.tr(pkt.a, pkt.a).getString();
                String body = BurmaldaCompat.tr(pkt.b, pkt.b).getString();
                ClientDebuffState.showAnnouncement(title, body, pkt.flag);
                break;
            }
            case BurmaldaNetwork.S2C_DEBUFF_FAILED:
                ClientDebuffState.soloDebuffFailed = true;
                break;
            case BurmaldaNetwork.S2C_WHEEL_SKIP:
                ClientDebuffState.wheelSkipOverlayActive = true;
                ClientDebuffState.wheelSkipStartMs = System.currentTimeMillis();
                break;
            case BurmaldaNetwork.S2C_CASINO_OPEN:
                BurmaldaRenderCompat.setScreen(mc, new CasinoScreen(pkt.a, pkt.b, pkt.c, pkt.d));
                break;
            case BurmaldaNetwork.S2C_CASINO_RESULT:
                CasinoScreen.onResultReceived(pkt.i1);
                break;
            case BurmaldaNetwork.S2C_CASINO_TIMEOUT:
                CasinoScreen.onTimeout();
                break;
            case BurmaldaNetwork.S2C_GUIDE_OPEN:
                BurmaldaRenderCompat.setScreen(mc, new GuideScreen(pkt.flag, pkt.a));
                break;
            case BurmaldaNetwork.S2C_READY_UPDATE:
                GuideScreen.onReadyUpdate(pkt.a);
                break;
            case BurmaldaNetwork.S2C_START_COUNTDOWN:
                GuideScreen.onStartCountdown();
                break;
            case BurmaldaNetwork.S2C_GUIDE_CANCELLED:
                GuideScreen.onCancelled();
                break;
            case BurmaldaNetwork.S2C_OPEN_MENU:
                BurmaldaRenderCompat.setScreen(mc, new BurmaldaMenuScreen(pkt.flag, pkt.a));
                break;
            case BurmaldaNetwork.S2C_WHITELIST_SYNC:
                BurmaldaMenuScreen.onWhitelistSync(pkt.a);
                break;
            case BurmaldaNetwork.S2C_EVENT_TIMER: {
                String[] parts = pkt.a.split("\\|");
                if (parts.length == 4) {
                    try {
                        String label = BurmaldaCompat.tr(parts[0], parts[0]).getString() + " " + parts[1];
                        ClientDebuffState.setEventTimer(label, Float.parseFloat(parts[2]), Integer.parseInt(parts[3]));
                    } catch (NumberFormatException ignored) {}
                }
                break;
            }
            default:
                break;
        }
    }
}
