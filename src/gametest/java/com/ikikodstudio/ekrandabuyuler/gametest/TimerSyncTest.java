package com.ikikodstudio.ekrandabuyuler.gametest;

import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.check;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.hotbar;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.PauseScreen;

/**
 * Bizim zamanlayıcı (core/HighlightTimer) her tikte vanilyanın özel alanıyla (Hud.toolHighlightTimer) aynı mı?
 * Alan yalnızca bu testte, yansıma ile okunur; modun kendisi okumaz (mixin yok).
 */
public final class TimerSyncTest implements FabricClientGameTest {
    private int compared;
    private final List<String> mismatches = new ArrayList<>();

    @Override
    public void runTest(ClientGameTestContext context) {
        if (Scenarios.referenceMode()) return; // referans modlar yüklüyken yalnızca ReferansTest
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestSupport.setupWorld(context, world);
            hotbar(world, 0, TestSupport.SWORD_3);
            hotbar(world, 1, TestSupport.BOOK);
            hotbar(world, 2, TestSupport.PLAIN);
            hotbar(world, 3, TestSupport.SWORD_3); // aynı tür + aynı ad, farklı yığın
            compare(context, "başlangıç", 5);

            press(context, InputConstants.KEY_1);
            compare(context, "kılıç seçildi, tam solma", 50);
            press(context, InputConstants.KEY_2);
            compare(context, "kitaba geçiş", 15);
            press(context, InputConstants.KEY_9);
            compare(context, "boş el", 5);
            press(context, InputConstants.KEY_1);
            compare(context, "boştan kılıca", 12);
            press(context, InputConstants.KEY_4);
            compare(context, "aynı tür ve adda başka yığın", 12);
            press(context, InputConstants.KEY_3);
            compare(context, "kazma", 8);

            // Elde tutulan eşyanın adı değişiyor (sunucu yığını değiştirir)
            press(context, InputConstants.KEY_1);
            compare(context, "kılıç", 10);
            world.getServer().runCommand("item replace entity @a hotbar.0 with minecraft:diamond_sword"
                    + "[minecraft:custom_name={text:\"Ejderha Disi\"},minecraft:enchantments={\"minecraft:sharpness\":5}]");
            compare(context, "ad değişti", 15);
            // Aynı ad, hasar değişti → vanilya sıfırlamaz
            world.getServer().runCommand("item replace entity @a hotbar.0 with minecraft:diamond_sword"
                    + "[minecraft:custom_name={text:\"Ejderha Disi\"},minecraft:damage=200]");
            compare(context, "hasar değişti", 10);

            // Duraklatma: iki zamanlayıcı da durmalı
            press(context, InputConstants.KEY_2);
            compare(context, "kitap", 5);
            context.runOnClient(mc -> mc.gui.setScreen(new PauseScreen(true)));
            compare(context, "duraklatma ekranı açıldı", 1); // duraklatma bayrağı bir sonraki karede güncellenir
            check(context.computeOnClient(Minecraft::isPaused), "duraklatma ekranında oyun duraklatılmış olmalı");
            int before = context.computeOnClient(mc -> EnchantmentHud.INSTANCE.timerTicks());
            compare(context, "duraklatılmış", 20);
            check(context.computeOnClient(mc -> EnchantmentHud.INSTANCE.timerTicks()) == before,
                    "duraklatılmışken zamanlayıcı ilerlememeli");
            context.runOnClient(mc -> mc.gui.setScreen(null));
            compare(context, "devam", 40);

            // Bildirim süresi ayarı (Erişilebilirlik): ×2,5
            context.runOnClient(mc -> mc.options.notificationDisplayTime().set(2.5));
            press(context, InputConstants.KEY_1);
            compare(context, "bildirim süresi 2,5", 110);
            context.runOnClient(mc -> mc.options.notificationDisplayTime().set(1.0));

            // Elden atma (Q): el boşalır
            press(context, InputConstants.KEY_2);
            compare(context, "kitap", 3);
            context.getInput().pressKey(InputConstants.KEY_Q);
            compare(context, "kitap atıldı", 10);
        }
        String summary = "[sayaç] " + compared + " tik karşılaştırıldı, " + mismatches.size() + " fark";
        EkrandaBuyuler.LOGGER.info(summary);
        check(mismatches.isEmpty(), summary + ": " + mismatches);
    }

    private static void press(ClientGameTestContext context, int key) {
        context.getInput().pressKey(key);
    }

    /** {@code ticks} tik boyunca her tikten sonra iki zamanlayıcıyı karşılaştırır. */
    private void compare(ClientGameTestContext context, String step, int ticks) {
        for (int i = 0; i < ticks; i++) {
            context.waitTick();
            int[] v = context.computeOnClient(mc -> new int[] {vanillaTimer(mc), EnchantmentHud.INSTANCE.timerTicks()});
            compared++;
            if (v[0] != v[1]) mismatches.add(step + " #" + i + ": vanilya=" + v[0] + " bizim=" + v[1]);
        }
    }

    private static Field timerField;

    private static int vanillaTimer(Minecraft mc) {
        try {
            if (timerField == null) {
                timerField = Hud.class.getDeclaredField("toolHighlightTimer");
                timerField.setAccessible(true);
            }
            return timerField.getInt(mc.gui.hud);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("vanilya zamanlayıcısı okunamadı", e);
        }
    }
}
