package com.ikikodstudio.ekrandabuyuler.gametest.legacy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * 1.21–1.21.3 oyun testi çalıştırıcısı (Fabric'in istemci oyun testi API'si bu sürümlerde yok). Yalnızca Loom'un
 * runClientGameTest görevinde (fabric.client.gametest özelliği) çalışır: 1.21.4+'taki testleri aynı sırayla,
 * aynı giriş noktası listesinden ("fabric-client-gametest") uyum katmanı üzerinden oynatır; görüntüler
 * screenshots/ altına yazılır, sonunda oyun kapanır. Hata olursa çıkış kodu 1 (Gradle görevi başarısız olur).
 */
public final class LegacyTestRunner implements ClientModInitializer {
    private static final long WATCHDOG_MS = 20 * 60_000;

    @Override
    public void onInitializeClient() {
        if (System.getProperty("fabric.client.gametest") == null) return;
        Path gameDir = FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize();
        // Güvenlik: yalnızca Loom'un geçici test klasöründe çalış (her çalıştırmada silinir)
        if (!gameDir.endsWith(Path.of("build", "run", "clientGameTest"))) {
            throw new IllegalStateException("Eski sürüm testi yalnızca build/run/clientGameTest içinde çalışır: " + gameDir);
        }
        writeOptions(gameDir);
        LegacyHarness harness = new LegacyHarness(gameDir.resolve("screenshots"));
        ClientTickEvents.END_CLIENT_TICK.register(harness::onTickEnd);
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            Thread test = new Thread(() -> run(harness, gameDir), "ekrandabuyuler-eski-test");
            test.setDaemon(true);
            test.start();
            Thread watchdog = new Thread(() -> {
                try {
                    Thread.sleep(WATCHDOG_MS);
                } catch (InterruptedException e) {
                    return;
                }
                LegacyHarness.LOG.error("Eski sürüm testi {} dakikada bitmedi; oyun kapatılıyor", WATCHDOG_MS / 60_000);
                Runtime.getRuntime().halt(1);
            }, "ekrandabuyuler-eski-test-bekci");
            watchdog.setDaemon(true);
            watchdog.start();
        });
    }

    /**
     * Seçenekler oyun açılırken okunur; istemci giriş noktası ondan önce çalışır. Fabric'in test seçenekleri:
     * erişilebilirlik açılış ekranı, öğretici, bulut ve ses kapalı; odak kaybında duraklama kapalı (pencere arka planda).
     */
    private static void writeOptions(Path gameDir) {
        Path options = gameDir.resolve("options.txt");
        if (Files.exists(options)) return;
        try {
            Files.createDirectories(gameDir);
            Files.writeString(options, String.join("\n",
                    "onboardAccessibility:false",
                    "pauseOnLostFocus:false",
                    "tutorialStep:none",
                    "joinedFirstServer:true",
                    "renderClouds:\"false\"",
                    "soundCategory_master:0.0",
                    ""));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void run(LegacyHarness harness, Path gameDir) {
        try {
            harness.waitFor(mc -> mc.getOverlay() == null && mc.screen instanceof TitleScreen, 5 * 60 * 20);
            Path options = gameDir.resolve("options.txt");
            Path defaults = gameDir.resolve("options-varsayilan.txt");
            harness.computeOnClient(mc -> {
                mc.options.save();
                return null;
            });
            Files.copy(options, defaults, StandardCopyOption.REPLACE_EXISTING);
            ClientGameTestContext context = new ClientGameTestContext(harness);
            for (EntrypointContainer<FabricClientGameTest> test : FabricLoader.getInstance()
                    .getEntrypointContainers("fabric-client-gametest", FabricClientGameTest.class)) {
                String name = test.getEntrypoint().getClass().getSimpleName();
                restoreDefaults(harness, options, defaults);
                LegacyHarness.LOG.info("[eski-test] {} başladı", name);
                test.getEntrypoint().runTest(context);
                boolean clean = harness.computeOnClient(mc -> mc.level == null && mc.getSingleplayerServer() == null);
                if (!clean) throw new AssertionError(name + " dünya açıkken bitti");
                LegacyHarness.LOG.info("[eski-test] {} geçti", name);
            }
            LegacyHarness.LOG.info("[eski-test] tüm testler geçti");
            harness.computeOnClient(mc -> {
                mc.stop();
                return null;
            });
        } catch (Throwable t) {
            LegacyHarness.LOG.error("[eski-test] BAŞARISIZ", t);
            System.exit(1);
        }
    }

    /** Fabric'teki gibi her testten önce: varsayılan seçenekler, bırakılmış tuşlar, 854×480 sanal pencere. */
    private static void restoreDefaults(LegacyHarness harness, Path options, Path defaults) throws IOException {
        Files.copy(defaults, options, StandardCopyOption.REPLACE_EXISTING);
        for (Integer key : LegacyHarness.HELD_KEYS.toArray(new Integer[0])) harness.key(key, false);
        harness.computeOnClient(mc -> {
            mc.options.load();
            return null;
        });
        harness.resize(854, 480);
        harness.cursor(427, 240);
    }
}
