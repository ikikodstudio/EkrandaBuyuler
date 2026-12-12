package com.ikikodstudio.ekrandabuyuler.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Modun ekranları için sürümden bağımsız temel sınıf (Ekranda Envanter'den). Sürüme özel çizim imzaları burada;
 * alt sınıflar yalnızca {@link GuiCanvas} ile çizer.
 * - 26.4+: extractRenderState(GuiGraphicsExtractor) (fare konumu graphics içinde)
 * - 26.1+: extractRenderState(GuiGraphicsExtractor, …) (önceden render(GuiGraphics, …))
 */
public abstract class ModScreen extends Screen {
    protected ModScreen(Component title) {
        super(title);
    }

    /** Ekranın arkası: 0 = hiç karartma. Bulanıklaştırma yapılmaz. */
    protected abstract int backgroundColor();

    /** Düğmelerin üstüne çizilenler (başlık, önizleme…). */
    protected void draw(GuiCanvas canvas, int mouseX, int mouseY) {}

    //? if >=26.4 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        int color = backgroundColor();
        if (color != 0) graphics.fill(0, 0, width, height, color);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        draw(new GuiCanvas(graphics, font), graphics.mouseX(), graphics.mouseY());
    }
    *///?} else if >=26.1 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int color = backgroundColor();
        if (color != 0) graphics.fill(0, 0, width, height, color);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        draw(new GuiCanvas(graphics, font), mouseX, mouseY);
    }
    //?} else {
    /*// 1.21.x: render/renderBackground (26.1'de extract… oldu)
    @Override
    public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int color = backgroundColor();
        if (color != 0) graphics.fill(0, 0, width, height, color);
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        draw(new GuiCanvas(graphics, font), mouseX, mouseY);
    }
    *///?}
}
