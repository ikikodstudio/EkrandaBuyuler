package com.ikikodstudio.ekrandabuyuler.gametest;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.lwjgl.glfw.GLFW;

/**
 * YALNIZCA OYUN TESTİ (jar'a girmez): test penceresi açılınca öne gelip kullanıcının odağını almasın.
 * macOS'ta GLFW başlarken menü çubuğu kurup süreci normal uygulamaya çevirir ve uygulama öne gelir;
 * glfwInit'ten önce bu ipucu kapatılır. Pencere gösterilirken odak almasını mixin/WindowFocusMixin kapatır.
 */
public final class WindowFocusSetup implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        GLFW.glfwInitHint(GLFW.GLFW_COCOA_MENUBAR, GLFW.GLFW_FALSE);
    }
}
