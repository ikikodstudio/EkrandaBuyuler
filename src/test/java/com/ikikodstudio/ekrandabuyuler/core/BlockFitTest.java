package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.ikikodstudio.ekrandabuyuler.core.BlockFit.Box;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Arayüz 427×240 (kullanıcının 1708×960 penceresi): orta 213/120, ad 181, nişangâh tavanı 135, satır 9 px. */
class BlockFitTest {
    private static final int W = 427, H = 240, L = 9, NAME = 181, CEIL = 135;
    private static final int LEFT = 163, RIGHT = 263; // 100 px genişliğinde ortalı blok

    /** Ekranda Envanter'in varsayılan envanter paneli: ortada 160×52 → (133, 94). */
    private static final ForeignPanels.Panel PANEL = new ForeignPanels.Panel("INVENTORY", 133, 94, 160, 52);

    private static boolean[] rows(boolean top, boolean middle, boolean bottom) {
        boolean[] o = new boolean[27];
        for (int c = 0; c < 9; c++) {
            o[c] = top;
            o[9 + c] = middle;
            o[18 + c] = bottom;
        }
        return o;
    }

    @Test
    void engelYoksaNisangahTavani() {
        BlockFit.Result r = BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(), L);
        assertEquals(new BlockFit.Result(NAME, CEIL, 5), r);
    }

    @Test
    void bosEnvanterPaneliSerbestAlan() {
        // Hata: panel boşken de kaçılıyordu (3 satır). Boş panel çizilmez → engel yok → 5 satır
        Box drawn = InventoryArea.drawnArea(PANEL, new boolean[27]);
        assertEquals(null, drawn);
        assertEquals(5, BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(), L).room());
    }

    @Test
    void doluEnvanterPanelininAltinda() {
        // Alt sıra dolu: çizilen alan 94 … 94 + 54 = 148 → tavan 150 → 3 satır
        Box drawn = InventoryArea.drawnArea(PANEL, rows(true, true, true));
        assertEquals(new Box(133, 94, 133 + 162, 148), drawn);
        BlockFit.Result r = BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(drawn), L);
        assertEquals(150, r.ceiling());
        assertEquals(3, r.room());
    }

    @Test
    void yalnizUstSiraDoluysaDahaFazlaYer() {
        // Yalnız üst sıra: çizilen alan 94 … 112 → tavan nişangâhınki (135) kalır
        Box drawn = InventoryArea.drawnArea(PANEL, rows(true, false, false));
        assertEquals(112, drawn.bottom());
        assertEquals(5, BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(drawn), L).room());
    }

    @Test
    void yanlardakiYuvalarBloguEtkilemez() {
        // Yalnızca en sol sütundaki yuvalar dolu: alan x 133 … 151, blok 163'ten başlıyor → engel değil
        boolean[] o = new boolean[27];
        o[0] = o[9] = o[18] = true;
        Box drawn = InventoryArea.drawnArea(PANEL, o);
        assertEquals(new Box(133, 94, 151, 148), drawn);
        assertEquals(5, BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(drawn), L).room());
    }

    @Test
    void tasinmisVeOlceklenmisPanel() {
        // Yerleşim düzenleyiciyle sağ üste taşınmış: blokla yatayda kesişmiyor → yer serbest
        ForeignPanels.Panel moved = new ForeignPanels.Panel("INVENTORY", 253, 24, 160, 52);
        Box far = InventoryArea.drawnArea(moved, rows(true, true, true));
        assertEquals(5, BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(far), L).room());
        // %150 ölçek (240×78) ortada: alt kenar 81 + ceil(54×1,5) = 162
        ForeignPanels.Panel big = new ForeignPanels.Panel("INVENTORY", 93, 81, 240, 78);
        Box drawn = InventoryArea.drawnArea(big, rows(true, true, true));
        assertEquals(162, drawn.bottom());
        assertEquals(new BlockFit.Result(NAME, 164, 1), BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(drawn), L));
    }

    @Test
    void adinHizasinaTasinmisPanelinUstuneKalkar() {
        // Panel kısayol çubuğunun hemen üstüne taşınmış (y 150 … 204): blok onun üstüne kalkar
        ForeignPanels.Panel low = new ForeignPanels.Panel("INVENTORY", 133, 150, 160, 52);
        Box drawn = InventoryArea.drawnArea(low, rows(true, true, true));
        BlockFit.Result r = BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(drawn), L);
        assertEquals(150 - L - 1, r.base());
        assertEquals(0, r.room()); // yer yok; LineLimiter yine 1 büyü + "+K daha" gösterir
    }

    @Test
    void durumCubuguVePanelBirlikte() {
        // Senaryo (d): zırh + 3 kalp sırası (sol sütun h−67 = 173) + dolu envanter: taban 163, tavan 150 → 1 satır
        StatusBars bars = new StatusBars(true, 20, 20, 40, 20, false, 0);
        Box drawn = InventoryArea.drawnArea(PANEL, rows(true, true, true));
        List<Box> obstacles = new java.util.ArrayList<>(bars.columns(W, H));
        obstacles.add(drawn);
        BlockFit.Result r = BlockFit.place(NAME, CEIL, LEFT, RIGHT, obstacles, L);
        assertEquals(new BlockFit.Result(163, 150, 1), r);
        // (c): boş envanter → tavan 135 → 3 satır
        assertEquals(3, BlockFit.place(NAME, CEIL, LEFT, RIGHT, bars.columns(W, H), L).room());
    }

    @Test
    void altindakiEngelYokSayilir() {
        Box below = new Box(0, NAME + L, W, H);
        assertEquals(new BlockFit.Result(NAME, CEIL, 5), BlockFit.place(NAME, CEIL, LEFT, RIGHT, List.of(below), L));
    }

    @Test
    void tabanKalkincaEngellerYenidenDegerlendirilir() {
        // İlk engel tabanı 160'a kaldırır; ikinci engel (alt kenar 165) artık taban satırıyla çakışır → 140'a kalkar
        Box first = new Box(LEFT, 170, RIGHT, 200);
        Box second = new Box(LEFT, 150, RIGHT, 165);
        BlockFit.Result r = BlockFit.place(NAME, 100, LEFT, RIGHT, List.of(first, second), L);
        assertEquals(140, r.base());
    }
}
