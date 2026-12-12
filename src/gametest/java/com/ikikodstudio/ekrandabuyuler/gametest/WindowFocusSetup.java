package com.ikikodstudio.ekrandabuyuler.gametest;

import com.ikikodstudio.ekrandabuyuler.gametest.compat.TestCompat;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * YALNIZCA OYUN TESTİ (jar'a girmez): test penceresi açılınca öne gelip kullanıcının odağını almasın.
 * macOS'ta pencere sistemi (GLFW, 26.3+ SDL) başlarken süreci normal uygulamaya çevirir ve uygulama öne gelir;
 * başlamadan önce ipucu verilir (TestCompat). GLFW'de pencere gösterilirken odak almasını mixin/WindowFocusMixin kapatır.
 */
public final class WindowFocusSetup implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        TestCompat.preLaunchWindowHints();
    }
}
