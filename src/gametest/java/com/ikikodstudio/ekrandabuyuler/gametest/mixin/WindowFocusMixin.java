package com.ikikodstudio.ekrandabuyuler.gametest.mixin;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * YALNIZCA OYUN TESTİ (gametest kaynak kümesi; modun jar'ına girmez). Neden: Minecraft pencereyi gizli oluşturup
 * sonra glfwShowWindow ile gösterir; GLFW varsayılanı FOCUS_ON_SHOW=açık olduğundan uygulama öne gelip kullanıcının
 * odağını alır. Oluşturmadan hemen önce glfwDefaultWindowHints çağrıldığı için ipucu önceden verilemez; bu yüzden
 * pencere oluşunca özniteliği kapatırız.
 */
@Mixin(Window.class)
public abstract class WindowFocusMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void ekrandabuyuler$noFocusOnShow(CallbackInfo ci) {
        GLFW.glfwSetWindowAttrib(((Window) (Object) this).handle(), GLFW.GLFW_FOCUS_ON_SHOW, GLFW.GLFW_FALSE);
    }
}
