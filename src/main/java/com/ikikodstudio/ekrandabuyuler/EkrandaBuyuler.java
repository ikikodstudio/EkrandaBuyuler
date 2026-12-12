package com.ikikodstudio.ekrandabuyuler;

import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Yükleyiciden bağımsız ortak durum. Ayarlar ve HUD sonraki adımlarda eklenir (PLAN.md §7). */
public final class EkrandaBuyuler {
    public static final String MOD_ID = "ekrandabuyuler";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean initialized;

    private EkrandaBuyuler() {}

    /** Yükleyici giriş noktası tarafından bir kez çağrılır. {@code configDir}: o örneğin config/ klasörü. */
    public static void init(Path configDir) {
        initialized = true;
        LOGGER.info("[{}] yüklendi", MOD_ID);
    }

    /** Giriş noktası çalıştı mı? (oyun testi denetler) */
    public static boolean isInitialized() {
        return initialized;
    }
}
