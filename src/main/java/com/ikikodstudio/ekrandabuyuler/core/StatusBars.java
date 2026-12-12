package com.ikikodstudio.ekrandabuyuler.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Kısayol çubuğunun üstündeki durum çubuklarının yeri (vanilya 26.2 Hud formülleri, Minecraft'tan bağımsız).
 * Sol sütun: kalpler (emilimle birden çok sıra) + zırh. Sağ sütun: yiyecek ya da binek canı + hava kabarcıkları.
 * Sütunlar ekran ortasından 10 ile 91 px uzakta; ortada 20 px'lik boşluk var.
 *
 * @param playerBars    oyuncu çubukları çiziliyor mu (vanilya: gameMode.canHurtPlayer(); yaratıcıda yok)
 * @param maxHealth     en çok can (öznitelik)
 * @param health        şu anki can
 * @param absorption    emilim
 * @param armor         zırh değeri (0 ise zırh sırası yok)
 * @param airVisible    hava kabarcıkları görünüyor mu (göz suda ya da hava dolu değil)
 * @param vehicleHearts binek canı (kalp sayısı, en çok 30; binek yoksa 0)
 */
public record StatusBars(boolean playerBars, float maxHealth, float health, float absorption, int armor,
        boolean airVisible, int vehicleHearts) {
    /** Çubuk yok (ör. yaratıcı kip, binek yok). */
    public static final StatusBars NONE = new StatusBars(false, 20, 20, 0, 0, false, 0);
    /** Sütun yoksa "üst kenar" olarak kullanılır. */
    public static final int NO_COLUMN = Integer.MAX_VALUE;
    /** Ortadaki boşluğun yarısı ve sütunun dış kenarı (ortadan px). */
    public static final int GAP_HALF = 10;
    public static final int OUTER = 91;

    /** Kalp sırası: ⌈(en çok can + emilim) / 2 / 10⌉. */
    public int heartRows() {
        float max = Math.max(maxHealth, (float) Math.ceil(health));
        int absorb = (int) Math.ceil(absorption);
        return (int) Math.ceil((max + absorb) / 2.0f / 10.0f);
    }

    /** Sıra aralığı: max(10 − (sıra − 2), 3). */
    public int heartRowHeight() {
        return Math.max(10 - (heartRows() - 2), 3);
    }

    public int vehicleRows() {
        return (int) Math.ceil(vehicleHearts / 10.0);
    }

    /** Sol sütunun (kalpler/zırh) üst kenarı; yoksa {@link #NO_COLUMN}. */
    public int leftTop(int guiHeight) {
        if (!playerBars) return NO_COLUMN;
        int heartsTop = guiHeight - 39 - (heartRows() - 1) * heartRowHeight();
        return armor > 0 ? heartsTop - 10 : heartsTop;
    }

    /** Sağ sütunun (yiyecek/binek canı/hava) üst kenarı; yoksa {@link #NO_COLUMN}. */
    public int rightTop(int guiHeight) {
        int base = guiHeight - 39;
        int vehicle = vehicleRows();
        // Binek canı yiyeceğin yerine, alttan yukarı 10'ar px sıralar (oyuncu çubukları olmasa da çizilir)
        int top = vehicle > 0 ? base - (vehicle - 1) * 10 : (playerBars ? base : NO_COLUMN);
        if (playerBars && airVisible) top = Math.min(top, base - 10 - Math.max(vehicle - 1, 0) * 10);
        return top;
    }

    /**
     * Sütunlar engel kutusu olarak (core/BlockFit): sol [orta−91, orta−10), sağ [orta+10, orta+91), üst kenardan
     * ekranın altına kadar. Sütun yoksa kutu da yok.
     */
    public List<BlockFit.Box> columns(int guiWidth, int guiHeight) {
        int center = guiWidth / 2;
        List<BlockFit.Box> out = new ArrayList<>(2);
        int left = leftTop(guiHeight);
        if (left != NO_COLUMN) out.add(new BlockFit.Box(center - OUTER, left, center - GAP_HALF, guiHeight));
        int right = rightTop(guiHeight);
        if (right != NO_COLUMN) out.add(new BlockFit.Box(center + GAP_HALF, right, center + OUTER, guiHeight));
        return out;
    }
}
