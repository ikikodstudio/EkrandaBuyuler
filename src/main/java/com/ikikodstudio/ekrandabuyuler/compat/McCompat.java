package com.ikikodstudio.ekrandabuyuler.compat;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.resources.Identifier;

/** Sürümden sürüme değişen küçük Minecraft çağrıları (Ekranda Envanter'deki McCompat'tan alındı). */
public final class McCompat {
    private McCompat() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(EkrandaBuyuler.MOD_ID, path);
    }

    /** Ekran açar ya da (null ile) kapatır. */
    public static void setScreen(Minecraft mc, Screen screen) {
        // 26.2: gui.setScreen (önceden Minecraft.setScreen)
        //? if >=26.2 {
        mc.gui.setScreen(screen);
        //?} else {
        /*mc.setScreen(screen);
        *///?}
    }

    /** Şu an açık ekran (yoksa null). */
    public static Screen screen(Minecraft mc) {
        // 26.2: gui.screen() (önceden Minecraft.screen alanı)
        //? if >=26.2 {
        return mc.gui.screen();
        //?} else {
        /*return mc.screen;
        *///?}
    }

    /**
     * Anlatıcı kısayolunun değiştirici tuşu basılı mı? Vanilya Ctrl+B'yi (macOS'ta Cmd+B) anlatıcıya ayırır ve
     * B'nin normal tıklamasını iptal etmez; bu yüzden bu tuşlar basılıyken B yok sayılır. Ctrl her sistemde sayılır.
     */
    public static boolean isNarratorModifierDown(Minecraft mc) {
        // 26.3: SDL — isKeyDown(tuş) (pencere parametresi yok), Super tuşları KEY_LGUI/KEY_RGUI adını aldı
        //? if >=26.3 {
        /*boolean ctrl = InputConstants.isKeyDown(InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
        boolean cmd = InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY
                && (InputConstants.isKeyDown(InputConstants.KEY_LGUI) || InputConstants.isKeyDown(InputConstants.KEY_RGUI));
        *///?} else {
        Window w = mc.getWindow();
        boolean ctrl = InputConstants.isKeyDown(w, InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(w, InputConstants.KEY_RCONTROL);
        // 1.21.9: InputQuirks — macOS'ta düzenleme kısayolları Cmd ile
        boolean cmd = InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY
                && (InputConstants.isKeyDown(w, InputConstants.KEY_LSUPER) || InputConstants.isKeyDown(w, InputConstants.KEY_RSUPER));
        //?}
        return ctrl || cmd;
    }

    // 1.21.9: tuş kategorisi KeyMapping.Category nesnesi oldu (önceden düz dil anahtarı).
    // Her iki biçimde de dil anahtarı "key.category.ekrandabuyuler.main".
    //? if >=1.21.9 {
    private static KeyMapping.Category category;
    //?} else {
    /*private static final String category = "key.category." + EkrandaBuyuler.MOD_ID + ".main";
    *///?}

    /** Mod tuşu oluşturur. Ad = dil anahtarı ("key.ekrandabuyuler.…"). */
    public static KeyMapping keyMapping(String name, int keyCode) {
        //? if >=1.21.9 {
        if (category == null) {
            category = KeyMapping.Category.register(id("main"));
        }
        //?}
        // 26.3: InputConstants.Type.KEYSYM → KEYBOARD (SDL'e geçiş)
        //? if >=26.3 {
        /*InputConstants.Type type = InputConstants.Type.KEYBOARD;
        *///?} else {
        InputConstants.Type type = InputConstants.Type.KEYSYM;
        //?}
        return new KeyMapping("key." + EkrandaBuyuler.MOD_ID + "." + name, type, keyCode, category);
    }
}
