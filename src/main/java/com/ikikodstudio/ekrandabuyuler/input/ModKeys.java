package com.ikikodstudio.ekrandabuyuler.input;

import com.ikikodstudio.ekrandabuyuler.compat.McCompat;
import com.ikikodstudio.ekrandabuyuler.screen.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Modun tuşu: ayar ekranı, varsayılan B (26.2'de boş; F3+B oyun tarafından ayrılıyor, Ctrl/Cmd+B anlatıcı).
 * Kayıt yükleyiciye özeldir (fabric/ paketi). Sabit GLFW numarası değil InputConstants kullanılır (26.3+ SDL).
 */
public final class ModKeys {
    private static KeyMapping openSettings;

    private ModKeys() {}

    public static KeyMapping create() {
        openSettings = McCompat.keyMapping("open_settings", InputConstants.KEY_B);
        return openSettings;
    }

    public static KeyMapping openSettings() {
        return openSettings;
    }

    /** Her istemci tikinin sonunda çağrılır. */
    public static void tick(Minecraft mc) {
        while (openSettings.consumeClick()) {
            // Ctrl+B (macOS'ta Cmd+B) anlatıcı kısayolu: tıklama tüketilir ama ekran açılmaz
            if (McCompat.isNarratorModifierDown(mc)) continue;
            if (McCompat.screen(mc) == null) McCompat.setScreen(mc, new SettingsScreen(null));
        }
    }
}
