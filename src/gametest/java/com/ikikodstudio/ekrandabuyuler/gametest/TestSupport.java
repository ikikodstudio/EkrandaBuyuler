package com.ikikodstudio.ekrandabuyuler.gametest;

import com.ikikodstudio.ekrandabuyuler.gametest.compat.TestCompat;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;

/** Oyun testlerinin ortak yardımcıları ve örnek eşyalar (sürüm farkları gametest/compat/TestCompat içinde). */
final class TestSupport {
    private TestSupport() {}

    /** 3 büyü: Keskinlik V (en yüksek → altın), Kırılmazlık II (sade), Onarım (tek seviyeli → sade). */
    static final String SWORD_3 = TestCompat.enchanted("minecraft:diamond_sword",
            "\"minecraft:sharpness\":5,\"minecraft:unbreaking\":2,\"minecraft:mending\":1");
    /** 7 büyü (biri lanet): N=5 → lanet en üstte + 3 büyü + "+3 daha". */
    static final String SWORD_7 = TestCompat.enchanted("minecraft:diamond_sword",
            "\"minecraft:sharpness\":4,\"minecraft:unbreaking\":3,\"minecraft:mending\":1,\"minecraft:looting\":3,"
            + "\"minecraft:fire_aspect\":2,\"minecraft:knockback\":1,\"minecraft:vanishing_curse\":1");
    /** Büyülü kitap: saklanan büyüler. */
    static final String BOOK_LEVELS = "\"minecraft:efficiency\":5,\"minecraft:fortune\":3,\"minecraft:unbreaking\":3";
    static final String BOOK = TestCompat.book(BOOK_LEVELS);
    /** Saklanan büyüleri ipucunda gizli kitap: liste görünmemeli. */
    static final String BOOK_HIDDEN = TestCompat.hiddenStoredBook(BOOK_LEVELS);
    /** Başka bir ipucu parçası gizli kitap: saklanan büyüler görünmeli (vanilya ipucuyla aynı). */
    static final String BOOK_OTHER_HIDDEN = TestCompat.otherHiddenBook(BOOK_LEVELS);
    /** Büyüleri ipucunda gizlenmiş kılıç: liste görünmemeli. */
    static final String HIDDEN = TestCompat.hiddenEnchantmentsSword("\"minecraft:sharpness\":5,\"minecraft:unbreaking\":3");
    /** Tüm ipucu gizli (hide_tooltip) büyülü kılıç. */
    static final String HIDE_ALL = TestCompat.hideTooltipSword("\"minecraft:sharpness\":5");
    /** Büyüsüz eşya. */
    static final String PLAIN = "minecraft:diamond_pickaxe";

    static void setupWorld(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("time set noon");
        world.getServer().runCommand("weather clear");
        world.getServer().runCommand("gamemode survival @a");
        TestCompat.waitForChunksRender(world);
        context.waitTicks(20);
    }

    static void hotbar(TestSingleplayerContext world, int slot, String item) {
        world.getServer().runCommand("item replace entity @a hotbar." + slot + " with " + item);
    }

    static void switchLanguage(ClientGameTestContext context, String code) {
        CompletableFuture<Void> reload = context.computeOnClient(mc -> {
            mc.options.languageCode = code;
            mc.getLanguageManager().setSelected(code);
            return mc.reloadResourcePacks();
        });
        context.waitFor(mc -> reload.isDone());
        // Yükleme ekranı (Mojang) kendi kendine solarak kapanır; görüntüye girmesin
        context.waitFor(TestCompat::noOverlay);
        context.waitTicks(2);
    }

    /** Bildirimleri ve sohbeti temizler (komut çıktısı görüntüyü kapatmasın). Tik ilerletmez. */
    static void clearToastsAndChat(Minecraft mc) {
        TestCompat.clearToastsAndChat(mc);
    }

    /** Görüntü çeker; tik ilerletmez (solma karesi tam istenen tikte çekilsin). */
    static void screenshot(ClientGameTestContext context, String name) {
        context.runOnClient(TestSupport::clearToastsAndChat);
        context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
    }

    private static final int[] KEYS = {InputConstants.KEY_1, InputConstants.KEY_2, InputConstants.KEY_3,
            InputConstants.KEY_4, InputConstants.KEY_5, InputConstants.KEY_6, InputConstants.KEY_7,
            InputConstants.KEY_8, InputConstants.KEY_9};

    /** Pencere boyutu ve GUI ölçeği (0 = otomatik). */
    static void setWindow(ClientGameTestContext context, int width, int height, int guiScale) {
        context.getInput().resizeWindow(width, height);
        context.runOnClient(mc -> {
            mc.options.guiScale().set(guiScale);
            TestCompat.resizeGui(mc);
        });
        context.waitTicks(2);
    }

    /** Önce boş yuvaya (9), sonra istenen yuvaya geçer (vanilya ad zamanlayıcısı baştan başlar). */
    static void select(ClientGameTestContext context, int slot) {
        context.getInput().pressKey(KEYS[8]);
        context.waitTicks(1);
        context.getInput().pressKey(KEYS[slot]);
        context.waitTicks(3);
    }

    /** Şu anki ekran durumuna göre çizilecek satırlar. */
    static List<EnchantmentHud.Line> lines(ClientGameTestContext context) {
        return context.computeOnClient(mc -> EnchantmentHud.INSTANCE.currentLines(mc,
                mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()));
    }

    /** Son çizilen karedeki blok (ad + satırlar). */
    static EnchantmentHud.Layout lastLayout(ClientGameTestContext context) {
        return context.computeOnClient(mc -> EnchantmentHud.INSTANCE.lastLayout());
    }

    static String texts(List<EnchantmentHud.Line> lines) {
        return lines.stream().map(l -> l.text().getString()).toList().toString();
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
