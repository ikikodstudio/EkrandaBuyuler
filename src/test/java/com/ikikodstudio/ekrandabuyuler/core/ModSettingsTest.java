package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModSettingsTest {
    @Test
    void varsayilanlar() {
        ModSettings s = ModSettings.defaults();
        assertTrue(s.enabled);
        assertEquals(5, s.maxLines);
        assertEquals(ColorPalette.LIGHT_GRAY.rgb, s.rgb(ColorRule.NORMAL));
        assertEquals(ColorPalette.GOLD.rgb, s.rgb(ColorRule.MAX_LEVEL));
        assertEquals(ColorPalette.RED.rgb, s.rgb(ColorRule.CURSE));
    }

    @Test
    void satirSayisiSinirlanir() {
        ModSettings s = ModSettings.defaults();
        s.maxLines = 0;
        assertEquals(1, s.sanitize().maxLines);
        s.maxLines = 99;
        assertEquals(10, s.sanitize().maxLines);
    }

    @Test
    void gecersizRenkVarsayilanaDoner() {
        ModSettings s = ModSettings.defaults();
        s.normalColor = "mavi";
        s.curseColor = null;
        s.maxLevelColor = "#abcdef";
        s.sanitize();
        assertEquals("#C9CCD6", s.normalColor);
        assertEquals("#FF5C5C", s.curseColor);
        assertEquals("#ABCDEF", s.maxLevelColor); // serbest renk korunur, büyük harfe çevrilir
    }

    @Test
    void renkAyarla() {
        ModSettings s = ModSettings.defaults();
        s.setRgb(ColorRule.CURSE, ColorPalette.PURPLE.rgb);
        assertEquals("#B48CFF", s.curseColor);
        assertEquals(ColorPalette.PURPLE.rgb, s.rgb(ColorRule.CURSE));
    }

    @Test
    void dahaSatiriSadeRenginKoyusu() {
        ModSettings s = ModSettings.defaults();
        assertEquals(ColorPalette.dim(ColorPalette.LIGHT_GRAY.rgb), s.moreRgb());
    }
}
