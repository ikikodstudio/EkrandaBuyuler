package com.ikikodstudio.ekrandabuyuler.gametest;

import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.check;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.screenshot;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.McCompat;
import com.ikikodstudio.ekrandabuyuler.screen.SettingsScreen;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

/** Yalnızca Mod Menu yüklüyken (./test.sh gametest-modmenu): modun Mod Menu girişi aynı ayar ekranını açar. */
final class ModMenuCheck {
    private ModMenuCheck() {}

    static void run(ClientGameTestContext context) {
        boolean ok = context.computeOnClient(mc -> {
            for (var c : FabricLoader.getInstance().getEntrypointContainers("modmenu", ModMenuApi.class)) {
                if (!c.getProvider().getMetadata().getId().equals(EkrandaBuyuler.MOD_ID)) continue;
                Screen s = c.getEntrypoint().getModConfigScreenFactory().create(null);
                McCompat.setScreen(mc, s);
                return s instanceof SettingsScreen;
            }
            return false;
        });
        check(ok, "Mod Menu girişi SettingsScreen açmalı");
        context.waitForScreen(SettingsScreen.class);
        context.waitTicks(1);
        screenshot(context, "14-mod-menu-ayar-ekrani");
        context.clickScreenButton("gui.done");
        context.waitFor(mc -> McCompat.screen(mc) == null);
    }
}
