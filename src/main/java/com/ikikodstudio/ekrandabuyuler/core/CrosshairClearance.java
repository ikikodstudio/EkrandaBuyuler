package com.ikikodstudio.ekrandabuyuler.core;

/**
 * Büyü bloğunun ekran ortasından en az ne kadar aşağıda kalacağı (tavan = orta + bu değer).
 * Vanilya 26.2: nişangâh 15×15 ortada (orta+7'ye kadar); saldırı göstergesi "nişangâh" kipinde orta+9'dan başlar:
 * şarj çubuğu 16×4 (orta+13'e kadar), canlıya bakarken tam şarjda büyük simge 16×16 (orta+25'e kadar).
 * Ekranda Envanter'in envanter paneli (160×52) ortada: orta+26'ya kadar. Her durumda 2 px boşluk bırakılır.
 */
public final class CrosshairClearance {
    /** Vanilya ayarı "Saldırı göstergesi". */
    public enum IndicatorMode { OFF, CROSSHAIR, HOTBAR }

    public static final int CROSSHAIR_ONLY = 10;
    public static final int ATTACK_BAR = 15;
    public static final int ATTACK_FULL = 27;
    public static final int INVENTORY_PANEL = 28;

    private CrosshairClearance() {}

    /**
     * @param fullIndicator büyük (16×16) gösterge şu an çiziliyor mu
     * @param inventoryPanel Ekranda Envanter yüklü (envanter paneli ortada olabilir)
     */
    public static int margin(IndicatorMode mode, boolean fullIndicator, boolean inventoryPanel) {
        int m = switch (mode) {
            case CROSSHAIR -> fullIndicator ? ATTACK_FULL : ATTACK_BAR;
            case OFF, HOTBAR -> CROSSHAIR_ONLY;
        };
        return inventoryPanel ? Math.max(m, INVENTORY_PANEL) : m;
    }
}
