package com.mixaold.burmalda;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;
import java.util.*;

@SideOnly(Side.CLIENT)
public final class BurmaldaScreens112 {

    public static final class BurmaldaMenuScreen112 extends GuiScreen {
        private static BurmaldaMenuScreen112 INSTANCE;
        private final boolean isOwner;
        private final List<String> whitelist = new ArrayList<>();

        public BurmaldaMenuScreen112(boolean isOwner, String wlCsv) {
            this.isOwner = isOwner;
            updateWhitelist(wlCsv);
        }

        public static void onWhitelistSync(String csv) {
            if (INSTANCE != null) INSTANCE.updateWhitelist(csv);
        }

        private void updateWhitelist(String csv) {
            whitelist.clear();
            if (csv != null && !csv.isEmpty()) {
                for (String s : csv.split(",")) if (!s.trim().isEmpty()) whitelist.add(s.trim());
            }
        }

        @Override public boolean doesGuiPauseGame() { return false; }

        @Override
        public void initGui() {
            INSTANCE = this;
            buttonList.clear();
            int cx = width / 2, cy = height / 2;
            buttonList.add(new GuiButton(1, cx - 95, cy - 36, 190, 20, BurmaldaClient112.tr("burmalda.menu.btn.next", "Next Cycle")));
            buttonList.add(new GuiButton(2, cx - 95, cy - 12, 190, 20, BurmaldaClient112.tr("burmalda.menu.btn.repeat", "Repeat Cycle")));
            buttonList.add(new GuiButton(3, cx - 95, cy + 12, 190, 20, BurmaldaClient112.tr("burmalda.menu.btn.reset", "Reset / Stop")));
            buttonList.add(new GuiButton(4, cx - 95, cy + 40, 190, 20, BurmaldaClient112.tr("burmalda.menu.btn.close", "Close")));
        }

        @Override
        public void onGuiClosed() {
            if (INSTANCE == this) INSTANCE = null;
        }

        @Override
        protected void actionPerformed(GuiButton b) throws IOException {
            if (b.id == 1) { BurmaldaNetwork112.sendToServer(new BurmaldaNetwork112.C2SPacket(BurmaldaNetwork112.C2S_MENU_ACTION, "next", "", false)); mc.displayGuiScreen(null); }
            else if (b.id == 2) { BurmaldaNetwork112.sendToServer(new BurmaldaNetwork112.C2SPacket(BurmaldaNetwork112.C2S_MENU_ACTION, "repeat", "", false)); mc.displayGuiScreen(null); }
            else if (b.id == 3) { BurmaldaNetwork112.sendToServer(new BurmaldaNetwork112.C2SPacket(BurmaldaNetwork112.C2S_MENU_ACTION, "reset", "", false)); mc.displayGuiScreen(null); }
            else if (b.id == 4) { mc.displayGuiScreen(null); }
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            int cx = width / 2, cy = height / 2;
            drawRect(0, 0, width, height, 0xAA0A0A10);
            drawRect(cx - 115, cy - 68, cx + 115, cy + 74, 0xEE14141E);
            drawRect(cx - 115, cy - 68, cx + 115, cy - 66, 0xFFFFB830);
            drawCenteredString(fontRenderer, "\u00a76\u00a7lBURMALDA MENU", cx, cy - 56, 0xFFD050);
            super.drawScreen(mouseX, mouseY, partialTicks);
        }
    }

    public static final class CasinoScreen112 extends GuiScreen {
        private static CasinoScreen112 INSTANCE;
        private final String[] labels;
        private final int[] colors = { 0xFF44CC55, 0xFF33BB99, 0xFF44AAFF, 0xFFCC2222, 0xFFCC66FF, 0xFFEE8833, 0xFF991111 };
        private boolean spinning = false;
        private int targetSection = -1;
        private long spinStartMs = 0L;
        private long resultMs = 0L;

        public CasinoScreen112(String g1Id, String g1Name, String g2Id, String g2Name) {
            this.labels = new String[] {
                BurmaldaClient112.tr("burmalda.casino.slot.immunity", "Immunity"),
                BurmaldaClient112.tr("burmalda.casino.slot.amnesty", "Amnesty"),
                "Enchanted Diamond",
                BurmaldaClient112.tr("burmalda.casino.slot.all_die", "Judgement Day"),
                g1Name.isEmpty() ? "Group Event 1" : g1Name,
                g2Name.isEmpty() ? "Group Event 2" : g2Name,
                BurmaldaClient112.tr("burmalda.casino.slot.death", "Death")
            };
        }

        public static void onResult(int sec) {
            if (INSTANCE != null) {
                INSTANCE.spinning = true;
                INSTANCE.targetSection = Math.max(0, Math.min(6, sec));
                INSTANCE.spinStartMs = System.currentTimeMillis();
            }
        }

        public static void onTimeout() {
            onResult(6);
        }

        @Override public boolean doesGuiPauseGame() { return false; }

        @Override
        public void initGui() {
            INSTANCE = this;
            buttonList.clear();
            buttonList.add(new GuiButton(1, width / 2 - 55, height / 2 + 56, 110, 20, BurmaldaClient112.tr("burmalda.casino.btn.play", "Play!")));
        }

        @Override
        public void onGuiClosed() {
            if (INSTANCE == this) INSTANCE = null;
        }

        @Override
        protected void actionPerformed(GuiButton b) throws IOException {
            if (b.id == 1 && !spinning) {
                b.enabled = false;
                BurmaldaNetwork112.sendToServer(new BurmaldaNetwork112.C2SPacket(BurmaldaNetwork112.C2S_CASINO_SPIN, "", "", false));
            }
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            int cx = width / 2, cy = height / 2;
            drawRect(0, 0, width, height, 0xCC09080E);
            drawRect(cx - 125, cy - 75, cx + 125, cy + 86, 0xEE18121E);
            drawRect(cx - 125, cy - 75, cx + 125, cy - 73, 0xFFFFB830);
            drawCenteredString(fontRenderer, "\u00a76\u00a7lWHEEL OF FORTUNE", cx, cy - 64, 0xFFD050);

            int shown = 0;
            if (spinning) {
                long el = System.currentTimeMillis() - spinStartMs;
                if (el < 2800L) {
                    shown = (int) ((el / 85L) % 7);
                } else {
                    shown = targetSection;
                    if (resultMs == 0L) {
                        resultMs = System.currentTimeMillis();
                        if (mc.player != null) mc.player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8f, 1.0f);
                    } else if (System.currentTimeMillis() - resultMs > 1800L) {
                        mc.displayGuiScreen(null);
                        return;
                    }
                }
            }
            for (int i = -1; i <= 1; i++) {
                int idx = Math.floorMod(shown + i, 7);
                int ry = cy - 10 + i * 20;
                int bg = i == 0 ? 0xFF282038 : 0xAA14121A;
                drawRect(cx - 105, ry - 8, cx + 105, ry + 10, bg);
                if (i == 0) drawRect(cx - 105, ry - 8, cx - 101, ry + 10, colors[idx]);
                drawCenteredString(fontRenderer, labels[idx], cx, ry - 3, i == 0 ? colors[idx] : 0x888888);
            }
            super.drawScreen(mouseX, mouseY, partialTicks);
        }
    }

    public static final class GuideScreen112 extends GuiScreen {
        private static GuideScreen112 INSTANCE;
        private static final ResourceLocation TEX1 = new ResourceLocation("burmalda", "textures/gui/1.png");
        private static final ResourceLocation TEX2 = new ResourceLocation("burmalda", "textures/gui/2.png");
        private static final ResourceLocation TEX3 = new ResourceLocation("burmalda", "textures/gui/3.png");
        private int page = 0;
        private final boolean solo;
        private final String playersCsv;
        private String readyCsv = "";
        private long countdownStart = 0L;

        public GuideScreen112(boolean solo, String playersCsv) {
            this.solo = solo;
            this.playersCsv = playersCsv == null ? "" : playersCsv;
        }

        public static void onReadyUpdate(String csv) { if (INSTANCE != null) INSTANCE.readyCsv = csv; }
        public static void onStartCountdown() { if (INSTANCE != null) INSTANCE.countdownStart = System.currentTimeMillis(); }
        public static void onCancelled() { if (INSTANCE != null) Minecraft.getMinecraft().displayGuiScreen(null); }

        @Override public boolean doesGuiPauseGame() { return false; }

        @Override
        public void initGui() {
            INSTANCE = this;
            rebuildButtons();
        }

        private void rebuildButtons() {
            buttonList.clear();
            int cx = width / 2, cy = height / 2;
            if (page < 2) {
                buttonList.add(new GuiButton(1, cx + 10, cy + 78, 120, 20, BurmaldaClient112.tr("burmalda.guide.btn.next", "Next ->")));
                if (page > 0) buttonList.add(new GuiButton(2, cx - 130, cy + 78, 120, 20, BurmaldaClient112.tr("burmalda.guide.btn.back", "<- Back")));
            } else {
                buttonList.add(new GuiButton(3, cx + 10, cy + 78, 120, 20, BurmaldaClient112.tr("burmalda.guide.btn.start", "Start")));
                buttonList.add(new GuiButton(4, cx - 130, cy + 78, 120, 20, BurmaldaClient112.tr("burmalda.guide.btn.cancel", "Cancel")));
            }
        }

        @Override public void onGuiClosed() { if (INSTANCE == this) INSTANCE = null; }

        @Override
        protected void actionPerformed(GuiButton b) throws IOException {
            if (b.id == 1) { page++; rebuildButtons(); }
            else if (b.id == 2) { page--; rebuildButtons(); }
            else if (b.id == 3) { BurmaldaNetwork112.sendToServer(new BurmaldaNetwork112.C2SPacket(BurmaldaNetwork112.C2S_GUIDE_READY, "", "", false)); b.enabled = false; }
            else if (b.id == 4) { BurmaldaNetwork112.sendToServer(new BurmaldaNetwork112.C2SPacket(BurmaldaNetwork112.C2S_GUIDE_CANCEL, "", "", false)); mc.displayGuiScreen(null); }
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            if (countdownStart > 0 && System.currentTimeMillis() - countdownStart > 3500L) {
                mc.displayGuiScreen(null);
                return;
            }
            int cx = width / 2, cy = height / 2;
            drawRect(0, 0, width, height, 0xAA08080E);
            drawRect(cx - 170, cy - 108, cx + 170, cy + 108, 0xEE12121A);
            drawRect(cx - 170, cy - 108, cx + 170, cy - 106, 0xFFFFB830);
            String title = BurmaldaClient112.tr("burmalda.guide.title." + (page + 1), "Burmalda Guide");
            drawCenteredString(fontRenderer, "\u00a76\u00a7l" + title, cx, cy - 96, 0xFFD050);

            if (page == 0 || page == 1) {
                GlStateManager.color(1f, 1f, 1f, 1f);
                mc.getTextureManager().bindTexture(page == 0 ? TEX1 : TEX2);
                Gui.drawModalRectWithCustomSizedTexture(cx - 140, cy - 78, 0, 0, 280, 74, 280, 74);
            }
            String line1 = BurmaldaClient112.tr("burmalda.guide.page." + (page + 1) + ".1", "Every 3 minutes a random debuff strikes!");
            String line2 = BurmaldaClient112.tr("burmalda.guide.page." + (page + 1) + ".2", "Survive the chaos.");
            List<String> lines = fontRenderer.listFormattedStringToWidth(line1 + " " + line2, 300);
            int ly = cy + 6;
            for (String l : lines) {
                drawCenteredString(fontRenderer, l, cx, ly, 0xDDDDDD);
                ly += 11;
            }
            if (countdownStart > 0) {
                int sec = Math.max(1, 4 - (int) ((System.currentTimeMillis() - countdownStart) / 1000L));
                drawCenteredString(fontRenderer, "\u00a7a\u00a7lStarting in " + sec + "...", cx, cy + 56, 0x55FF55);
            } else if (page == 2 && !solo) {
                drawCenteredString(fontRenderer, "\u00a77Ready: " + (readyCsv.isEmpty() ? "-" : readyCsv) + " / " + playersCsv, cx, cy + 56, 0xAAAAAA);
            }
            super.drawScreen(mouseX, mouseY, partialTicks);
        }
    }
}
