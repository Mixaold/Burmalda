package com.mixaold.burmalda;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

@SideOnly(Side.CLIENT)
public final class BurmaldaClient112 {

    public static void init() {
        BurmaldaNetwork112.setClientHandler(BurmaldaClient112::handleS2C);
        MinecraftForge.EVENT_BUS.register(new BurmaldaClient112());
    }

    private static void handleS2C(BurmaldaNetwork112.S2CPacket pkt) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            switch (pkt.op) {
                case BurmaldaNetwork112.S2C_DEBUFF_ASSIGNED:
                    ClientDebuffState112.setDebuff(pkt.a, pkt.b, pkt.c);
                    break;
                case BurmaldaNetwork112.S2C_DEBUFF_CLEARED:
                    ClientDebuffState112.clearDebuff();
                    break;
                case BurmaldaNetwork112.S2C_GROUP_START:
                    ClientDebuffState112.setGroupDebuff(pkt.a, pkt.b, pkt.c);
                    break;
                case BurmaldaNetwork112.S2C_GROUP_ENDED:
                    ClientDebuffState112.clearGroupDebuff();
                    break;
                case BurmaldaNetwork112.S2C_GROUP_DONE:
                    ClientDebuffState112.groupDebuffDone = true;
                    break;
                case BurmaldaNetwork112.S2C_TIMER_SYNC:
                    ClientDebuffState112.ticksRemaining = pkt.i1;
                    break;
                case BurmaldaNetwork112.S2C_MOD_ACTIVATED:
                    ClientDebuffState112.showAnnouncement("Burmalda", "Activated by " + pkt.a, true);
                    break;
                case BurmaldaNetwork112.S2C_OBSHCHAGA_LINK:
                    ClientDebuffState112.showAnnouncement(tr("burmalda.debuff.obshchaga.name", "Dormitory"), pkt.a, false);
                    break;
                case BurmaldaNetwork112.S2C_ANNOUNCEMENT:
                    ClientDebuffState112.showAnnouncement(tr(pkt.a, pkt.a), tr(pkt.b, pkt.b), pkt.flag);
                    break;
                case BurmaldaNetwork112.S2C_DEBUFF_FAILED:
                    ClientDebuffState112.soloDebuffFailed = true;
                    break;
                case BurmaldaNetwork112.S2C_WHEEL_SKIP:
                    ClientDebuffState112.wheelSkipActive = true;
                    ClientDebuffState112.wheelSkipStartMs = System.currentTimeMillis();
                    break;
                case BurmaldaNetwork112.S2C_CASINO_OPEN:
                    mc.displayGuiScreen(new BurmaldaScreens112.CasinoScreen112(pkt.a, pkt.b, pkt.c, pkt.d));
                    break;
                case BurmaldaNetwork112.S2C_CASINO_RESULT:
                    BurmaldaScreens112.CasinoScreen112.onResult(pkt.i1);
                    break;
                case BurmaldaNetwork112.S2C_CASINO_TIMEOUT:
                    BurmaldaScreens112.CasinoScreen112.onTimeout();
                    break;
                case BurmaldaNetwork112.S2C_GUIDE_OPEN:
                    mc.displayGuiScreen(new BurmaldaScreens112.GuideScreen112(pkt.flag, pkt.a));
                    break;
                case BurmaldaNetwork112.S2C_READY_UPDATE:
                    BurmaldaScreens112.GuideScreen112.onReadyUpdate(pkt.a);
                    break;
                case BurmaldaNetwork112.S2C_START_COUNTDOWN:
                    BurmaldaScreens112.GuideScreen112.onStartCountdown();
                    break;
                case BurmaldaNetwork112.S2C_GUIDE_CANCELLED:
                    BurmaldaScreens112.GuideScreen112.onCancelled();
                    break;
                case BurmaldaNetwork112.S2C_OPEN_MENU:
                    mc.displayGuiScreen(new BurmaldaScreens112.BurmaldaMenuScreen112(pkt.flag, pkt.a));
                    break;
                case BurmaldaNetwork112.S2C_WHITELIST_SYNC:
                    BurmaldaScreens112.BurmaldaMenuScreen112.onWhitelistSync(pkt.a);
                    break;
                case BurmaldaNetwork112.S2C_EVENT_TIMER: {
                    String[] parts = pkt.a.split("\\|");
                    if (parts.length == 4) {
                        try {
                            ClientDebuffState112.setEventTimer(tr(parts[0], parts[0]) + " " + parts[1],
                                    Float.parseFloat(parts[2]), Integer.parseInt(parts[3]));
                        } catch (NumberFormatException ignored) {}
                    }
                    break;
                }
                default:
                    break;
            }
        });
    }

    public static String tr(String key, String fallback) {
        if (I18n.hasKey(key)) return I18n.format(key);
        return fallback;
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent e) {
        ClientDebuffState112.reset();
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent e) {
        if (ClientDebuffState112.hideInventory() && e.getGui() instanceof GuiContainer) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onInputUpdate(InputUpdateEvent e) {
        if (ClientDebuffState112.isInvertedMovement()) {
            e.getMovementInput().moveForward = -e.getMovementInput().moveForward;
            e.getMovementInput().moveStrafe = -e.getMovementInput().moveStrafe;
        }
        if (ClientDebuffState112.disableJump()) {
            e.getMovementInput().jump = false;
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || !ClientDebuffState112.isSwapClicks()) return;
        int btn = e.getButton();
        if (btn == 0 || btn == 1) {
            e.setCanceled(true);
            KeyBinding target = (btn == 0) ? mc.gameSettings.keyBindUseItem : mc.gameSettings.keyBindAttack;
            KeyBinding.setKeyBindState(target.getKeyCode(), e.isButtonstate());
            if (e.isButtonstate()) KeyBinding.onTick(target.getKeyCode());
        }
    }

    @SubscribeEvent
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre e) {
        if (ClientDebuffState112.hideHotbar() && e.getType() == RenderGameOverlayEvent.ElementType.HOTBAR) {
            e.setCanceled(true);
        }
        if (ClientDebuffState112.hideHealth() && e.getType() == RenderGameOverlayEvent.ElementType.HEALTH) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderOverlayPost(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.hideGUI) return;
        ScaledResolution sr = e.getResolution();
        int sw = sr.getScaledWidth();
        int sh = sr.getScaledHeight();
        FontRenderer fr = mc.fontRenderer;

        renderHud(fr, sw, sh);
        renderAnnouncement(fr, sw, sh);
    }

    private static void renderHud(FontRenderer fr, int sw, int sh) {
        long now = System.currentTimeMillis();
        // Event timer bar at top center
        if (now < ClientDebuffState112.eventTimerExpiresMs && !ClientDebuffState112.eventTimerLabel.isEmpty()) {
            int bw = 180, bh = 14, bx = (sw - bw) / 2, by = 8;
            Gui.drawRect(bx, by, bx + bw, by + bh, 0xCC121218);
            int fillW = (int) ((bw - 2) * ClientDebuffState112.eventTimerProgress);
            Gui.drawRect(bx + 1, by + 1, bx + 1 + fillW, by + bh - 1, ClientDebuffState112.eventTimerColor);
            int lw = fr.getStringWidth(ClientDebuffState112.eventTimerLabel);
            fr.drawStringWithShadow(ClientDebuffState112.eventTimerLabel, bx + (bw - lw) / 2, by + 3, 0xFFFFFF);
        }

        boolean hasSolo = ClientDebuffState112.activeDebuffId != null;
        boolean hasGroup = ClientDebuffState112.activeGroupDebuffId != null;
        if (!hasSolo && !hasGroup) return;

        int pad = 6;
        int boxW = Math.min(220, sw / 3);
        int textW = boxW - pad * 2 - 4;

        String soloName = hasSolo ? tr("burmalda.debuff." + ClientDebuffState112.activeDebuffId + ".name", ClientDebuffState112.activeDebuffName) : "";
        String soloDesc = hasSolo ? tr("burmalda.debuff." + ClientDebuffState112.activeDebuffId + ".desc", ClientDebuffState112.activeDebuffDesc) : "";
        String grpName = hasGroup ? tr("burmalda.debuff." + ClientDebuffState112.activeGroupDebuffId + ".name", ClientDebuffState112.activeGroupDebuffName) : "";
        String grpDesc = hasGroup ? tr("burmalda.debuff." + ClientDebuffState112.activeGroupDebuffId + ".desc", ClientDebuffState112.activeGroupDebuffDesc) : "";

        List<String> soloLines = hasSolo ? fr.listFormattedStringToWidth(soloDesc, textW) : java.util.Collections.emptyList();
        List<String> grpLines = hasGroup ? fr.listFormattedStringToWidth(grpDesc, textW) : java.util.Collections.emptyList();

        int h = pad * 2 + 12; // header
        if (hasSolo) h += 12 + soloLines.size() * 10 + 4;
        if (hasGroup) h += 12 + grpLines.size() * 10 + 4;

        int x = 8, y = 8;
        Gui.drawRect(x, y, x + boxW, y + h, 0xC8101016);
        Gui.drawRect(x, y, x + boxW, y + 1, 0xFFFFB830);
        Gui.drawRect(x, y + h - 1, x + boxW, y + h, 0x88FFB830);

        int sec = Math.max(0, ClientDebuffState112.ticksRemaining / 20);
        String timer = String.format("%d:%02d", sec / 60, sec % 60);
        fr.drawStringWithShadow("\u00a76\u00a7lBURMALDA", x + pad, y + 4, 0xFFFFD050);
        fr.drawStringWithShadow("\u00a77" + timer, x + boxW - pad - fr.getStringWidth(timer), y + 4, 0xCCCCCC);

        int cy = y + 18;
        if (hasSolo) {
            String pref = ClientDebuffState112.soloDebuffFailed ? "\u00a7m\u00a7c" : "\u00a7e";
            fr.drawStringWithShadow(pref + soloName, x + pad, cy, 0xFFE060);
            cy += 11;
            for (String line : soloLines) {
                fr.drawStringWithShadow("\u00a77" + line, x + pad, cy, 0xAAAAAA);
                cy += 10;
            }
            cy += 4;
        }
        if (hasGroup) {
            String pref = ClientDebuffState112.groupDebuffDone ? "\u00a7m\u00a7a" : "\u00a7d";
            fr.drawStringWithShadow(pref + "[ALL] " + grpName, x + pad, cy, 0xEE77FF);
            cy += 11;
            for (String line : grpLines) {
                fr.drawStringWithShadow("\u00a77" + line, x + pad, cy, 0xAAAAAA);
                cy += 10;
            }
        }
    }

    private static void renderAnnouncement(FontRenderer fr, int sw, int sh) {
        if (ClientDebuffState112.announceStartMs <= 0) return;
        long el = System.currentTimeMillis() - ClientDebuffState112.announceStartMs;
        if (el > 4200L) return;
        float alpha = el < 350 ? (el / 350f) : (el > 3600 ? (4200 - el) / 600f : 1f);
        int a = Math.max(12, Math.min(255, (int) (alpha * 255)));
        int col = ClientDebuffState112.announceGroup ? ((a << 24) | 0xFF77FF) : ((a << 24) | 0xFFCC44);
        int bw = Math.max(180, Math.max(fr.getStringWidth(ClientDebuffState112.announceTitle) * 2,
                fr.getStringWidth(ClientDebuffState112.announceBody)) + 28);
        int bx = (sw - bw) / 2;
        int by = sh / 4;
        Gui.drawRect(bx, by, bx + bw, by + 40, ((int) (a * 0.78f) << 24) | 0x101016);
        Gui.drawRect(bx, by, bx + bw, by + 2, col);
        GlStateManager.pushMatrix();
        GlStateManager.translate(sw / 2.0, by + 8, 0);
        GlStateManager.scale(1.3f, 1.3f, 1f);
        int tw = fr.getStringWidth(ClientDebuffState112.announceTitle);
        fr.drawStringWithShadow(ClientDebuffState112.announceTitle, -tw / 2, 0, col);
        GlStateManager.popMatrix();
        int bw2 = fr.getStringWidth(ClientDebuffState112.announceBody);
        fr.drawStringWithShadow(ClientDebuffState112.announceBody, (sw - bw2) / 2, by + 25, (a << 24) | 0xDDDDDD);
    }
}
