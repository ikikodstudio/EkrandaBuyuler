package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class EnchantmentOrderTest {
    @Test
    void lanetlerEnUsteGecerSiraKorunur() {
        List<String> in = List.of("keskinlik", "lanet_yokolma", "onarim", "lanet_baglanma", "ganimet");
        List<String> out = EnchantmentOrder.cursesFirst(in, s -> s.startsWith("lanet"));
        assertEquals(List.of("lanet_yokolma", "lanet_baglanma", "keskinlik", "onarim", "ganimet"), out);
    }

    @Test
    void lanetYoksaAyniSira() {
        List<String> in = List.of("a", "b", "c");
        assertEquals(in, EnchantmentOrder.cursesFirst(in, s -> false));
    }

    @Test
    void lanetSinirinAltindaGizlenmez() {
        // 7 büyü (sonuncusu lanet), N=5 → lanet görünen 4 satırın ilki
        List<String> in = List.of("b1", "b2", "b3", "b4", "b5", "b6", "lanet");
        List<String> ordered = EnchantmentOrder.cursesFirst(in, s -> s.equals("lanet"));
        LineLimiter.Result r = LineLimiter.limit(ordered.size(), 5);
        assertEquals(List.of("lanet", "b1", "b2", "b3"), ordered.subList(0, r.shown()));
        assertEquals(3, r.hidden());
    }
}
