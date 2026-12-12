package com.ikikodstudio.ekrandabuyuler.gametest;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.loader.api.FabricLoader;

/**
 * 1. adım: mod yüklenir, giriş noktası çalışır, test dünyası açılır.
 * Çalıştırma: ./test.sh gametest  (görüntü build/ekran-goruntuleri/ altına kopyalanır)
 */
public final class SkeletonTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        check(FabricLoader.getInstance().isModLoaded(EkrandaBuyuler.MOD_ID), "mod yüklenmiş olmalı");
        check(context.computeOnClient(mc -> EkrandaBuyuler.isInitialized()), "giriş noktası çalışmış olmalı");

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            server.runCommand("time set noon");
            server.runCommand("weather clear");
            // 26.2: Fabric oyun testi API'si getConnection() (sürüm farkları v0.2'de gametest/compat/ içine)
            world.getConnection().waitForChunksRender();
            context.waitTicks(20);
            context.takeScreenshot(TestScreenshotOptions.of("00-iskelet").disableCounterPrefix());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
