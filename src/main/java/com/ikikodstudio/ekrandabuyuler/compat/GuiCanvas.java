package com.ikikodstudio.ekrandabuyuler.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * HUD kodunun gördüğü ince çizim arayüzü. GuiGraphics sürüm farkları (ad, yöntem adları, pose türü) yalnızca burada.
 * v0.1'de yalnız 26.2; v0.2'de koşullu dallar buraya eklenir.
 */
public final class GuiCanvas {
    private final GuiGraphicsExtractor g;
    private final Font font;

    public GuiCanvas(GuiGraphicsExtractor g, Font font) {
        this.g = g;
        this.font = font;
    }

    public int width() {
        return g.guiWidth();
    }

    public int height() {
        return g.guiHeight();
    }

    public int textWidth(Component text) {
        return font.width(text);
    }

    public void fill(int x1, int y1, int x2, int y2, int argb) {
        g.fill(x1, y1, x2, y2, argb);
    }

    // 26.1: drawString → text
    public void text(Component text, int x, int y, int argb, boolean shadow) {
        g.text(font, text, x, y, argb, shadow);
    }

    /** Vanilya eşya adıyla aynı çizim: erişilebilirlikteki "yazı arka planı" ayarına uyar. */
    public void textWithBackdrop(Component text, int x, int y, int argb) {
        g.textWithBackdrop(font, text, x, y, font.width(text), argb);
    }

    /** Sonraki çizimleri dikeyde kaydırır ({@link #pop()} ile geri alınır). */
    public void pushOffsetY(float dy) {
        // 26.1+: pose() 2B Matrix3x2fStack (1.21.6 öncesi PoseStack; v0.2'de koşullu)
        g.pose().pushMatrix();
        g.pose().translate(0f, dy);
    }

    public void pop() {
        g.pose().popMatrix();
    }
}
