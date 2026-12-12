package com.ikikodstudio.ekrandabuyuler.core;

import java.util.List;

/**
 * Büyü bloğunu ekrandaki engellere göre yerleştirir (Minecraft'tan bağımsız). Blok alttan vanilya adının yerine
 * dayanır ve yukarı büyür. Engel: durum çubuğu sütunları, başka modların gerçekten çizilen panel alanları.
 * Blokla yatayda kesişen her engel için:
 * - bloğun altındaysa yok sayılır;
 * - en alt satırın üstündeyse tavan olur (blok onun altında kalır);
 * - en alt satırla çakışıyorsa taban onun üstüne kalkar (vanilyada ad ile zırh sırası arasındaki 1 px boşlukla).
 * Taban değişince engeller yeniden değerlendirilir.
 */
public final class BlockFit {
    private BlockFit() {}

    /** Engel kutusu: sol/üst dahil, sağ/alt dahil değil (GUI pikseli). */
    public record Box(int left, int top, int right, int bottom) {
        boolean overlapsX(int l, int r) {
            return l < right && left < r;
        }
    }

    /**
     * @param base    en alt satırın y'si (yazının üst kenarı)
     * @param ceiling blok üstünün (kaymış adın) geçemeyeceği çizgi
     * @param room    ad ile taban arasına sığan büyü satırı sayısı
     */
    public record Result(int base, int ceiling, int room) {}

    /** Engelin altında bırakılan boşluk (tavan) ve üstünde bırakılan boşluk (taban). */
    public static final int GAP_BELOW_OBSTACLE = 2;
    public static final int GAP_ABOVE_OBSTACLE = 1;

    public static Result place(int base, int ceiling, int left, int right, List<Box> obstacles, int lineHeight) {
        int b = base;
        int c = ceiling;
        for (int pass = 0; pass <= obstacles.size(); pass++) {
            boolean moved = false;
            c = ceiling;
            for (Box o : obstacles) {
                if (!o.overlapsX(left, right) || o.top() >= b + lineHeight) continue;
                if (o.bottom() <= b) {
                    c = Math.max(c, o.bottom() + GAP_BELOW_OBSTACLE);
                } else {
                    int above = o.top() - lineHeight - GAP_ABOVE_OBSTACLE;
                    if (above < b) {
                        b = above;
                        moved = true;
                    }
                }
            }
            if (!moved) break;
        }
        return new Result(b, c, LineLimiter.fittingLines(b, c, lineHeight));
    }
}
