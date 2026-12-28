package com.mixaold.burmalda.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvent;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
*///? } elif >=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
*///? } elif >=1.20.1 {
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
//? } else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
*///? }

/**
 * Cross-version GUI rendering shims spanning MC 1.16.5 (PoseStack) through 1.20.1-1.21.11 (GuiGraphics)
 * and 26.1-26.4.1 (GuiGraphicsExtractor).
 */
public final class BurmaldaRenderCompat {
    private BurmaldaRenderCompat() {}

    public static int scaledWidth(Object ctx) {
        //? if >=26.1 {
        /*return ((GuiGraphicsExtractor) ctx).guiWidth();
        *///? } elif >=1.20.1 {
        return ((GuiGraphics) ctx).guiWidth();
        //? } else {
        /*return Minecraft.getInstance().getWindow().getGuiScaledWidth();
        *///? }
    }

    public static int scaledHeight(Object ctx) {
        //? if >=26.1 {
        /*return ((GuiGraphicsExtractor) ctx).guiHeight();
        *///? } elif >=1.20.1 {
        return ((GuiGraphics) ctx).guiHeight();
        //? } else {
        /*return Minecraft.getInstance().getWindow().getGuiScaledHeight();
        *///? }
    }

    public static void fill(Object ctx, int x1, int y1, int x2, int y2, int color) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).fill(x1, y1, x2, y2, color);
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).fill(x1, y1, x2, y2, color);
        //? } else {
        /*GuiComponent.fill((PoseStack) ctx, x1, y1, x2, y2, color);
        *///? }
    }

    public static void drawText(Object ctx, Font font, Component text, int x, int y, int color, boolean shadow) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).text(font, text, x, y, color, shadow);
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).drawString(font, text, x, y, color, shadow);
        //? } else {
        /*PoseStack ps = (PoseStack) ctx;
        if (shadow) font.drawShadow(ps, text, x, y, color);
        else font.draw(ps, text, x, y, color);
        *///? }
    }

    public static void drawText(Object ctx, Font font, String text, int x, int y, int color, boolean shadow) {
        drawText(ctx, font, BurmaldaCompat.lit(text), x, y, color, shadow);
    }

    public static void drawCenteredText(Object ctx, Font font, Component text, int cx, int y, int color) {
        int w = font.width(text);
        drawText(ctx, font, text, cx - w / 2, y, color, true);
    }

    public static void drawCenteredText(Object ctx, Font font, String text, int cx, int y, int color) {
        drawCenteredText(ctx, font, BurmaldaCompat.lit(text), cx, y, color);
    }

    public static void push(Object ctx) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).pose().pushMatrix();
        *///? } elif >=1.21.6 {
        /*((GuiGraphics) ctx).pose().pushMatrix();
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).pose().pushPose();
        //? } else {
        /*((PoseStack) ctx).pushPose();
        *///? }
    }

    public static void pop(Object ctx) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).pose().popMatrix();
        *///? } elif >=1.21.6 {
        /*((GuiGraphics) ctx).pose().popMatrix();
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).pose().popPose();
        //? } else {
        /*((PoseStack) ctx).popPose();
        *///? }
    }

    public static void translate(Object ctx, double x, double y) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).pose().translate((float) x, (float) y);
        *///? } elif >=1.21.6 {
        /*((GuiGraphics) ctx).pose().translate((float) x, (float) y);
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).pose().translate(x, y, 0.0);
        //? } else {
        /*((PoseStack) ctx).translate(x, y, 0.0);
        *///? }
    }

    public static void scale(Object ctx, float sx, float sy) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).pose().scale(sx, sy);
        *///? } elif >=1.21.6 {
        /*((GuiGraphics) ctx).pose().scale(sx, sy);
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).pose().scale(sx, sy, 1f);
        //? } else {
        /*((PoseStack) ctx).scale(sx, sy, 1f);
        *///? }
    }

    public static void rotateZ(Object ctx, float degrees) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).pose().rotate((float) Math.toRadians(degrees));
        *///? } elif >=1.21.6 {
        /*((GuiGraphics) ctx).pose().rotate((float) Math.toRadians(degrees));
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(degrees));
        //? } else {
        /*((PoseStack) ctx).mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(degrees));
        *///? }
    }

    public static void enableScissor(Object ctx, int x1, int y1, int x2, int y2) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).enableScissor(x1, y1, x2, y2);
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).enableScissor(x1, y1, x2, y2);
        //? } else {
        /*double scale = Minecraft.getInstance().getWindow().getGuiScale();
        int fbH = Minecraft.getInstance().getWindow().getHeight();
        int sx = (int) (x1 * scale);
        int sy = (int) (fbH - y2 * scale);
        int sw = Math.max(0, (int) ((x2 - x1) * scale));
        int sh = Math.max(0, (int) ((y2 - y1) * scale));
        RenderSystem.enableScissor(sx, sy, sw, sh);
        *///? }
    }

    public static void disableScissor(Object ctx) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).disableScissor();
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).disableScissor();
        //? } else {
        /*RenderSystem.disableScissor();
        *///? }
    }

    public static SimpleSoundInstance uiSound(SoundEvent sound, float pitch) {
        //? if >=26.4 {
        /*return SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(sound), pitch, 0.25f);
        *///? } else {
        return SimpleSoundInstance.forUI(sound, pitch);
        //? }
    }

    public static boolean isHudHidden(Minecraft mc) {
        //? if >=26.2 {
        /*return false;
        *///? } else {
        return mc.options.hideGui;
        //? }
    }

    public static String profileName(PlayerInfo entry) {
        if (entry == null || entry.getProfile() == null) return null;
        //? if >=1.21.9 {
        /*return entry.getProfile().name();
        *///? } else {
        return entry.getProfile().getName();
        //? }
    }

    public static void drawHead(Object ctx, PlayerInfo entry, int x, int y, int size) {
        if (entry == null) return;
        //? if >=26.1 {
        /*net.minecraft.client.gui.components.PlayerFaceExtractor.extractRenderState(
                (GuiGraphicsExtractor) ctx, entry.getSkin(), x, y, size);
        *///? } elif >=1.20.2 {
        net.minecraft.client.gui.components.PlayerFaceRenderer.draw(
                (GuiGraphics) ctx, entry.getSkin(), x, y, size);
        //? } elif >=1.20.1 {
        /*net.minecraft.client.gui.components.PlayerFaceRenderer.draw(
                (GuiGraphics) ctx, entry.getSkinLocation(), x, y, size);
        *///? } else {
        /*blitTex(ctx, entry.getSkinLocation(), x, y, 8f, 8f, size, size, 8, 8, 64, 64, 0xFFFFFFFF);
        blitTex(ctx, entry.getSkinLocation(), x, y, 40f, 8f, size, size, 8, 8, 64, 64, 0xFFFFFFFF);
        *///? }
    }

    public static void drawBorder(Object ctx, int x, int y, int w, int h, int color) {
        fill(ctx, x, y, x + w, y + 1, color);
        fill(ctx, x, y + h - 1, x + w, y + h, color);
        fill(ctx, x, y, x + 1, y + h, color);
        fill(ctx, x + w - 1, y, x + w, y + h, color);
    }

    //? if >=1.21.11 {
    /*public static void drawGuiTexture(Object ctx, Identifier tex, int x, int y, int w, int h, float alpha) {
    *///? } else {
    public static void drawGuiTexture(Object ctx, ResourceLocation tex, int x, int y, int w, int h, float alpha) {
    //? }
        int tint = (((int) (Math.max(0f, Math.min(1f, alpha)) * 255f)) << 24) | 0xFFFFFF;
        //? if >=26.4 {
        /*((GuiGraphicsExtractor) ctx).blit(tex, x, y, x + w, y + h, 0f, 1f, 0f, 1f);
        *///? } elif >=26.1 {
        /*((GuiGraphicsExtractor) ctx).blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, tex, x, y, 0f, 0f, w, h, w, h, tint);
        *///? } elif >=1.21.6 {
        /*((GuiGraphics) ctx).blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, tex, x, y, 0f, 0f, w, h, w, h, tint);
        *///? } elif >=1.21.2 {
        /*RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
        ((GuiGraphics) ctx).blit(net.minecraft.client.renderer.RenderType::guiTextured, tex, x, y, 0f, 0f, w, h, w, h);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        *///? } elif >=1.20.1 {
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
        ((GuiGraphics) ctx).blit(tex, x, y, 0, 0f, 0f, w, h, w, h);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        //? } else {
        /*blitTex(ctx, tex, x, y, 0f, 0f, w, h, w, h, w, h, tint);
        *///? }
    }

    //? if <=1.19.2 {
    /*@SuppressWarnings("deprecation")
    private static void blitTex(Object ctx, ResourceLocation tex, int x, int y, float u, float v, int w, int h, int uw, int vh, int tw, int th, int tint) {
        PoseStack ps = (PoseStack) ctx;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        float r = ((tint >> 16) & 255) / 255f;
        float g = ((tint >> 8) & 255) / 255f;
        float b = (tint & 255) / 255f;
        float a = ((tint >>> 24) & 255) / 255f;
        //? if >=1.18.2 {
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, tex);
        RenderSystem.setShaderColor(r, g, b, a);
        GuiComponent.blit(ps, x, y, w, h, u, v, uw, vh, tw, th);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        //? } else {
        Minecraft.getInstance().getTextureManager().bind(tex);
        RenderSystem.color4f(r, g, b, a);
        GuiComponent.blit(ps, x, y, w, h, u, v, uw, vh, tw, th);
        RenderSystem.color4f(1f, 1f, 1f, 1f);
        //? }
        RenderSystem.disableBlend();
    }
    *///? }

    public static void handleUrlClick(Screen screen, String url) {
        //? if >=1.21.9 {
        /*try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
            }
        } catch (Throwable ignored) {}
        *///? } else {
        ClickEvent ce = BurmaldaCompat.openUrlClick(url);
        screen.handleComponentClicked(Style.EMPTY.withClickEvent(ce));
        //? }
    }

    public static net.minecraft.client.gui.components.Button makeButton(
            Component label, int x, int y, int w, int h, Runnable onPress) {
        //? if >=1.19.3 {
        return net.minecraft.client.gui.components.Button.builder(label, b -> onPress.run())
                .bounds(x, y, w, h).build();
        //? } else {
        /*return new net.minecraft.client.gui.components.Button(x, y, w, h, label, b -> onPress.run());
        *///? }
    }

    public static int widgetX(net.minecraft.client.gui.components.AbstractWidget w) {
        //? if >=1.19.3 {
        return w.getX();
        //? } else {
        /*return w.x;
        *///? }
    }

    public static int widgetY(net.minecraft.client.gui.components.AbstractWidget w) {
        //? if >=1.19.3 {
        return w.getY();
        //? } else {
        /*return w.y;
        *///? }
    }

    public static void renderWidget(net.minecraft.client.gui.components.AbstractWidget w, Object ctx, int mx, int my, float delta) {
        //? if >=26.4 {
        /*w.extractRenderState((GuiGraphicsExtractor) ctx);
        *///? } elif >=26.1 {
        /*w.extractRenderState((GuiGraphicsExtractor) ctx, mx, my, delta);
        *///? } elif >=1.20.1 {
        w.render((GuiGraphics) ctx, mx, my, delta);
        //? } else {
        /*w.render((PoseStack) ctx, mx, my, delta);
        *///? }
    }

    public static int mouseX() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getWindow() == null || mc.getWindow().getScreenWidth() == 0) return 0;
        //? if >=26.4 {
        /*return (int) mc.mouseHandler.getScaledXPos(mc.getWindow());
        *///? } else {
        return (int) (mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth());
        //? }
    }

    public static int mouseY() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getWindow() == null || mc.getWindow().getScreenHeight() == 0) return 0;
        //? if >=26.4 {
        /*return (int) mc.mouseHandler.getScaledYPos(mc.getWindow());
        *///? } else {
        return (int) (mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight());
        //? }
    }

    public static void fillGradient(Object ctx, int x1, int y1, int x2, int y2, int c1, int c2) {
        //? if >=26.1 {
        /*((GuiGraphicsExtractor) ctx).fillGradient(x1, y1, x2, y2, c1, c2);
        *///? } elif >=1.20.1 {
        ((GuiGraphics) ctx).fillGradient(x1, y1, x2, y2, c1, c2);
        //? } else {
        /*int h = y2 - y1;
        if (h <= 0) return;
        int steps = Math.min(h, 24);
        for (int i = 0; i < steps; i++) {
            float t = (i + 0.5f) / steps;
            int a = (int) (((c1 >>> 24) & 255) * (1f - t) + ((c2 >>> 24) & 255) * t);
            int r = (int) (((c1 >> 16) & 255) * (1f - t) + ((c2 >> 16) & 255) * t);
            int g = (int) (((c1 >> 8) & 255) * (1f - t) + ((c2 >> 8) & 255) * t);
            int b = (int) ((c1 & 255) * (1f - t) + (c2 & 255) * t);
            int yStart = y1 + (h * i) / steps;
            int yEnd = y1 + (h * (i + 1)) / steps;
            fill(ctx, x1, yStart, x2, yEnd, (a << 24) | (r << 16) | (g << 8) | b);
        }
        *///? }
    }

    public static Screen currentScreen(Minecraft mc) {
        //? if >=26.2 {
        /*return mc.gui.screen();
        *///? } else {
        return mc.screen;
        //? }
    }

    public static void setScreen(Minecraft mc, Screen s) {
        //? if >=26.2 {
        /*mc.gui.setScreen(s);
        *///? } else {
        mc.setScreen(s);
        //? }
    }
}
