package com.ikikodstudio.ekrandabuyuler.fabric;

import com.ikikodstudio.ekrandabuyuler.screen.SettingsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Mod Menu yüklüyse "Ayarlar" düğmesi aynı ayar ekranını açar. Mod Menu zorunlu değil ("suggests");
 * yoksa bu sınıf hiç yüklenmez (yalnızca fabric.mod.json'daki "modmenu" giriş noktasından çağrılır).
 */
public final class ModMenuEntry implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SettingsScreen::new;
    }
}
