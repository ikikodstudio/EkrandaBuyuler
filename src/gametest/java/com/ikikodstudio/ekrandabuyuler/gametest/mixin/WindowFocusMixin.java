package com.ikikodstudio.ekrandabuyuler.gametest.mixin;

import com.ikikodstudio.ekrandabuyuler.gametest.compat.TestCompat;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * YALNIZCA OYUN TESTİ (gametest kaynak kümesi; modun jar'ına girmez). Neden: Minecraft pencereyi gizli oluşturup
 * sonra gösterir; GLFW varsayılanı FOCUS_ON_SHOW=açık olduğundan uygulama öne gelip kullanıcının odağını alır.
 * Oluşturmadan hemen önce varsayılan ipuçları geri yüklendiği için öznitelik pencere oluşunca kapatılır
 * (sürüm farkı TestCompat.windowCreated içinde; SDL'de gerekmez).
 */
@Mixin(Window.class)
public abstract class WindowFocusMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void ekrandabuyuler$noFocusOnShow(CallbackInfo ci) {
        TestCompat.windowCreated((Window) (Object) this);
    }
}
