package com.ikikodstudio.ekrandabuyuler.gametest;

import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.check;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.screenshot;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.McCompat;
import com.ikikodstudio.ekrandabuyuler.config.ConfigStore;
import com.ikikodstudio.ekrandabuyuler.core.ColorPalette;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.core.ModSettings;
import com.ikikodstudio.ekrandabuyuler.gametest.compat.TestCompat;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import com.ikikodstudio.ekrandabuyuler.input.ModKeys;
import com.ikikodstudio.ekrandabuyuler.screen.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * 4. adım: B tuşu, Ctrl/Cmd+B kuralı, ayar ekranı (gerçek fare tıklamasıyla), ayarların dosyaya yazılması,
 * Kontroller menüsündeki tuş satırı ve (yüklüyse) Mod Menu girişi. Görüntüler: 10–14.
 */
public final class SettingsScreenTest implements FabricClientGameTest {
    private double windowScale;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (Scenarios.referenceMode()) return; // referans modlar yüklüyken yalnızca ReferansTest
        TestSupport.switchLanguage(context, "tr_tr");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestSupport.setupWorld(context, world);
            TestSupport.hotbar(world, 0, TestSupport.SWORD_7);
            context.runOnClient(mc -> EkrandaBuyuler.resetSettings());
            windowScale = context.computeOnClient(mc ->
                    (double) mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth());

            keyChecks(context);
            settingsScreen(context);
            keyBindsScreen(context);
            if (FabricLoader.getInstance().isModLoaded("modmenu")) {
                ModMenuCheck.run(context);
            }
        }
    }

    // ---- tuş: varsayılan B, Ctrl+B ve (macOS) Cmd+B ekranı açmaz ----

    private void keyChecks(ClientGameTestContext context) {
        check(context.computeOnClient(mc -> ModKeys.openSettings().getDefaultKey().getValue() == InputConstants.KEY_B),
                "varsayılan tuş B olmalı");
        for (int modifier : new int[] {InputConstants.KEY_LCONTROL, TestCompat.KEY_CMD}) {
            boolean macCmd = modifier == TestCompat.KEY_CMD;
            context.getInput().holdKey(modifier);
            context.waitTick();
            context.getInput().pressKey(InputConstants.KEY_B);
            context.waitTicks(2);
            context.getInput().releaseKey(modifier);
            context.waitTicks(2);
            boolean opened = context.computeOnClient(mc -> McCompat.screen(mc) instanceof SettingsScreen);
            // Cmd yalnızca macOS'ta anlatıcı kısayolu; başka sistemde Cmd(Win)+B ekranı açabilir
            boolean expectBlocked = !macCmd || context.computeOnClient(mc ->
                    net.minecraft.client.input.InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY);
            if (expectBlocked) check(!opened, (macCmd ? "Cmd" : "Ctrl") + "+B ayar ekranını açmamalı");
            if (opened) {
                context.runOnClient(mc -> McCompat.setScreen(mc, null));
                context.waitTicks(2);
            }
        }
        // Anlatıcı açıldıysa kapat (görüntülerde bildirim olmasın)
        context.runOnClient(mc -> mc.options.narrator().set(net.minecraft.client.NarratorStatus.OFF));
    }

    // ---- ayar ekranı ----

    private void settingsScreen(ClientGameTestContext context) {
        // Arkadaki eşya adı ve liste kaybolsun (görüntü sade olsun)
        context.waitFor(mc -> EnchantmentHud.INSTANCE.timerTicks() == 0);
        context.getInput().pressKey(InputConstants.KEY_B);
        context.waitForScreen(SettingsScreen.class);
        parkCursor(context);
        screenshot(context, "10-ayar-ekrani-tr");

        // Satır sayısı kaydırıcısı: en sola sürükle → 1
        AbstractWidget slider = findWidget(context, SettingsScreen.KEY + "max_lines");
        context.getInput().setCursorPos(win(slider.getX() + 2), win(slider.getY() + slider.getHeight() / 2.0));
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(1);
        check(context.computeOnClient(mc -> EkrandaBuyuler.settings().maxLines) == 1, "kaydırıcı en solda 1 olmalı");
        // Sonra sağa doğru 8'e
        slider = findWidget(context, SettingsScreen.KEY + "max_lines");
        double x8 = slider.getX() + 4 + (slider.getWidth() - 8) * (8 - 1) / 9.0;
        context.getInput().setCursorPos(win(x8), win(slider.getY() + slider.getHeight() / 2.0));
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(1);
        int lines = context.computeOnClient(mc -> EkrandaBuyuler.settings().maxLines);
        check(lines == 8, "kaydırıcı 8 olmalı, " + lines);

        // Lanet rengi: iki tıklama (Kırmızı → Pembe → Mor)
        clickWidget(context, SettingsScreen.KEY + "color_curse");
        clickWidget(context, SettingsScreen.KEY + "color_curse");
        int curse = context.computeOnClient(mc -> EkrandaBuyuler.settings().rgb(ColorRule.CURSE));
        check(curse == ColorPalette.PURPLE.rgb, "lanet rengi Mor olmalı: " + ColorPalette.format(curse));

        // Liste kapalı / açık
        clickWidget(context, SettingsScreen.KEY + "enabled");
        check(!context.computeOnClient(mc -> EkrandaBuyuler.settings().enabled), "liste kapanmalı");
        clickWidget(context, SettingsScreen.KEY + "enabled");
        check(context.computeOnClient(mc -> EkrandaBuyuler.settings().enabled), "liste yeniden açılmalı");
        screenshot(context, "11-ayar-ekrani-degisti");

        // "Bitti" → dosyaya yazılır (diskten yeniden okunarak denetlenir)
        context.clickScreenButton("gui.done");
        context.waitFor(mc -> McCompat.screen(mc) == null);
        ModSettings disk = context.computeOnClient(mc -> new ConfigStore(EkrandaBuyuler.configFile()).load());
        check(disk.maxLines == 8 && "#B48CFF".equals(disk.curseColor) && disk.enabled,
                "ayarlar dosyaya yazılmış olmalı: maxLines=" + disk.maxLines + " curse=" + disk.curseColor);

        // "Varsayılana dön"
        context.getInput().pressKey(InputConstants.KEY_B);
        context.waitForScreen(SettingsScreen.class);
        context.clickScreenButton(SettingsScreen.KEY + "reset");
        context.waitTicks(1);
        check(context.computeOnClient(mc -> EkrandaBuyuler.settings().maxLines == 5
                && EkrandaBuyuler.settings().rgb(ColorRule.CURSE) == ColorPalette.RED.rgb), "varsayılana dönmeli");

        // İngilizce
        context.clickScreenButton("gui.done");
        context.waitFor(mc -> McCompat.screen(mc) == null);
        TestSupport.switchLanguage(context, "en_us");
        context.getInput().pressKey(InputConstants.KEY_B);
        context.waitForScreen(SettingsScreen.class);
        parkCursor(context);
        screenshot(context, "12-ayar-ekrani-en");
        context.clickScreenButton("gui.done");
        context.waitFor(mc -> McCompat.screen(mc) == null);
        TestSupport.switchLanguage(context, "tr_tr");
    }

    // ---- Seçenekler → Kontroller → Tuş atamaları: "Ekranda Büyüler" başlığı ----

    private void keyBindsScreen(ClientGameTestContext context) {
        context.runOnClient(mc -> McCompat.setScreen(mc, new KeyBindsScreen(null, mc.options)));
        context.waitForScreen(KeyBindsScreen.class);
        boolean found = context.computeOnClient(mc -> {
            KeyBindsList list = null;
            for (GuiEventListener child : McCompat.screen(mc).children()) {
                if (child instanceof KeyBindsList l) list = l;
            }
            if (list == null) return false;
            for (KeyBindsList.Entry e : list.children()) {
                if (e instanceof KeyBindsList.KeyEntry k && keyOf(k) == ModKeys.openSettings()) {
                    // Başlık da görünsün: satırı listenin ortasına getir
                    list.setScrollAmount(list.scrollAmount() + k.getY() - list.getY() - list.getHeight() / 2.0);
                    return true;
                }
            }
            return false;
        });
        check(found, "Kontroller listesinde modun tuşu bulunmalı");
        String keyName = context.computeOnClient(mc -> ModKeys.openSettings().getTranslatedKeyMessage().getString());
        check("B".equals(keyName), "tuş B görünmeli: " + keyName);
        parkCursor(context);
        context.waitTicks(1);
        screenshot(context, "13-kontroller-tus-satiri");
        context.runOnClient(mc -> McCompat.setScreen(mc, null));
        context.waitTicks(2);
    }

    private static KeyMapping keyOf(KeyBindsList.KeyEntry entry) {
        try {
            Field f = KeyBindsList.KeyEntry.class.getDeclaredField("key");
            f.setAccessible(true);
            return (KeyMapping) f.get(entry);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("KeyEntry.key okunamadı", e);
        }
    }

    // ---- yardımcılar (Ekranda Envanter'deki testten) ----

    private double win(double gui) {
        return gui * windowScale;
    }

    /** İmleci hiçbir düğmenin üstüne gelmeyecek bir yere koyar (ipucu kutusu çıkmasın). */
    private void parkCursor(ClientGameTestContext context) {
        context.getInput().setCursorPos(2, win(120));
        context.waitTick();
    }

    /** Açık ekranda, yazısı verilen çeviri anahtarını içeren düğme (ör. "Ad: Açık" düğmesinde ad anahtarı). */
    private static AbstractWidget findWidget(ClientGameTestContext context, String key) {
        return context.computeOnClient(mc -> {
            for (GuiEventListener child : McCompat.screen(mc).children()) {
                if (child instanceof AbstractWidget w && mentions(w.getMessage(), key)) return w;
            }
            throw new AssertionError("düğme bulunamadı: " + key);
        });
    }

    private void clickWidget(ClientGameTestContext context, String key) {
        AbstractWidget w = findWidget(context, key);
        context.getInput().setCursorPos(win(w.getX() + w.getWidth() / 2.0), win(w.getY() + w.getHeight() / 2.0));
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(1);
        parkCursor(context);
    }

    private static boolean mentions(Component c, String key) {
        if (c.getContents() instanceof TranslatableContents t) {
            if (t.getKey().equals(key)) return true;
            for (Object arg : t.getArgs()) {
                if (arg instanceof Component inner && mentions(inner, key)) return true;
            }
        }
        for (Component sibling : c.getSiblings()) {
            if (mentions(sibling, key)) return true;
        }
        return false;
    }
}
