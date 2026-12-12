package com.ikikodstudio.ekrandabuyuler.gametest;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;

/** Oyun testlerinin ortak yardımcıları ve örnek eşyalar (26.2; sürüm farkları v0.2'de gametest/compat/ içine). */
final class TestSupport {
    private TestSupport() {}

    /** 3 büyü: Keskinlik V (en yüksek → altın), Kırılmazlık II (sade), Onarım (tek seviyeli → sade). */
    static final String SWORD_3 = "minecraft:diamond_sword[minecraft:enchantments={"
            + "\"minecraft:sharpness\":5,\"minecraft:unbreaking\":2,\"minecraft:mending\":1}]";
    /** 7 büyü (biri lanet): N=5 → lanet en üstte + 3 büyü + "+3 daha". */
    static final String SWORD_7 = "minecraft:diamond_sword[minecraft:enchantments={"
            + "\"minecraft:sharpness\":4,\"minecraft:unbreaking\":3,\"minecraft:mending\":1,\"minecraft:looting\":3,"
            + "\"minecraft:fire_aspect\":2,\"minecraft:knockback\":1,\"minecraft:vanishing_curse\":1}]";
    /** Büyülü kitap: saklanan büyüler. */
    static final String BOOK = "minecraft:enchanted_book[minecraft:stored_enchantments={"
            + "\"minecraft:efficiency\":5,\"minecraft:fortune\":3,\"minecraft:unbreaking\":3}]";
    /** Büyüleri ipucunda gizlenmiş kılıç: liste görünmemeli. */
    static final String HIDDEN = "minecraft:diamond_sword[minecraft:enchantments={"
            + "\"minecraft:sharpness\":5,\"minecraft:unbreaking\":3},"
            + "minecraft:tooltip_display={hidden_components:[\"minecraft:enchantments\"]}]";
    /** Tüm ipucu gizli (hide_tooltip) büyülü kılıç. */
    static final String HIDE_ALL = "minecraft:diamond_sword[minecraft:enchantments={\"minecraft:sharpness\":5},"
            + "minecraft:tooltip_display={hide_tooltip:true}]";
    /** Büyüsüz eşya. */
    static final String PLAIN = "minecraft:diamond_pickaxe";

    static void setupWorld(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("time set noon");
        world.getServer().runCommand("weather clear");
        world.getServer().runCommand("gamemode survival @a");
        world.getConnection().waitForChunksRender();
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
        context.waitFor(mc -> mc.gui.overlay() == null);
        context.waitTicks(2);
    }

    /** Bildirimleri ve sohbeti temizler (komut çıktısı görüntüyü kapatmasın). Tik ilerletmez. */
    static void clearToastsAndChat(Minecraft mc) {
        mc.gui.toastManager().clear();
        mc.gui.hud.getChat().clearMessages(false);
    }

    /** Görüntü çeker; tik ilerletmez (solma karesi tam istenen tikte çekilsin). */
    static void screenshot(ClientGameTestContext context, String name) {
        context.runOnClient(TestSupport::clearToastsAndChat);
        context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
