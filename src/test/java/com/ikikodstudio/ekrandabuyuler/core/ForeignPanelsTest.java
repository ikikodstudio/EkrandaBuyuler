package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Başka modun panel bilgisini adıyla okuma: biçim değişir ya da hata olursa çökme yok, bir kez uyarı, boş liste. */
class ForeignPanelsTest {
    public enum FakeId { INVENTORY, EFFECTS }

    public record FakeRect(FakeId id, int x, int y, int width, int height, boolean placeholder) {}

    public static final class FakeHud {
        public final List<FakeRect> rects = new ArrayList<>();
        public boolean explode;

        public List<FakeRect> lastRects() {
            if (explode) throw new IllegalStateException("bozuk");
            return List.copyOf(rects);
        }
    }

    public static final class FakeMod {
        public static final FakeHud HUD = new FakeHud();
    }

    public static final class OldMod {
        public static final Object HUD = new Object(); // lastRects yok
    }

    private static ForeignPanels reader(String className, List<String> warnings) {
        return new ForeignPanels(className, "HUD", "lastRects", warnings::add);
    }

    @Test
    void panelleriOkurYerTutuculariAtlar() {
        FakeMod.HUD.explode = false;
        FakeMod.HUD.rects.clear();
        FakeMod.HUD.rects.add(new FakeRect(FakeId.INVENTORY, 133, 94, 160, 52, false));
        FakeMod.HUD.rects.add(new FakeRect(FakeId.EFFECTS, 4, 4, 80, 16, true));
        List<String> warnings = new ArrayList<>();
        ForeignPanels r = reader(FakeMod.class.getName(), warnings);
        assertEquals(List.of(new ForeignPanels.Panel("INVENTORY", 133, 94, 160, 52)), r.read());
        assertFalse(r.failed());
        assertTrue(warnings.isEmpty());
    }

    @Test
    void sinifYoksaBirKezUyariVeBosListe() {
        List<String> warnings = new ArrayList<>();
        ForeignPanels r = reader("com.ikikodstudio.ekrandaenvanter.YokBoyleSinif", warnings);
        for (int i = 0; i < 5; i++) assertEquals(List.of(), r.read());
        assertTrue(r.failed());
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("YokBoyleSinif"));
    }

    @Test
    void alanYaDaMetotYoksaBosListe() {
        List<String> warnings = new ArrayList<>();
        assertEquals(List.of(), new ForeignPanels(FakeMod.class.getName(), "YOK", "lastRects", warnings::add).read());
        assertEquals(List.of(), reader(OldMod.class.getName(), warnings).read());
        assertEquals(2, warnings.size());
    }

    @Test
    void metotHataVerirseBosListe() {
        FakeMod.HUD.explode = true;
        List<String> warnings = new ArrayList<>();
        ForeignPanels r = reader(FakeMod.class.getName(), warnings);
        assertEquals(List.of(), r.read());
        FakeMod.HUD.explode = false;
        assertEquals(List.of(), r.read()); // bir kez bozulunca kapalı kalır
        assertEquals(1, warnings.size());
    }

    @Test
    void ogeBicimiDegisirseBosListe() {
        // Öğede beklenen erişimciler yok (ör. sürüm değişikliği)
        FakeMod.HUD.explode = false;
        FakeMod.HUD.rects.clear();
        List<String> warnings = new ArrayList<>();
        ForeignPanels r = new ForeignPanels(ForeignPanelsTest.class.getName() + "$WrongMod", "HUD", "lastRects", warnings::add);
        assertEquals(List.of(), r.read());
        assertEquals(1, warnings.size());
    }

    public static final class WrongMod {
        public static final WrongHud HUD = new WrongHud();
    }

    public static final class WrongHud {
        public List<String> lastRects() {
            return List.of("x");
        }
    }
}
