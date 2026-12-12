package com.ikikodstudio.ekrandabuyuler.compat.mixin;

// 26.2: HUD alanları Gui'den Hud'a taşındı
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Neden: eylem çubuğu yazısı görünürken büyü listesi onun üstüne kalkar (core/ActionBar). Yazı ve süresi vanilyada
 * özel alan, okuyucusu yok; Fabric'te de olayı yok (yazının bir kısmı istemcide doğrudan konuyor: "İnmek için …").
 * 1.21.x'te alan adları karartılmış olduğundan yansıtma yerine mixin. YALNIZCA OKUMA (iki @Accessor), hiçbir şeyi
 * değiştirmez; bütün sürümlerde listelenir (build.gradle.kts → mixinClasses).
 */
//? if >=26.2 {
@Mixin(Hud.class)
//?} else {
/*@Mixin(Gui.class)
*///?}
public interface OverlayMessageAccessor {
    @Accessor("overlayMessageString")
    Component ekrandabuyuler$overlayMessage();

    @Accessor("overlayMessageTime")
    int ekrandabuyuler$overlayMessageTime();
}
