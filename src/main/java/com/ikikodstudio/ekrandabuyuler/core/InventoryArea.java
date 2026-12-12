package com.ikikodstudio.ekrandabuyuler.core;

/**
 * Ekranda Envanter'in envanter panelinde gerçekten çizilen alan. Panel 9×3 yuva (yuva 18 px, simge 16 px; ölçeksiz
 * 160×52) ve yalnızca dolu yuvaları çizer; boş panel ekranda hiçbir şey göstermez. Adet yazısı ve gölgesi yuvanın
 * 18. pikseline kadar iner. Panelin yeri ve ölçeği Ekranda Envanter'in bildirdiği alandan gelir (taşınmışsa da doğru).
 */
public final class InventoryArea {
    private InventoryArea() {}

    public static final int COLUMNS = 9, ROWS = 3, SLOT = 18, SIZE_W = 160, SIZE_H = 52;

    /**
     * @param occupied 27 yuvanın dolu olup olmadığı (satır satır, sol üstten)
     * @return dolu yuvaları kapsayan kutu; hiç dolu yuva yoksa {@code null}
     */
    public static BlockFit.Box drawnArea(ForeignPanels.Panel panel, boolean[] occupied) {
        int minCol = COLUMNS, maxCol = -1, minRow = ROWS, maxRow = -1;
        for (int i = 0; i < Math.min(occupied.length, COLUMNS * ROWS); i++) {
            if (!occupied[i]) continue;
            int row = i / COLUMNS, col = i % COLUMNS;
            minCol = Math.min(minCol, col);
            maxCol = Math.max(maxCol, col);
            minRow = Math.min(minRow, row);
            maxRow = Math.max(maxRow, row);
        }
        if (maxRow < 0) return null;
        double sx = panel.width() / (double) SIZE_W, sy = panel.height() / (double) SIZE_H;
        return new BlockFit.Box(
                panel.x() + (int) Math.floor(minCol * SLOT * sx),
                panel.y() + (int) Math.floor(minRow * SLOT * sy),
                panel.x() + (int) Math.ceil((maxCol * SLOT + SLOT) * sx),
                panel.y() + (int) Math.ceil((maxRow * SLOT + SLOT) * sy));
    }
}
