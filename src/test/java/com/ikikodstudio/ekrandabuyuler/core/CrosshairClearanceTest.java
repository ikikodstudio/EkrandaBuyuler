package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.ikikodstudio.ekrandabuyuler.core.CrosshairClearance.IndicatorMode;
import org.junit.jupiter.api.Test;

class CrosshairClearanceTest {
    @Test
    void varsayilanSarjCubugu() {
        assertEquals(15, CrosshairClearance.margin(IndicatorMode.CROSSHAIR, false, false));
    }

    @Test
    void buyukGostergeIcinDahaAsagi() {
        // 16×16 simge orta+9 … orta+25 → tavan orta+27
        assertEquals(27, CrosshairClearance.margin(IndicatorMode.CROSSHAIR, true, false));
    }

    @Test
    void gostergeKapaliYaDaKisayolCubugundaysaYalnizNisangah() {
        assertEquals(10, CrosshairClearance.margin(IndicatorMode.OFF, false, false));
        assertEquals(10, CrosshairClearance.margin(IndicatorMode.HOTBAR, true, false));
    }

    @Test
    void ekrandaEnvanterVarsaPanelinAltinda() {
        assertEquals(28, CrosshairClearance.margin(IndicatorMode.CROSSHAIR, false, true));
        assertEquals(28, CrosshairClearance.margin(IndicatorMode.CROSSHAIR, true, true));
        assertEquals(28, CrosshairClearance.margin(IndicatorMode.OFF, false, true));
    }

    @Test
    void tavanaSigan() {
        // 480×270: ad h−59 = 211; büyük gösterge varken tavan 135 + 27 = 162 → 4 satır
        assertEquals(4, LineLimiter.fittingLines(211, 135 + 27, 10));
        // Ekranda Envanter: 135 + 28 = 163 → 4 satır; 427×240 (ad 181): 120 + 28 = 148 → 3 satır
        assertEquals(4, LineLimiter.fittingLines(211, 163, 10));
        assertEquals(3, LineLimiter.fittingLines(181, 148, 10));
    }
}
