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
    void enAzBirBuyuYalnizcaDahaSatiriAsla() {
        // N=1 ya da hiç yer yok: yine de bir büyü + "+K daha"
        assertEquals(new LineLimiter.Result(1, 2), LineLimiter.limit(3, 1));
        assertEquals(new LineLimiter.Result(1, 6), LineLimiter.limit(7, 0));
        assertEquals(new LineLimiter.Result(1, 6), LineLimiter.limit(7, -2));
        assertEquals(new LineLimiter.Result(1, 0), LineLimiter.limit(1, 1));
        assertEquals(new LineLimiter.Result(1, 0), LineLimiter.limit(1, 0));
        // Hiçbir N için "yalnızca +K daha" yok
        for (int count = 1; count <= 12; count++) {
            for (int n = -1; n <= 11; n++) {
                assertTrue(LineLimiter.limit(count, n).shown() >= 1, count + " büyü, N=" + n);
            }
        }
    }

    @Test
    void buyuYoksaHicSatirYok() {
        assertEquals(LineLimiter.Result.NONE, LineLimiter.limit(0, 5));
        assertEquals(LineLimiter.Result.NONE, LineLimiter.limit(-1, 5));
        assertEquals(0, LineLimiter.Result.NONE.lineCount());
    }

    @Test
    void tavanaSigdirma() {
        // 427×240 arayüz: ad y=181, tavan = orta (120) + 15 = 135, satır 9 px → 5 satır
        assertEquals(5, LineLimiter.fittingLines(181, 135, 9));
        // 480×270 (1920×1080, otomatik ölçek 4): ad y=211, tavan 150 → 6 satır
        assertEquals(6, LineLimiter.fittingLines(211, 150, 9));
        // Ekranda Envanter'in envanter panelinin alt sırası doluyken tavan 120 + 26 + 4 = 150 → 3 satır
        assertEquals(3, LineLimiter.fittingLines(181, 150, 9));
        assertEquals(4, LineLimiter.fittingLines(181, 135, 10));
        assertEquals(0, LineLimiter.fittingLines(130, 130, 10));
        assertEquals(0, LineLimiter.fittingLines(100, 130, 10));
        assertEquals(0, LineLimiter.fittingLines(181, 130, 0));
    }

    @Test
    void tavanVeAyarBirlikte() {
        // Ayar 5, sığan 3 → 7 büyüden 2'si + "+5 daha"
        int lines = Math.min(5, LineLimiter.fittingLines(181, 150, 9));
        assertEquals(new LineLimiter.Result(2, 5), LineLimiter.limit(7, lines));
        // Hiç yer yok → yine 1 büyü + "+6 daha"
        assertEquals(new LineLimiter.Result(1, 6), LineLimiter.limit(7, Math.min(5, LineLimiter.fittingLines(160, 150, 9))));
    }
}
