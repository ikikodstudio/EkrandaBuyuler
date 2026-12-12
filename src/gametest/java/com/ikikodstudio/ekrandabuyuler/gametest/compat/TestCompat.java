package com.ikikodstudio.ekrandabuyuler.gametest.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import java.lang.reflect.Field;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
// Pencere: 26.3'te GLFW yerine SDL (GLFW sınıf yolunda yok)
//? if >=26.3 {
/*import org.lwjgl.sdl.SDLHints;
*///?} else {
import org.lwjgl.glfw.GLFW;
//?}

/**
 * Oyun testlerinde sürümden sürüme değişen çağrılar ve eşya tanımları (ana koddaki compat/ paketinin test
 * karşılığı; Ekranda Envanter'deki TestCompat'tan). Yalnızca gametest kaynak kümesinde; modun jar'ına girmez.
 */
public final class TestCompat {
    private TestCompat() {}

    // ---- Tuşlar -------------------------------------------------------------------------------------------------

    /** macOS'ta anlatıcı kısayolunun değiştiricisi (Cmd). 26.3: SDL adı KEY_LGUI; 1.21.9: KEY_LSUPER (önceden KEY_LWIN). */
    //? if >=26.3 {
    /*public static final int KEY_CMD = InputConstants.KEY_LGUI;
    *///?} else if >=1.21.9 {
    public static final int KEY_CMD = InputConstants.KEY_LSUPER;
    //?} else {
    /*public static final int KEY_CMD = InputConstants.KEY_LWIN;
    *///?}

    /** Cmd bu sistemde anlatıcı kısayolunun değiştiricisi mi (macOS). 1.21.9: InputQuirks (önceden ON_OSX). */
    public static boolean cmdIsNarratorModifier() {
        //? if >=1.21.9 {
        return net.minecraft.client.input.InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY;
        //?} else {
        /*return Minecraft.ON_OSX;
        *///?}
    }

    /** Kontroller listesinde satırı listenin ortasına kaydırır. */
    public static void centerEntry(net.minecraft.client.gui.screens.options.controls.KeyBindsList list,
            net.minecraft.client.gui.screens.options.controls.KeyBindsList.Entry entry) {
        // 1.21.9: satırlar kendi konumunu bilir (getY); 1.21.4: getRowTop açık, scrollAmount (önceden korumalı,
        // getScrollAmount)
        //? if >=1.21.9 {
        list.setScrollAmount(list.scrollAmount() + entry.getY() - list.getY() - list.getHeight() / 2.0);
        //?} else if >=1.21.4 {
        /*int top = list.getRowTop(list.children().indexOf(entry));
        list.setScrollAmount(list.scrollAmount() + top - list.getY() - list.getHeight() / 2.0);
        *///?} else {
        /*try {
            java.lang.reflect.Method rowTop = net.minecraft.client.gui.components.AbstractSelectionList.class
                    .getDeclaredMethod("getRowTop", int.class);
            rowTop.setAccessible(true);
            int top = (int) rowTop.invoke(list, list.children().indexOf(entry));
            list.setScrollAmount(list.getScrollAmount() + top - list.getY() - list.getHeight() / 2.0);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("satır konumu okunamadı", e);
        }
        *///?}
    }

    // ---- Test penceresi öne gelmesin -----------------------------------------------------------------------------

    /**
     * Ön başlatmada (oyun ve pencere sistemi başlamadan önce). macOS'ta pencere sistemi başlarken süreci normal
     * uygulamaya çevirip öne getirir; bu ipuçları bunu kapatır.
     */
    public static void preLaunchWindowHints() {
        //? if >=26.3 {
        /*// SDL: arka plan uygulaması (menü çubuğu/Dock yok, öne gelmez) + gösterilince etkinleşme yok
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_MAC_BACKGROUND_APP, "1");
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_WINDOW_ACTIVATE_WHEN_SHOWN, "0");
        *///?} else {
        GLFW.glfwInitHint(GLFW.GLFW_COCOA_MENUBAR, GLFW.GLFW_FALSE);
        //?}
    }

    /**
     * Pencere oluşunca (mixin/WindowFocusMixin). GLFW: pencere gizli oluşturulup sonra gösterilir; FOCUS_ON_SHOW
     * varsayılan açık olduğundan odak alırdı ve oluşturmadan hemen önce ipuçları sıfırlandığı için öznitelik sonradan
     * kapatılır. SDL'de ön başlatmadaki ipucu yeterli.
     */
    public static void windowCreated(Window window) {
        //? if <26.3 {
        GLFW.glfwSetWindowAttrib(windowHandle(window), GLFW.GLFW_FOCUS_ON_SHOW, GLFW.GLFW_FALSE);
        //?}
    }

    //? if <26.3 {
    private static long windowHandle(Window window) {
        // 1.21.9: handle() (önceden getWindow())
        //? if >=1.21.9 {
        return window.handle();
        //?} else {
        /*return window.getWindow();
        *///?}
    }
    //?}

    // ---- Dünya, ekran, bildirim ----------------------------------------------------------------------------------

    /** Başarım bildirimlerini ve sohbet satırlarını temizler (komut çıktısı görüntüyü kapatmasın). */
    public static void clearToastsAndChat(Minecraft mc) {
        // 26.2: bildirimler ve sohbet Gui/Hud altına taşındı (önceden Minecraft.getToastManager(), gui.getChat())
        //? if >=26.2 {
        mc.gui.toastManager().clear();
        mc.gui.hud.getChat().clearMessages(false);
        //?} else if >=1.21.2 {
        /*mc.getToastManager().clear();
        mc.gui.getChat().clearMessages(false);
        *///?} else {
        /*// 1.21.2: ToastManager (önceden ToastComponent, getToasts())
        mc.getToasts().clear();
        mc.gui.getChat().clearMessages(false);
        *///?}
    }

    /** Kaynak yükleme ekranı (Mojang logosu) kapandı mı? */
    public static boolean noOverlay(Minecraft mc) {
        // 26.2: gui.overlay() (önceden Minecraft.getOverlay())
        //? if >=26.2 {
        return mc.gui.overlay() == null;
        //?} else {
        /*return mc.getOverlay() == null;
        *///?}
    }

    /** Oyuncunun çevresindeki parçalar çizilene kadar bekler. */
    public static void waitForChunksRender(TestSingleplayerContext world) {
        // Fabric oyun testi API'si: 26.2 getConnection(), 26.1 getClientLevel(), 1.21.x getClientWorld()
        //? if >=26.2 {
        world.getConnection().waitForChunksRender();
        //?} else if >=26.1 {
        /*world.getClientLevel().waitForChunksRender();
        *///?} else {
        /*world.getClientWorld().waitForChunksRender();
        *///?}
    }

    /**
     * İki görüntü karşılaştırılırken yok sayılan renk oynaması (kanal başına). 1.21.4+'ta Fabric'in oyun testi kareyi
     * sabit kısmi tikle çizer: tam eşitlik. 1.21–1.21.3 düzeneğinde (gametest/legacy) oyun serbest akar, dünya çiziminde
     * ±1 oynama olur; mod kaynaklı fark (yazı) her zaman çok daha büyüktür.
     */
    //? if >=1.21.4 {
    public static final int SCREENSHOT_NOISE = 0;
    //?} else {
    /*public static final int SCREENSHOT_NOISE = 2;
    *///?}

    /** GUI ölçeği değişince arayüzü yeniden boyutlandırır. */
    public static void resizeGui(Minecraft mc) {
        // 26.1: resizeDisplay → resizeGui
        //? if >=26.1 {
        mc.resizeGui();
        //?} else {
        /*mc.resizeDisplay();
        *///?}
    }

    /** Kısmi tik 0'a sabitlenir: iki kare arasında gerçek zamana bağlı hareket (bulut, el) olmasın. */
    public static TestScreenshotOptions withFixedPartialTick(TestScreenshotOptions options) {
        // 26.1: withTickDelta → withDeltaTicks
        //? if >=26.1 {
        return options.withDeltaTicks(0f);
        //?} else {
        /*return options.withTickDelta(0f);
        *///?}
    }

    // ---- Vanilya eşya adı sayacı (yalnızca testte okunur) ---------------------------------------------------------

    private static Field timerField;

    /** Vanilyanın özel {@code toolHighlightTimer} alanı: 26.2+ Hud, önceden Gui. */
    public static int vanillaHighlightTimer(Minecraft mc) {
        //? if >=26.2 {
        Object owner = mc.gui.hud;
        //?} else {
        /*Object owner = mc.gui;
        *///?}
        try {
            if (timerField == null) {
                timerField = owner.getClass().getDeclaredField("toolHighlightTimer");
                timerField.setAccessible(true);
            }
            return timerField.getInt(owner);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("vanilya zamanlayıcısı okunamadı", e);
        }
    }

    // ---- Eşyalar (komut sözdizimi 1.21.5'te değişti) -------------------------------------------------------------

    /** {@code /item replace ... with <bu>} için büyülü eşya; {@code levels}: "minecraft:sharpness":5,... */
    public static String enchanted(String item, String levels, String... extra) {
        // 1.21.5: enchantments={...} (önceden enchantments={levels:{...}})
        //? if >=1.21.5 {
        String ench = "minecraft:enchantments={" + levels + "}";
        //?} else {
        /*String ench = "minecraft:enchantments={levels:{" + levels + "}}";
        *///?}
        return item + "[" + String.join(",", prepend(ench, extra)) + "]";
    }

    /** Büyülü kitap (saklanan büyüler). */
    public static String book(String levels, String... extra) {
        //? if >=1.21.5 {
        String ench = "minecraft:stored_enchantments={" + levels + "}";
        //?} else {
        /*String ench = "minecraft:stored_enchantments={levels:{" + levels + "}}";
        *///?}
        return "minecraft:enchanted_book[" + String.join(",", prepend(ench, extra)) + "]";
    }

    /** Büyüleri ipucunda gizlenmiş kılıç. */
    public static String hiddenEnchantmentsSword(String levels) {
        // 1.21.5: tooltip_display bileşeni (önceden ItemEnchantments.show_in_tooltip)
        //? if >=1.21.5 {
        return enchanted("minecraft:diamond_sword", levels, "minecraft:tooltip_display={hidden_components:[\"minecraft:enchantments\"]}");
        //?} else {
        /*return "minecraft:diamond_sword[minecraft:enchantments={levels:{" + levels + "},show_in_tooltip:false}]";
        *///?}
    }

    /** Tüm ipucu gizli büyülü kılıç. */
    public static String hideTooltipSword(String levels) {
        // 1.21.5: tooltip_display={hide_tooltip:true} (önceden hide_tooltip={} bileşeni)
        //? if >=1.21.5 {
        return enchanted("minecraft:diamond_sword", levels, "minecraft:tooltip_display={hide_tooltip:true}");
        //?} else {
        /*return enchanted("minecraft:diamond_sword", levels, "minecraft:hide_tooltip={}");
        *///?}
    }

    /** Saklanan büyüleri ipucunda gizlenmiş kitap: liste görünmemeli. */
    public static String hiddenStoredBook(String levels) {
        //? if >=1.21.5 {
        return book(levels, "minecraft:tooltip_display={hidden_components:[\"minecraft:stored_enchantments\"]}");
        //?} else {
        /*return "minecraft:enchanted_book[minecraft:stored_enchantments={levels:{" + levels + "},show_in_tooltip:false}]";
        *///?}
    }

    /**
     * Başka bir ipucu parçası gizli kitap: saklanan büyüler vanilya ipucunda görünür, bizim listede de görünmeli.
     * 1.21.5+: eşya büyüleri gizli (kitapta yok); önceden hide_additional_tooltip (saklanan büyüleri gizlemez).
     */
    public static String otherHiddenBook(String levels) {
        //? if >=1.21.5 {
        return book(levels, "minecraft:tooltip_display={hidden_components:[\"minecraft:enchantments\"]}");
        //?} else {
        /*return book(levels, "minecraft:hide_additional_tooltip={}");
        *///?}
    }

    /** Özel adlı eşya bileşeni. 1.21.5: metin bileşeni SNBT (önceden JSON dizesi). */
    public static String customName(String name) {
        //? if >=1.21.5 {
        return "minecraft:custom_name={text:\"" + name + "\"}";
        //?} else {
        /*return "minecraft:custom_name='{\"text\":\"" + name + "\"}'";
        *///?}
    }

    /** En çok can özniteliği. 1.21.2: "generic." öneki kalktı. */
    public static final String MAX_HEALTH_ATTRIBUTE =
            //? if >=1.21.2 {
            "minecraft:max_health";
            //?} else {
            /*"minecraft:generic.max_health";
            *///?}

    private static String[] prepend(String first, String[] rest) {
        String[] out = new String[rest.length + 1];
        out[0] = first;
        System.arraycopy(rest, 0, out, 1, rest.length);
        return out;
    }
}
