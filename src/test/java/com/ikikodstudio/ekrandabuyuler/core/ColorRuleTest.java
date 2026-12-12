package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ColorRuleTest {
    @Test
    void lanetHerZamanLanet() {
        assertEquals(ColorRule.CURSE, ColorRule.classify(true, 1, 1));
        // Lanet önceliklidir (en yüksek seviyede olsa bile)
        assertEquals(ColorRule.CURSE, ColorRule.classify(true, 3, 3));
    }

    @Test
    void enYuksekSeviye() {
        assertEquals(ColorRule.MAX_LEVEL, ColorRule.classify(false, 5, 5)); // Keskinlik V
        assertEquals(ColorRule.MAX_LEVEL, ColorRule.classify(false, 3, 3)); // Kırılmazlık III
    }

    @Test
    void asiriSeviyeDeEnYuksekSayilir() {
        assertEquals(ColorRule.MAX_LEVEL, ColorRule.classify(false, 10, 5)); // komutla Keskinlik X
    }

    @Test
    void altSeviyelerSade() {
        assertEquals(ColorRule.NORMAL, ColorRule.classify(false, 4, 5));
        assertEquals(ColorRule.NORMAL, ColorRule.classify(false, 1, 2));
    }

    @Test
    void tekSeviyeliBuyulerSadeKalir() {
        assertEquals(ColorRule.NORMAL, ColorRule.classify(false, 1, 1)); // Onarım, İpeksi Dokunuş
    }
}
