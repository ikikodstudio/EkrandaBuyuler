package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HighlightTimerTest {
    /** Test için basit eşya: tür + görünen ad. */
    record Stack(String item, String name) {
        static final Stack EMPTY = new Stack("air", "");

        boolean empty() {
            return this == EMPTY;
        }
    }

    private static HighlightTimer<Stack> timer() {
        return new HighlightTimer<>((a, b) -> a.item().equals(b.item()) && a.name().equals(b.name()));
    }

    private static void tick(HighlightTimer<Stack> t, Stack s) {
        t.tick(s, s.empty(), 1.0);
    }

    private static final Stack SWORD = new Stack("diamond_sword", "Elmas Kılıç");

    @Test
    void esyaDegisinceKirkTik() {
        HighlightTimer<Stack> t = timer();
        tick(t, SWORD);
        assertEquals(40, t.ticks());
    }

    @Test
    void ayniEsyadaAzalirSifirdaKalir() {
        HighlightTimer<Stack> t = timer();
        tick(t, SWORD);
        for (int i = 0; i < 39; i++) tick(t, SWORD);
        assertEquals(1, t.ticks());
        tick(t, SWORD);
        assertEquals(0, t.ticks());
        tick(t, SWORD);
        assertEquals(0, t.ticks());
    }

    @Test
    void ayniTurdeAyniAdliYeniYiginSifirlamaz() {
        // Vanilya yığın kimliğine değil tür + ada bakar (ör. dayanıklılığı değişen kılıç)
        HighlightTimer<Stack> t = timer();
        tick(t, SWORD);
        tick(t, new Stack("diamond_sword", "Elmas Kılıç"));
        assertEquals(39, t.ticks());
    }

    @Test
    void adDegisinceYenidenBaslar() {
        HighlightTimer<Stack> t = timer();
        tick(t, SWORD);
        for (int i = 0; i < 10; i++) tick(t, SWORD);
        tick(t, new Stack("diamond_sword", "Ejderha Dişi"));
        assertEquals(40, t.ticks());
    }

    @Test
    void bosElSifirlarSonraAyniEsyaYenidenBaslar() {
        HighlightTimer<Stack> t = timer();
        tick(t, SWORD);
        tick(t, Stack.EMPTY);
        assertEquals(0, t.ticks());
        tick(t, SWORD);
        assertEquals(40, t.ticks());
    }

    @Test
    void bildirimSuresiCarpani() {
        HighlightTimer<Stack> t = timer();
        t.tick(SWORD, false, 2.5);
        assertEquals(100, t.ticks());
        t.tick(new Stack("bow", "Yay"), false, 0.55);
        assertEquals(22, t.ticks()); // (int)(40 × 0,55) = 22
    }

    @Test
    void sifirlaIlkTikGibi() {
        HighlightTimer<Stack> t = timer();
        tick(t, SWORD);
        t.reset();
        assertEquals(0, t.ticks());
        tick(t, SWORD);
        assertEquals(40, t.ticks());
    }

    @Test
    void saydamlikFormulu() {
        assertEquals(255, HighlightTimer.alpha(40));
        assertEquals(255, HighlightTimer.alpha(10)); // 256 → 255
        assertEquals(230, HighlightTimer.alpha(9));
        assertEquals(128, HighlightTimer.alpha(5));
        assertEquals(25, HighlightTimer.alpha(1));
        assertEquals(0, HighlightTimer.alpha(0));
    }
}
