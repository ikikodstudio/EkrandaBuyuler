package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.ikikodstudio.ekrandabuyuler.core.CrosshairClearance.IndicatorMode;
import org.junit.jupiter.api.Test;

class CrosshairClearanceTest {
    @Test
    void varsayilanSarjCubugu() {
        assertEquals(15, CrosshairClearance.margin(IndicatorMode.CROSSHAIR, false));
    }

    @Test
    void buyukGostergeIcinDahaAsagi() {
        // 16×16 simge orta+9 … orta+25 → tavan orta+27
        assertEquals(27, CrosshairClearance.margin(IndicatorMode.CROSSHAIR, true));
    }

    @Test
    void gostergeKapaliYaDaKisayolCubugundaysaYalnizNisangah() {
        assertEquals(10, CrosshairClearance.margin(IndicatorMode.OFF, false));
        assertEquals(10, CrosshairClearance.margin(IndicatorMode.HOTBAR, true));
    }

    @Test
    void tavanaSigan() {
        // 427×240, satır 9 px: ad 181; şarj çubuğu payıyla tavan 135 → 5 satır, büyük göstergede 147 → 3 satır
        assertEquals(5, LineLimiter.fittingLines(181, 120 + 15, 9));
        assertEquals(3, LineLimiter.fittingLines(181, 120 + 27, 9));
        // 480×270: ad 211; büyük göstergede tavan 162 → 5 satır
        assertEquals(5, LineLimiter.fittingLines(211, 135 + 27, 9));
    }
}
