package com.ikikodstudio.ekrandabuyuler;

import com.ikikodstudio.ekrandabuyuler.config.ConfigStore;
import com.ikikodstudio.ekrandabuyuler.core.ModSettings;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Yükleyiciden bağımsız ortak durum: ayarlar. */
public final class EkrandaBuyuler {
    public static final String MOD_ID = "ekrandabuyuler";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ConfigStore store;
    private static ModSettings settings = ModSettings.defaults();
    private static boolean initialized;

    private EkrandaBuyuler() {}

    /** Yükleyici giriş noktası tarafından bir kez çağrılır. {@code configDir}: o örneğin config/ klasörü. */
    public static void init(Path configDir) {
        store = new ConfigStore(configDir.resolve(MOD_ID + ".json"));
        settings = store.load();
        store.save(settings); // ilk açılışta dosyayı oluşturur, eski/bozuk değerleri düzeltilmiş haliyle yazar
        initialized = true;
        LOGGER.info("[{}] yüklendi, ayarlar: {}", MOD_ID, store.file());
    }

    /** Giriş noktası çalıştı mı? (oyun testi denetler) */
    public static boolean isInitialized() {
        return initialized;
    }

    public static ModSettings settings() {
        return settings;
    }

    public static void saveSettings() {
        if (store != null) store.save(settings);
    }

    /** Tüm ayarları varsayılana döndürür ve kaydeder. */
    public static void resetSettings() {
        settings = ModSettings.defaults();
        saveSettings();
    }

    /** Ayar dosyasının yolu (henüz başlatılmadıysa null). */
    public static Path configFile() {
        return store == null ? null : store.file();
    }
}
