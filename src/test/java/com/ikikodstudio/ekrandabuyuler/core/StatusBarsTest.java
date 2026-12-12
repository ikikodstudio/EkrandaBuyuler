package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Vanilya 26.2 Hud formülleriyle durum çubuklarının üst kenarları ve bloğun tabanı (BlockFit ile). Arayüz 480×270, satır 9 px. */
class StatusBarsTest {
    private static final int W = 480, H = 270, L = 9;
    private static final int NAME_Y = H - 59; // 211

    /** Bloğun tabanı: durum çubuğu sütunları engel, blok ortalı ve {@code width} genişliğinde. */
    private static int bottom(StatusBars b, int nameY, int width) {
        int left = (W - width) / 2;
        return BlockFit.place(nameY, 0, left, left + width, b.columns(W, H), L).base();
    }

    private static StatusBars bars(float absorption, int armor, boolean air, int vehicleHearts) {
        return new StatusBars(true, 20, 20, absorption, armor, air, vehicleHearts);
    }

    @Test
    void tekKalpSirasiZirhsiz() {
        StatusBars b = bars(0, 0, false, 0);
        assertEquals(1, b.heartRows());
        assertEquals(H - 39, b.leftTop(H));
        assertEquals(H - 39, b.rightTop(H));
        // Vanilya düzeni: ad h−59'da, kalpler h−39'da → blok yerinde kalır
        assertEquals(NAME_Y, bottom(b, NAME_Y, 120));
    }

    @Test
    void zirhVeKabarcikVanilyaAdinaDegmez() {
        StatusBars b = bars(0, 20, true, 0);
        assertEquals(H - 49, b.leftTop(H));
        assertEquals(H - 49, b.rightTop(H));
        assertEquals(NAME_Y, bottom(b, NAME_Y, 120)); // h−49 − 10 = h−59
    }

    @Test
    void emilimleUcSiraZirhYukarida() {
        // 08 görüntüsü: can 20 + emilim 40 → 3 sıra, sıra aralığı 9; kalpler h−39, h−48, h−57; zırh h−67
        StatusBars b = bars(40, 20, true, 0);
        assertEquals(3, b.heartRows());
        assertEquals(9, b.heartRowHeight());
        assertEquals(H - 67, b.leftTop(H));
        assertEquals(H - 49, b.rightTop(H));
        assertEquals(H - 77, bottom(b, NAME_Y, 120));
    }

    @Test
    void ikiSiraZirhsiz() {
        StatusBars b = bars(20, 0, false, 0); // can 20 + emilim 20 → 2 sıra, aralık 10
        assertEquals(2, b.heartRows());
        assertEquals(10, b.heartRowHeight());
        assertEquals(H - 49, b.leftTop(H));
    }

    @Test
    void cokSiradaAralikEnAzUc() {
        StatusBars b = new StatusBars(true, 20, 20, 2000, 0, false, 0); // ~51 sıra
        assertEquals(3, b.heartRowHeight());
    }

    @Test
    void dardaSatirOrtadakiBosluktaKalir() {
        // 20 px'ten dar blok sütunlara değmez; taban değişmez
        StatusBars b = bars(40, 20, true, 0);
        assertEquals(NAME_Y, bottom(b, NAME_Y, 20));
        assertEquals(H - 77, bottom(b, NAME_Y, 22));
    }

    @Test
    void binekCaniVeKabarcik() {
        // At: 15 kalp → 2 sıra (h−39, h−49), yiyecek yok; kabarcıklar binek canının üstünde (h−59)
        StatusBars b = bars(0, 0, true, 15);
        assertEquals(2, b.vehicleRows());
        assertEquals(H - 59, b.rightTop(H));
        assertEquals(H - 69, bottom(b, NAME_Y, 120));
        assertEquals(H - 49, bars(0, 0, false, 15).rightTop(H));
    }

    @Test
    void yaraticidaCubukYok() {
        assertEquals(StatusBars.NO_COLUMN, StatusBars.NONE.leftTop(H));
        assertEquals(StatusBars.NO_COLUMN, StatusBars.NONE.rightTop(H));
        assertEquals(NAME_Y + 14, bottom(StatusBars.NONE, NAME_Y + 14, 120));
        // Yaratıcıda binek canı yine çizilir
        StatusBars horse = new StatusBars(false, 20, 20, 0, 0, false, 15);
        assertEquals(H - 49, horse.rightTop(H));
        assertEquals(StatusBars.NO_COLUMN, horse.leftTop(H));
    }
}
