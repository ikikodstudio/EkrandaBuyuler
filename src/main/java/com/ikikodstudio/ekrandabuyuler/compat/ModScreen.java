package com.ikikodstudio.ekrandabuyuler.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Modun ekranları için sürümden bağımsız temel sınıf (Ekranda Envanter'den). Sürüme özel çizim imzaları burada;
 * alt sınıflar yalnızca {@link GuiCanvas} ile çizer. Arka plan oyunun standart ekran arka planıdır
 * (oyun içinde bulanık + koyu, ana menüde panorama), vanilya ekranlarıyla aynı görünür.
 * - 26.4+: extractRenderState(GuiGraphicsExtractor) (fare konumu graphics içinde)
 * - 26.1+: extractRenderState(GuiGraphicsExtractor, …) (önceden render(GuiGraphics, …))
 */
public abstract class ModScreen extends Screen {
    protected ModScreen(Component title) {
        super(title);
    }

    /** Düğmelerin üstüne çizilenler (başlık, önizleme…). */
    protected void draw(GuiCanvas canvas, int mouseX, int mouseY) {}

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        draw(new GuiCanvas(graphics, font), graphics.mouseX(), graphics.mouseY());
    }
    *///?} else if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        draw(new GuiCanvas(graphics, font), mouseX, mouseY);
    }
    //?} else {
    /*// 1.21.x: render (26.1'de extractRenderState oldu)
    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        draw(new GuiCanvas(graphics, font), mouseX, mouseY);
    }
    *///?}
}
