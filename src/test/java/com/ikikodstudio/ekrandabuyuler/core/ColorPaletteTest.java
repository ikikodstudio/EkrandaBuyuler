package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ColorPaletteTest {
    @Test
    void onHazirRenkHepsiFarkli() {
        assertEquals(10, ColorPalette.values().length);
        Set<Integer> rgbs = new HashSet<>();
        for (ColorPalette c : ColorPalette.values()) rgbs.add(c.rgb);
        assertEquals(10, rgbs.size());
    }

    @Test
    void sonrakiRenkDoner() {
        assertEquals(ColorPalette.WHITE, ColorPalette.next(ColorPalette.LIGHT_GRAY.rgb));
        assertEquals(ColorPalette.LIGHT_GRAY, ColorPalette.next(ColorPalette.GREEN.rgb)); // sondan başa
    }

    @Test
    void serbestRenktenListeninBasina() {
        assertNull(ColorPalette.of(0x123456));
        assertEquals(ColorPalette.LIGHT_GRAY, ColorPalette.next(0x123456));
    }

    @Test
    void hexOkumaYazma() {
        assertEquals(0xF2C14E, ColorPalette.parse("#F2C14E").getAsInt());
        assertEquals(0xF2C14E, ColorPalette.parse("#f2c14e").getAsInt());
        assertEquals("#00FF0A", ColorPalette.format(0x00FF0A));
        assertTrue(ColorPalette.parse("F2C14E").isEmpty());
        assertTrue(ColorPalette.parse("#F2C14").isEmpty());
        assertTrue(ColorPalette.parse("#GGGGGG").isEmpty());
        assertTrue(ColorPalette.parse(null).isEmpty());
    }

    @Test
    void dilAnahtari() {
        assertEquals("ekrandabuyuler.color.sky_blue", ColorPalette.SKY_BLUE.langKey());
    }

    @Test
    void koyulastirma() {
        assertEquals(0xB2B2B2, ColorPalette.dim(0xFFFFFF)); // 255 × 0,7 = 178
        assertEquals(0x000000, ColorPalette.dim(0x000000));
    }
}
