package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Eylem çubuğu yazısı engeli. Arayüz 480×270 (1920×1080, GUI 4): ad h−59 = 211, nişangâh tavanı 150, satır 9 px. */
class ActionBarTest {
    private static final int W = 480, H = 270, L = 9, NAME = 211, CEIL = 150;
    private static final int LEFT = 190, RIGHT = 290; // 100 px genişliğinde ortalı blok

    @Test
    void kutuVanilyaYerinde() {
        // 120 px yazı: x = 240 − 60 = 180; y = 270 − 68 − 4 = 198; arka plan 2 px; ekranın altına kadar
        assertEquals(new BlockFit.Box(178, 196, 302, 270), ActionBar.box(W, H, 120));
    }

    @Test
    void tekGenislikteVanilyaYuvarlamasi() {
        // −101/2 = −50 (sıfıra doğru): x = 190
        assertEquals(190 - 2, ActionBar.box(W, H, 101).left());
        assertEquals(190 + 101 + 2, ActionBar.box(W, H, 101).right());
    }

    @Test
    void yaziYokkenBlokNormalYerinde() {
        BlockFit.Result r = BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(), L);
        assertEquals(NAME, r.base());
        assertEquals(6, r.room());
    }

    @Test
    void yaziGorunurkenBlokUstuneKalkar() {
        BlockFit.Box bar = ActionBar.box(W, H, 150);
        BlockFit.Result r = BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(bar), L);
        // Taban yazının arka planının (196) 1 px üstüne: 196 − 9 − 1 = 186; en alt satır 186–195, yazıya değmez
        assertEquals(186, r.base());
        assertTrue(r.base() + L <= bar.top(), "en alt satır yazının üstünde kalmalı");
        assertEquals(4, r.room());
    }

    @Test
    void durumCubuklariVeYaziBirlikte() {
        // Zırh + 3 kalp sırası (sol sütun h−67 = 203) ve binek canı (sağ sütun h−59): yazı (196) daha yüksekte → o belirler
        List<BlockFit.Box> obstacles = new ArrayList<>();
        obstacles.add(new BlockFit.Box(W / 2 - 91, 203, W / 2 - 10, H));
        obstacles.add(new BlockFit.Box(W / 2 + 10, 211, W / 2 + 91, H));
        obstacles.add(ActionBar.box(W, H, 150));
        BlockFit.Result r = BlockFit.place(NAME, CEIL, 150, 330, obstacles, L);
        assertEquals(186, r.base());
    }

    @Test
    void yerYoksaEnAzBirBuyuKuraliIcinOdaSifir() {
        // Küçük arayüz + büyük saldırı göstergesi gibi alçak tavan: oda 0 → LineLimiter en az 1 büyü gösterir
        BlockFit.Result r = BlockFit.place(NAME, 180, LEFT, RIGHT, List.of(ActionBar.box(W, H, 150)), L);
        assertEquals(0, r.room());
        LineLimiter.Result shown = LineLimiter.limit(7, Math.max(1, r.room()));
        assertEquals(1, shown.shown());
        assertTrue(shown.hasMoreLine());
    }
}
