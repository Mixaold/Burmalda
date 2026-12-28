package com.mixaold.burmalda;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.List;

public final class BurmaldaClient116 {

    public static void init() {
        BurmaldaNetwork116.setClientHandler(BurmaldaClient116::handleS2C);
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggedOutEvent e) -> ClientDebuffState116.reset());
        MinecraftForge.EVENT_BUS.addListener((GuiOpenEvent e) -> {
            if (ClientDebuffState116.hideInventory() && e.getGui() instanceof ContainerScreen) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((InputUpdateEvent e) -> {
            if (ClientDebuffState116.isInvertedMovement()) {
                e.getMovementInput().forwardImpulse = -e.getMovementInput().forwardImpulse;
                e.getMovementInput().leftImpulse = -e.getMovementInput().leftImpulse;
            }
            if (ClientDebuffState116.disableJump()) e.getMovementInput().jumping = false;
        });
        MinecraftForge.EVENT_BUS.addListener((RenderGameOverlayEvent.Pre e) -> {
            if (ClientDebuffState116.hideHotbar() && e.getType() == RenderGameOverlayEvent.ElementType.HOTBAR) e.setCanceled(true);
            if (ClientDebuffState116.hideHealth() && e.getType() == RenderGameOverlayEvent.ElementType.HEALTH) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((RenderGameOverlayEvent.Post e) -> {
            if (e.getType() == RenderGameOverlayEvent.ElementType.ALL) renderAll(e.getMatrixStack());
        });
    }

    private static void handleS2C(BurmaldaNetwork116.S2CPacket pkt) {
        Minecraft mc = Minecraft.getInstance();
        switch (pkt.op) {
            case BurmaldaNetwork116.S2C_DEBUFF_ASSIGNED: ClientDebuffState116.setDebuff(pkt.a, pkt.b, pkt.c); break;
            case BurmaldaNetwork116.S2C_DEBUFF_CLEARED: ClientDebuffState116.clearDebuff(); break;
            case BurmaldaNetwork116.S2C_GROUP_START: ClientDebuffState116.setGroupDebuff(pkt.a, pkt.b, pkt.c); break;
            case BurmaldaNetwork116.S2C_GROUP_ENDED: ClientDebuffState116.clearGroupDebuff(); break;
            case BurmaldaNetwork116.S2C_GROUP_DONE: ClientDebuffState116.groupDebuffDone = true; break;
            case BurmaldaNetwork116.S2C_TIMER_SYNC: ClientDebuffState116.ticksRemaining = pkt.i1; break;
            case BurmaldaNetwork116.S2C_MOD_ACTIVATED: ClientDebuffState116.showAnnouncement("Burmalda", "Activated by " + pkt.a, true); break;
            case BurmaldaNetwork116.S2C_ANNOUNCEMENT: ClientDebuffState116.showAnnouncement(tr(pkt.a, pkt.a), tr(pkt.b, pkt.b), pkt.flag); break;
            case BurmaldaNetwork116.S2C_DEBUFF_FAILED: ClientDebuffState116.soloDebuffFailed = true; break;
            case BurmaldaNetwork116.S2C_CASINO_OPEN: mc.setScreen(new CasinoScreen116(pkt.a, pkt.b, pkt.c, pkt.d)); break;
            case BurmaldaNetwork116.S2C_CASINO_RESULT: CasinoScreen116.onResult(pkt.i1); break;
            case BurmaldaNetwork116.S2C_GUIDE_OPEN: mc.setScreen(new GuideScreen116(pkt.flag, pkt.a)); break;
            case BurmaldaNetwork116.S2C_READY_UPDATE: GuideScreen116.onReadyUpdate(pkt.a); break;
            case BurmaldaNetwork116.S2C_START_COUNTDOWN: GuideScreen116.onStartCountdown(); break;
            case BurmaldaNetwork116.S2C_GUIDE_CANCELLED: GuideScreen116.onCancelled(); break;
            case BurmaldaNetwork116.S2C_OPEN_MENU: mc.setScreen(new MenuScreen116()); break;
            default: break;
        }
    }

    public static String tr(String key, String fallback) {
        return I18n.exists(key) ? I18n.get(key) : fallback;
    }

    private static void renderAll(MatrixStack ps) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        FontRenderer fr = mc.font;

        boolean hasSolo = ClientDebuffState116.activeDebuffId != null;
        boolean hasGroup = ClientDebuffState116.activeGroupDebuffId != null;
        if (hasSolo || hasGroup) {
            int pad = 6, boxW = Math.min(220, sw / 3), textW = boxW - pad * 2 - 4;
            String sName = hasSolo ? tr("burmalda.debuff." + ClientDebuffState116.activeDebuffId + ".name", ClientDebuffState116.activeDebuffName) : "";
            String sDesc = hasSolo ? tr("burmalda.debuff." + ClientDebuffState116.activeDebuffId + ".desc", ClientDebuffState116.activeDebuffDesc) : "";
            String gName = hasGroup ? tr("burmalda.debuff." + ClientDebuffState116.activeGroupDebuffId + ".name", ClientDebuffState116.activeGroupDebuffName) : "";
            String gDesc = hasGroup ? tr("burmalda.debuff." + ClientDebuffState116.activeGroupDebuffId + ".desc", ClientDebuffState116.activeGroupDebuffDesc) : "";
            List<IReorderingProcessor> sLines = hasSolo ? fr.split(new StringTextComponent(sDesc), textW) : java.util.Collections.emptyList();
            List<IReorderingProcessor> gLines = hasGroup ? fr.split(new StringTextComponent(gDesc), textW) : java.util.Collections.emptyList();
            int h = pad * 2 + 12 + (hasSolo ? 12 + sLines.size() * 10 + 4 : 0) + (hasGroup ? 12 + gLines.size() * 10 + 4 : 0);
            int x = 8, y = 8;
            AbstractGui.fill(ps, x, y, x + boxW, y + h, 0xC8101016);
            AbstractGui.fill(ps, x, y, x + boxW, y + 1, 0xFFFFB830);
            int sec = Math.max(0, ClientDebuffState116.ticksRemaining / 20);
            String tm = String.format("%d:%02d", sec / 60, sec % 60);
            fr.drawShadow(ps, "\u00a76\u00a7lBURMALDA", x + pad, y + 4, 0xFFFFD050);
            fr.drawShadow(ps, "\u00a77" + tm, x + boxW - pad - fr.width(tm), y + 4, 0xCCCCCC);
            int cy = y + 18;
            if (hasSolo) {
                fr.drawShadow(ps, "\u00a7e" + sName, x + pad, cy, 0xFFE060); cy += 11;
                for (IReorderingProcessor l : sLines) { fr.drawShadow(ps, l, x + pad, cy, 0xAAAAAA); cy += 10; }
                cy += 4;
            }
            if (hasGroup) {
                fr.drawShadow(ps, "\u00a7d[ALL] " + gName, x + pad, cy, 0xEE77FF); cy += 11;
                for (IReorderingProcessor l : gLines) { fr.drawShadow(ps, l, x + pad, cy, 0xAAAAAA); cy += 10; }
            }
        }

        if (ClientDebuffState116.announceStartMs > 0) {
            long el = System.currentTimeMillis() - ClientDebuffState116.announceStartMs;
            if (el < 4200L) {
                int col = ClientDebuffState116.announceGroup ? 0xFFFF77FF : 0xFFFFCC44;
                int bw = Math.max(180, Math.max(fr.width(ClientDebuffState116.announceTitle), fr.width(ClientDebuffState116.announceBody)) + 28);
                int bx = (sw - bw) / 2, by = sh / 4;
                AbstractGui.fill(ps, bx, by, bx + bw, by + 38, 0xCC101016);
                AbstractGui.fill(ps, bx, by, bx + bw, by + 2, col);
                fr.drawShadow(ps, ClientDebuffState116.announceTitle, (sw - fr.width(ClientDebuffState116.announceTitle)) / 2f, by + 8, col);
                fr.drawShadow(ps, ClientDebuffState116.announceBody, (sw - fr.width(ClientDebuffState116.announceBody)) / 2f, by + 22, 0xDDDDDD);
            }
        }
    }

    public static final class MenuScreen116 extends Screen {
        MenuScreen116() { super(new StringTextComponent("Burmalda Menu")); }
        @Override public boolean isPauseScreen() { return false; }
        @Override protected void init() {
            int cx = width / 2, cy = height / 2;
            addButton(new Button(cx - 95, cy - 36, 190, 20, new StringTextComponent(tr("burmalda.menu.btn.next", "Next Cycle")), b -> {
                BurmaldaNetwork116.sendToServer(new BurmaldaNetwork116.C2SPacket(BurmaldaNetwork116.C2S_MENU_ACTION, "next", "", false)); onClose();
            }));
            addButton(new Button(cx - 95, cy - 12, 190, 20, new StringTextComponent(tr("burmalda.menu.btn.reset", "Reset / Stop")), b -> {
                BurmaldaNetwork116.sendToServer(new BurmaldaNetwork116.C2SPacket(BurmaldaNetwork116.C2S_MENU_ACTION, "reset", "", false)); onClose();
            }));
            addButton(new Button(cx - 95, cy + 16, 190, 20, new StringTextComponent(tr("burmalda.menu.btn.close", "Close")), b -> onClose()));
        }
        @Override public void render(MatrixStack ps, int mx, int my, float pt) {
            int cx = width / 2, cy = height / 2;
            fill(ps, 0, 0, width, height, 0xAA0A0A10);
            fill(ps, cx - 115, cy - 64, cx + 115, cy + 54, 0xEE14141E);
            fill(ps, cx - 115, cy - 64, cx + 115, cy - 62, 0xFFFFB830);
            drawCenteredString(ps, font, "\u00a76\u00a7lBURMALDA MENU", cx, cy - 52, 0xFFD050);
            super.render(ps, mx, my, pt);
        }
    }

    public static final class CasinoScreen116 extends Screen {
        private static CasinoScreen116 INSTANCE;
        private final String[] labels;
        private boolean spinning = false;
        private int targetSec = -1;
        private long spinStartMs = 0L, resMs = 0L;
        CasinoScreen116(String g1Id, String g1Name, String g2Id, String g2Name) {
            super(new StringTextComponent("Wheel of Fortune"));
            labels = new String[]{ "Skip next debuff", "Skip cycle for all", "Netherite Jackpot", "Everyone dies",
                    g1Name.isEmpty() ? "Group 1" : g1Name, g2Name.isEmpty() ? "Group 2" : g2Name, "Instant death" };
        }
        public static void onResult(int sec) { if (INSTANCE != null) { INSTANCE.spinning = true; INSTANCE.targetSec = Math.max(0, Math.min(6, sec)); INSTANCE.spinStartMs = System.currentTimeMillis(); } }
        @Override public boolean isPauseScreen() { return false; }
        @Override protected void init() {
            INSTANCE = this;
            addButton(new Button(width / 2 - 55, height / 2 + 56, 110, 20, new StringTextComponent(tr("burmalda.casino.btn.play", "Play!")), b -> {
                b.active = false;
                BurmaldaNetwork116.sendToServer(new BurmaldaNetwork116.C2SPacket(BurmaldaNetwork116.C2S_CASINO_SPIN, "", "", false));
            }));
        }
        @Override public void removed() { if (INSTANCE == this) INSTANCE = null; super.removed(); }
        @Override public void render(MatrixStack ps, int mx, int my, float pt) {
            int cx = width / 2, cy = height / 2;
            fill(ps, 0, 0, width, height, 0xCC09080E);
            fill(ps, cx - 125, cy - 75, cx + 125, cy + 86, 0xEE18121E);
            drawCenteredString(ps, font, "\u00a76\u00a7lWHEEL OF FORTUNE", cx, cy - 64, 0xFFD050);
            int shown = 0;
            if (spinning) {
                long el = System.currentTimeMillis() - spinStartMs;
                if (el < 2600L) shown = (int) ((el / 85L) % 7);
                else {
                    shown = targetSec;
                    if (resMs == 0L) resMs = System.currentTimeMillis();
                    else if (System.currentTimeMillis() - resMs > 1800L) { onClose(); return; }
                }
            }
            for (int i = -1; i <= 1; i++) {
                int idx = Math.floorMod(shown + i, 7);
                int ry = cy - 10 + i * 20;
                fill(ps, cx - 105, ry - 8, cx + 105, ry + 10, i == 0 ? 0xFF282038 : 0xAA14121A);
                drawCenteredString(ps, font, labels[idx], cx, ry - 3, i == 0 ? 0xFFFFD050 : 0x888888);
            }
            super.render(ps, mx, my, pt);
        }
    }

    public static final class GuideScreen116 extends Screen {
        private static GuideScreen116 INSTANCE;
        private static final ResourceLocation TEX1 = new ResourceLocation("burmalda", "textures/gui/1.png");
        private static final ResourceLocation TEX2 = new ResourceLocation("burmalda", "textures/gui/2.png");
        private static final ResourceLocation TEX3 = new ResourceLocation("burmalda", "textures/gui/3.png");
        private int page = 0;
        private final boolean solo;
        private final String playersCsv;
        private String readyCsv = "";
        private long countdownStart = 0L;
        GuideScreen116(boolean solo, String playersCsv) {
            super(new StringTextComponent("Burmalda Guide"));
            this.solo = solo; this.playersCsv = playersCsv == null ? "" : playersCsv;
        }
        public static void onReadyUpdate(String csv) { if (INSTANCE != null) INSTANCE.readyCsv = csv; }
        public static void onStartCountdown() { if (INSTANCE != null) INSTANCE.countdownStart = System.currentTimeMillis(); }
        public static void onCancelled() { if (INSTANCE != null) INSTANCE.onClose(); }
        @Override public boolean isPauseScreen() { return false; }
        @Override protected void init() { INSTANCE = this; rebuild(); }
        private void rebuild() {
            buttons.clear(); children.clear();
            int cx = width / 2, cy = height / 2;
            if (page < 2) {
                addButton(new Button(cx + 10, cy + 78, 120, 20, new StringTextComponent("Next ->"), b -> { page++; rebuild(); }));
                if (page > 0) addButton(new Button(cx - 130, cy + 78, 120, 20, new StringTextComponent("<- Back"), b -> { page--; rebuild(); }));
            } else {
                addButton(new Button(cx + 10, cy + 78, 120, 20, new StringTextComponent("Ready!"), b -> {
                    b.active = false; BurmaldaNetwork116.sendToServer(new BurmaldaNetwork116.C2SPacket(BurmaldaNetwork116.C2S_GUIDE_READY, "", "", false));
                }));
                addButton(new Button(cx - 130, cy + 78, 120, 20, new StringTextComponent("Cancel"), b -> {
                    BurmaldaNetwork116.sendToServer(new BurmaldaNetwork116.C2SPacket(BurmaldaNetwork116.C2S_GUIDE_CANCEL, "", "", false)); onClose();
                }));
            }
        }
        @Override public void removed() { if (INSTANCE == this) INSTANCE = null; super.removed(); }
        @Override public void render(MatrixStack ps, int mx, int my, float pt) {
            if (countdownStart > 0 && System.currentTimeMillis() - countdownStart > 3500L) { onClose(); return; }
            int cx = width / 2, cy = height / 2;
            fill(ps, 0, 0, width, height, 0xAA08080E);
            fill(ps, cx - 170, cy - 108, cx + 170, cy + 108, 0xEE12121A);
            fill(ps, cx - 170, cy - 108, cx + 170, cy - 106, 0xFFFFB830);
            drawCenteredString(ps, font, "\u00a76\u00a7l" + tr("burmalda.guide.title." + (page + 1), "Burmalda Guide"), cx, cy - 96, 0xFFD050);
            if (page == 0 || page == 1) {
                minecraft.getTextureManager().bind(page == 0 ? TEX1 : TEX2);
                RenderSystem.color4f(1f, 1f, 1f, 1f);
                AbstractGui.blit(ps, cx - 140, cy - 78, 280, 74, 0f, 0f, 280, 74, 280, 74);
            }
            if (countdownStart > 0) {
                int sec = Math.max(1, 4 - (int) ((System.currentTimeMillis() - countdownStart) / 1000L));
                drawCenteredString(ps, font, "\u00a7a\u00a7lStarting in " + sec + "...", cx, cy + 56, 0x55FF55);
            }
            super.render(ps, mx, my, pt);
        }
    }
}
