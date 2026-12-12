package com.ikikodstudio.ekrandabuyuler.gametest;

import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * YALNIZCA OYUN TESTİ: "en az bir büyü" kuralını Ekranda Envanter olmadan denemek için sahte panel kaynağı.
 * Biçim Ekranda Envanter'inkiyle aynı ({@code HUD.lastRects()}, öğelerde {@code id x y width height placeholder});
 * compat/InventoryModPanels yansıtmayla okur. Panel ekranın üstünden vanilya adının hemen üstüne kadar uzanır:
 * listeye hiç yer kalmaz.
 */
public final class FakePanels {
    public static final FakePanels HUD = new FakePanels();

    public record Rect(String id, int x, int y, int width, int height, boolean placeholder) {}

    private FakePanels() {}

    public List<Rect> lastRects() {
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getGuiScaledWidth();
        int nameY = EnchantmentHud.nameY(mc, mc.getWindow().getGuiScaledHeight());
        return List.of(new Rect("SAHTE", 0, 0, w, nameY - 1, false));
    }
}
