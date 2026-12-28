package com.mixaold.burmalda.hud;

import com.mixaold.burmalda.debuff.ClientDebuffState;
import com.mixaold.burmalda.util.BurmaldaCompat;
import com.mixaold.burmalda.util.BurmaldaRenderCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BurmaldaHud {

    private static final int PAD  = 6;
    private static final int RING = 24;
    private static final int GAP  = 6;
    private static final float DESC_SCALE = 0.80f;
    private static final int DESC_LINE_H  = 10;
    private static final int MIN_TEXT_W   = 230;

    private static void drawEventTimer(Object ctx, Minecraft client) {
        if (System.currentTimeMillis() >= ClientDebuffState.eventTimerUntilMs) return;
        Font tr = client.font;
        int sw = BurmaldaRenderCompat.scaledWidth(ctx);
        int sh = BurmaldaRenderCompat.scaledHeight(ctx);
        int bw = 182, bh = 6;
        int x = (sw - bw) / 2;
        int y = sh - 92;

        String label = ClientDebuffState.eventTimerLabel;
        int lw = tr.width(label);
        BurmaldaRenderCompat.drawText(ctx, tr, BurmaldaCompat.lit(label), (sw - lw) / 2, y - 11, 0xFFFFFFFF, true);

        BurmaldaRenderCompat.fill(ctx, x - 1, y - 1, x + bw + 1, y + bh + 1, 0xC0000000);
        BurmaldaRenderCompat.fill(ctx, x, y, x + bw, y + bh, 0xFF202020);
        int fillW = Math.max(0, Math.min(bw, (int) (bw * ClientDebuffState.eventTimerFrac)));
        BurmaldaRenderCompat.fill(ctx, x, y, x + fillW, y + bh, ClientDebuffState.eventTimerColor);
        BurmaldaRenderCompat.drawBorder(ctx, x, y, bw, bh, 0x60FFFFFF);
    }

    private static String lSoloId, lSoloNm, lSoloDe, lGroupId, lGroupNm, lGroupDe;
    private static int lSw = Integer.MIN_VALUE;
    private static String cSoloName = "", cGroupName = "";
    private static List<String> cSoloLines = Collections.emptyList(), cGroupLines = Collections.emptyList();
    private static int cTextColW, cSoloH, cGroupH, cContentW, cContentH;

    private static boolean eq(String a, String b) { return a == null ? b == null : a.equals(b); }

    private static void relayout(Font tr, int sw, boolean hasSolo, boolean hasGroup) {
        String soloId   = ClientDebuffState.activeDebuffId;
        String groupId  = ClientDebuffState.activeGroupDebuffId;
        String rSoloNm  = ClientDebuffState.activeDebuffName;
        String rSoloDe  = ClientDebuffState.activeDebuffDescription;
        String rGroupNm = ClientDebuffState.activeGroupDebuffName;
        String rGroupDe = ClientDebuffState.activeGroupDebuffDescription;

        if (sw == lSw && eq(soloId, lSoloId) && eq(rSoloNm, lSoloNm) && eq(rSoloDe, lSoloDe)
                && eq(groupId, lGroupId) && eq(rGroupNm, lGroupNm) && eq(rGroupDe, lGroupDe)) {
            return;
        }
        lSw = sw; lSoloId = soloId; lSoloNm = rSoloNm; lSoloDe = rSoloDe;
        lGroupId = groupId; lGroupNm = rGroupNm; lGroupDe = rGroupDe;

        int maxTextColW = Math.max(MIN_TEXT_W, (sw - 16) - (PAD + RING + GAP + PAD));
        maxTextColW = Math.min(maxTextColW, 380);

        cSoloName = hasSolo ? BurmaldaCompat.tr("burmalda.debuff." + soloId + ".name", rSoloNm).getString() : "";
        String soloDesc = hasSolo ? BurmaldaCompat.tr("burmalda.debuff." + soloId + ".desc", rSoloDe).getString() : "";
        cGroupName = hasGroup ? "\u26a1 " + BurmaldaCompat.tr("burmalda.debuff." + groupId + ".name", rGroupNm).getString() : "";
        String groupDesc = hasGroup ? BurmaldaCompat.tr("burmalda.debuff." + groupId + ".desc", rGroupDe).getString() : "";

        cSoloLines  = hasSolo  ? wrapText(tr, soloDesc,  maxTextColW) : Collections.emptyList();
        cGroupLines = hasGroup ? wrapText(tr, groupDesc, maxTextColW) : Collections.emptyList();

        int soloW  = hasSolo  ? rawRowTextWidth(tr, cSoloName,  cSoloLines)  : 0;
        int groupW = hasGroup ? rawRowTextWidth(tr, cGroupName, cGroupLines) : 0;
        int textColW = Math.min(Math.max(soloW, groupW), maxTextColW);
        cTextColW = Math.max(textColW, MIN_TEXT_W);

        cContentW = PAD + RING + GAP + cTextColW + PAD + 4;
        cSoloH  = hasSolo  ? rowHeight(cSoloLines)  : 0;
        cGroupH = hasGroup ? rowHeight(cGroupLines) : 0;
        cContentH = cSoloH + cGroupH + (hasSolo && hasGroup ? 1 : 0);
    }

    public static void render(Object context) {
        Minecraft client = Minecraft.getInstance();
        if (BurmaldaRenderCompat.isHudHidden(client)) return;

        drawEventTimer(context, client);

        boolean hasSolo  = ClientDebuffState.activeDebuffId != null;
        boolean hasGroup = ClientDebuffState.activeGroupDebuffId != null;
        if (!hasSolo && !hasGroup) return;

        Font tr = client.font;
        int sw = BurmaldaRenderCompat.scaledWidth(context);

        relayout(tr, sw, hasSolo, hasGroup);
        int textColW = cTextColW;
        int contentW = cContentW;
        int contentH = cContentH;
        int soloH    = cSoloH;

        int panelX = sw - contentW - 8;
        int panelY = 8;

        BurmaldaRenderCompat.fill(context, panelX, panelY, panelX + contentW, panelY + contentH, 0x90000000);
        BurmaldaRenderCompat.drawBorder(context, panelX, panelY, contentW, contentH, 0x40FFFFFF);

        if (hasSolo) {
            boolean failed = ClientDebuffState.soloDebuffFailed;
            int ry = panelY;
            float remaining = ClientDebuffState.totalCycleTicks > 0
                    ? (float) ClientDebuffState.ticksRemaining / ClientDebuffState.totalCycleTicks : 1f;
            float elapsed = 1f - remaining;
            int arcColor = failed ? 0xFF666666
                    : elapsed < 0.5f ? 0xFF00CC44 : elapsed < 0.8f ? 0xFFCCBB00 : 0xFFCC2222;

            int rx = panelX + PAD + RING / 2;
            int ringCy = ry + PAD + RING / 2;
            drawTrack(context, rx, ringCy, RING / 2, RING / 2 - 4, 0xFF707070);
            drawArc(context, rx, ringCy, RING / 2, RING / 2 - 4, -90f, -90f + remaining * 360f, arcColor);

            int tx = panelX + PAD + RING + GAP;
            int nameColor = failed ? 0xFF888888 : 0xFFFFFFFF;
            int descColor = failed ? 0xFF555555 : 0xFFAAAAAA;
            drawRowText(context, tr, tx, ry + PAD + 1, cSoloName, cSoloLines, textColW, nameColor, descColor, failed);
        }

        if (hasGroup) {
            boolean groupDone = ClientDebuffState.groupDebuffDone;
            int ry = panelY + soloH + (hasSolo ? 1 : 0);
            int rx = panelX + PAD + RING / 2;
            int ringCy = ry + PAD + RING / 2;
            drawTrack(context, rx, ringCy, RING / 2, RING / 2 - 4, groupDone ? 0xFF4A4A4A : 0xFF707070);
            float remaining = ClientDebuffState.totalCycleTicks > 0
                    ? (float) ClientDebuffState.ticksRemaining / ClientDebuffState.totalCycleTicks : 1f;
            float elapsed = 1f - remaining;
            int gArc = groupDone ? 0xFF666666
                    : elapsed < 0.5f ? 0xFF00CC44 : elapsed < 0.8f ? 0xFFCCBB00 : 0xFFCC2222;
            drawArc(context, rx, ringCy, RING / 2, RING / 2 - 4, -90f, -90f + remaining * 360f, gArc);

            int tx = panelX + PAD + RING + GAP;
            int groupNameColor = groupDone ? 0xFF888888 : 0xFFFF5555;
            int groupDescColor = groupDone ? 0xFF555555 : 0xFFCC6666;
            drawRowText(context, tr, tx, ry + PAD + 1, cGroupName, cGroupLines, textColW, groupNameColor, groupDescColor, groupDone);
        }

        renderWheelSkipOverlay(context, tr, sw);
        renderObshchagaHotbarIndicator(context, tr);
    }

    private static void renderObshchagaHotbarIndicator(Object context, Font tr) {
        String names = ClientDebuffState.obshchagaLinkedNames;
        if (names == null || names.isEmpty()) return;

        int sw = BurmaldaRenderCompat.scaledWidth(context);
        int sh = BurmaldaRenderCompat.scaledHeight(context);

        String text = "\u26d3 \u0421\u0432\u044f\u0437\u0430\u043d\u044b: " + names;
        int textW = tr.width(text);
        int panelW = textW + 10;
        int panelH = 12;
        int panelX = (sw - panelW) / 2;
        int panelY = sh - 48;

        BurmaldaRenderCompat.fill(context, panelX, panelY, panelX + panelW, panelY + panelH, 0x80000000);
        BurmaldaRenderCompat.drawBorder(context, panelX, panelY, panelW, panelH, 0x40FFFFFF);
        BurmaldaRenderCompat.drawText(context, tr, BurmaldaCompat.lit(text).withStyle(ChatFormatting.YELLOW), panelX + 5, panelY + 2, 0xFFFFFFFF, true);
    }

    private static void renderWheelSkipOverlay(Object context, Font tr, int sw) {
        if (!ClientDebuffState.wheelSkipOverlayActive) return;
        long elapsed = System.currentTimeMillis() - ClientDebuffState.wheelSkipStartMs;
        long DURATION_MS = 6000L;
        long FADE_START  = 4500L;
        if (elapsed >= DURATION_MS) {
            ClientDebuffState.wheelSkipOverlayActive = false;
            return;
        }
        float alpha = elapsed < FADE_START ? 1.0f
                : 1.0f - (float) (elapsed - FADE_START) / (DURATION_MS - FADE_START);

        String skipName = BurmaldaCompat.tr("burmalda.debuff.koleso_udachi.name", "Wheel of Fortune").getString();
        String skipMsg  = "Relax - Luck spared you, this time";

        int nameW = tr.width(BurmaldaCompat.lit(skipName + " ").withStyle(ChatFormatting.BOLD));
        int descW = (int) (tr.width(BurmaldaCompat.lit(skipMsg).withStyle(ChatFormatting.ITALIC)) * DESC_SCALE);
        int textColW = Math.max(Math.max(nameW, descW), MIN_TEXT_W);

        int contentW = PAD + RING + GAP + textColW + PAD + 4;
        int descH    = PAD + Math.max(RING, 9 + DESC_LINE_H) + PAD;
        int panelX   = sw - contentW - 8;
        int panelY   = 8;

        BurmaldaRenderCompat.fill(context, panelX, panelY, panelX + contentW, panelY + descH, withAlpha(0x90000000, alpha));
        BurmaldaRenderCompat.drawBorder(context, panelX, panelY, contentW, descH, withAlpha(0x40FFFFFF, alpha));

        int rx = panelX + PAD + RING / 2;
        int ringCy = panelY + PAD + RING / 2;
        drawArc(context, rx, ringCy, RING / 2, RING / 2 - 4, 0f, 360f, withAlpha(0x50666666, alpha));
        drawArc(context, rx, ringCy, RING / 2, RING / 2 - 4, 0f, 360f, withAlpha(0xFF666666, alpha));

        int tx = panelX + PAD + RING + GAP;
        Component nameText = BurmaldaCompat.lit(skipName + " ").withStyle(ChatFormatting.BOLD, ChatFormatting.STRIKETHROUGH);
        BurmaldaRenderCompat.drawText(context, tr, nameText, tx, panelY + PAD + 1, withAlpha(0xFF888888, alpha), true);

        List<String> msgLines = wrapText(tr, skipMsg, textColW);
        int lineY = panelY + PAD + 1 + 10;
        for (String line : msgLines) {
            BurmaldaRenderCompat.push(context);
            BurmaldaRenderCompat.translate(context, tx, lineY);
            BurmaldaRenderCompat.scale(context, DESC_SCALE, DESC_SCALE);
            BurmaldaRenderCompat.drawText(context, tr, BurmaldaCompat.lit(line).withStyle(ChatFormatting.ITALIC), 0, 0, withAlpha(0xFF555555, alpha), false);
            BurmaldaRenderCompat.pop(context);
            lineY += DESC_LINE_H;
        }
    }

    private static int withAlpha(int argb, float alpha) {
        int a = (int) (((argb >> 24) & 0xFF) * alpha);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    private static List<String> wrapText(Font tr, String text, int maxW) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) return lines;
        int scaledMax = (int) (maxW / DESC_SCALE);
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (tr.width(candidate) <= scaledMax) {
                current = new StringBuilder(candidate);
            } else {
                if (current.length() > 0) lines.add(current.toString());
                current = new StringBuilder(word);
            }
        }
        if (current.length() > 0) lines.add(current.toString());
        return lines;
    }

    private static int rawRowTextWidth(Font tr, String name, List<String> descLines) {
        int nameW = tr.width(BurmaldaCompat.lit(name + " ").withStyle(ChatFormatting.BOLD)) + 1;
        int descW = 0;
        for (String line : descLines) {
            int w = (int) (tr.width(BurmaldaCompat.lit(line).withStyle(ChatFormatting.ITALIC)) * DESC_SCALE);
            if (w > descW) descW = w;
        }
        return Math.max(nameW, descW);
    }

    private static int rowHeight(List<String> descLines) {
        int textH = 9 + Math.max(0, descLines.size()) * DESC_LINE_H;
        return PAD + Math.max(RING, textH) + PAD;
    }

    private static void drawRowText(Object ctx, Font tr, int x, int y, String name, List<String> descLines,
                                    int maxW, int nameColor, int descColor, boolean strikethrough) {
        Component nameText = strikethrough
                ? BurmaldaCompat.lit(name + " ").withStyle(ChatFormatting.BOLD, ChatFormatting.STRIKETHROUGH)
                : BurmaldaCompat.lit(name + " ").withStyle(ChatFormatting.BOLD);
        BurmaldaRenderCompat.drawText(ctx, tr, nameText, x, y, nameColor, true);

        int lineY = y + 10;
        for (String line : descLines) {
            BurmaldaRenderCompat.push(ctx);
            BurmaldaRenderCompat.translate(ctx, x, lineY);
            BurmaldaRenderCompat.scale(ctx, DESC_SCALE, DESC_SCALE);
            BurmaldaRenderCompat.drawText(ctx, tr, BurmaldaCompat.lit(line).withStyle(ChatFormatting.ITALIC), 0, 0, descColor, false);
            BurmaldaRenderCompat.pop(ctx);
            lineY += DESC_LINE_H;
        }
    }

    private static boolean ringInit = false;
    private static int ringOuterR = -1, ringInnerR = -1;
    private static int[] ringDx, ringDy;
    private static float[] ringAng;
    private static int[] trackY, trackX0, trackX1;

    private static void ensureRing(int outerR, int innerR) {
        if (ringInit && outerR == ringOuterR && innerR == ringInnerR) return;
        int oR2 = outerR * outerR;
        int iR2 = innerR * innerR;
        int n = 0;
        for (int dy = -outerR; dy <= outerR; dy++)
            for (int dx = -outerR; dx <= outerR; dx++) {
                int d2 = dx * dx + dy * dy;
                if (d2 < oR2 && d2 >= iR2) n++;
            }
        ringDx = new int[n]; ringDy = new int[n]; ringAng = new float[n];
        int[] ty = new int[n], tx0 = new int[n], tx1 = new int[n];
        int i = 0, runs = 0;
        for (int dy = -outerR; dy <= outerR; dy++) {
            int rs = Integer.MIN_VALUE, re = 0;
            for (int dx = -outerR; dx <= outerR; dx++) {
                int d2 = dx * dx + dy * dy;
                if (d2 < oR2 && d2 >= iR2) {
                    double deg = Math.toDegrees(Math.atan2(dy, dx));
                    ringDx[i] = dx; ringDy[i] = dy;
                    ringAng[i] = (float) ((deg % 360 + 360) % 360);
                    i++;
                    if (rs == Integer.MIN_VALUE) { rs = dx; re = dx + 1; }
                    else if (dx == re) { re = dx + 1; }
                    else { ty[runs] = dy; tx0[runs] = rs; tx1[runs] = re; runs++; rs = dx; re = dx + 1; }
                } else if (rs != Integer.MIN_VALUE) {
                    ty[runs] = dy; tx0[runs] = rs; tx1[runs] = re; runs++; rs = Integer.MIN_VALUE;
                }
            }
            if (rs != Integer.MIN_VALUE) { ty[runs] = dy; tx0[runs] = rs; tx1[runs] = re; runs++; }
        }
        trackY  = Arrays.copyOf(ty, runs);
        trackX0 = Arrays.copyOf(tx0, runs);
        trackX1 = Arrays.copyOf(tx1, runs);
        ringOuterR = outerR; ringInnerR = innerR; ringInit = true;
    }

    private static void drawTrack(Object context, int cx, int cy, int outerR, int innerR, int argb) {
        ensureRing(outerR, innerR);
        for (int r = 0; r < trackY.length; r++) {
            BurmaldaRenderCompat.fill(context, cx + trackX0[r], cy + trackY[r], cx + trackX1[r], cy + trackY[r] + 1, argb);
        }
    }

    private static void drawArc(Object context, int cx, int cy, int outerR, int innerR,
                                float fromDeg, float toDeg, int argb) {
        float span = toDeg - fromDeg;
        if (span <= 0f) return;
        ensureRing(outerR, innerR);
        boolean full = span >= 360f;
        int curDy = Integer.MIN_VALUE;
        int runStart = Integer.MIN_VALUE, runEnd = 0;
        for (int i = 0; i < ringDx.length; i++) {
            int dx = ringDx[i], dy = ringDy[i];
            if (dy != curDy) {
                if (runStart != Integer.MIN_VALUE) {
                    BurmaldaRenderCompat.fill(context, cx + runStart, cy + curDy, cx + runEnd, cy + curDy + 1, argb);
                    runStart = Integer.MIN_VALUE;
                }
                curDy = dy;
            }
            boolean in = full || ((((ringAng[i] - fromDeg) % 360f) + 360f) % 360f) <= span;
            if (in) {
                if (runStart == Integer.MIN_VALUE) { runStart = dx; runEnd = dx + 1; }
                else if (dx == runEnd) { runEnd = dx + 1; }
                else { BurmaldaRenderCompat.fill(context, cx + runStart, cy + curDy, cx + runEnd, cy + curDy + 1, argb); runStart = dx; runEnd = dx + 1; }
            } else if (runStart != Integer.MIN_VALUE) {
                BurmaldaRenderCompat.fill(context, cx + runStart, cy + curDy, cx + runEnd, cy + curDy + 1, argb);
                runStart = Integer.MIN_VALUE;
            }
        }
        if (runStart != Integer.MIN_VALUE) {
            BurmaldaRenderCompat.fill(context, cx + runStart, cy + curDy, cx + runEnd, cy + curDy + 1, argb);
        }
    }
}
