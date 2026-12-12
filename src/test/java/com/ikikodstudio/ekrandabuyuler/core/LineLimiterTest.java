package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LineLimiterTest {
    @Test
    void yediBuyuBesSatir_dortBuyuArtiUcDaha() {
        LineLimiter.Result r = LineLimiter.limit(7, 5);
        assertEquals(4, r.shown());
        assertEquals(3, r.hidden());
        assertTrue(r.hasMoreLine());
        assertEquals(5, r.lineCount());
    }

    @Test
    void tamSinirdaHepsiGosterilir() {
        LineLimiter.Result r = LineLimiter.limit(5, 5);
        assertEquals(5, r.shown());
        assertFalse(r.hasMoreLine());
        assertEquals(5, r.lineCount());
    }

    @Test
    void siniraAltindaHepsi() {
        assertEquals(new LineLimiter.Result(3, 0), LineLimiter.limit(3, 5));
    }

    @Test
    void birFazlasiIkiSatirGizler() {
        // 6 büyü, N=5: 4 büyü + "+2 daha" (5. büyü "+K daha" satırına yer açar)
        assertEquals(new LineLimiter.Result(4, 2), LineLimiter.limit(6, 5));
    }

    @Test
    void tekSatirdaYalnizcaDahaSatiri() {
        LineLimiter.Result r = LineLimiter.limit(3, 1);
        assertEquals(0, r.shown());
        assertEquals(3, r.hidden());
        assertEquals(1, r.lineCount());
        assertEquals(new LineLimiter.Result(1, 0), LineLimiter.limit(1, 1));
    }

    @Test
    void buyuYoksaYaDaYerYoksaHicSatirYok() {
        assertEquals(LineLimiter.Result.NONE, LineLimiter.limit(0, 5));
        assertEquals(LineLimiter.Result.NONE, LineLimiter.limit(4, 0));
        assertEquals(LineLimiter.Result.NONE, LineLimiter.limit(4, -2));
        assertEquals(0, LineLimiter.Result.NONE.lineCount());
    }

    @Test
    void tavanaSigdirma() {
        // 427×240 arayüz: ad y=181, tavan = orta (120) + 10 = 130, satır 10 px → 5 satır
        assertEquals(5, LineLimiter.fittingLines(181, 130, 10));
        // Ekranda Envanter yüklüyken tavan = 120 + 28 = 148 → 3 satır
        assertEquals(3, LineLimiter.fittingLines(181, 148, 10));
        assertEquals(0, LineLimiter.fittingLines(130, 130, 10));
        assertEquals(0, LineLimiter.fittingLines(100, 130, 10));
        assertEquals(0, LineLimiter.fittingLines(181, 130, 0));
    }

    @Test
    void tavanVeAyarBirlikte() {
        // Ayar 5, sığan 3 → 7 büyüden 2'si + "+5 daha"
        int lines = Math.min(5, LineLimiter.fittingLines(181, 148, 10));
        assertEquals(new LineLimiter.Result(2, 5), LineLimiter.limit(7, lines));
    }
}
