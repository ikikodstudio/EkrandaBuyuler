package com.ikikodstudio.ekrandabuyuler.compat;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.core.BlockFit;
import com.ikikodstudio.ekrandabuyuler.core.ForeignPanels;
import com.ikikodstudio.ekrandabuyuler.core.InventoryArea;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;

/**
 * Ekranda Envanter'in o karede gerçekten çizdiği alanlar (engel kutusu olarak). Panellerin yeri, ölçeği ve açık/kapalı
 * durumu Ekranda Envanter'in kendi bildirdiği alanlardan gelir (yerleşim düzenleyiciyle taşınmışsa da doğru);
 * envanter panelinde yalnızca dolu yuvaların kapladığı alan sayılır (boş panel = serbest alan).
 * Okuma bozulursa (sınıf/alan değişmiş, hata) oyun çökmez: bir kez uyarı yazılır, panel yokmuş gibi sayılır.
 */
public final class InventoryModPanels {
    public static final InventoryModPanels NONE = new InventoryModPanels(null);
    static final String EE_CLASS = "com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter";
    /** Kısayol çubuğundan sonraki ilk ana envanter yuvası (Ekranda Envanter de bunları çizer). */
    private static final int FIRST_SLOT = 9;

    private final ForeignPanels source;

    private InventoryModPanels(ForeignPanels source) {
        this.source = source;
    }

    public static InventoryModPanels ekrandaEnvanter() {
        return of(EE_CLASS, "HUD", "lastRects", EkrandaBuyuler.LOGGER::warn);
    }

    /** Oyun testi bozuk okumayı da dener (ör. var olmayan sınıf ya da metot). */
    public static InventoryModPanels of(String className, String field, String method, Consumer<String> warn) {
        return new InventoryModPanels(new ForeignPanels(className, field, method, warn));
    }

    public boolean failed() {
        return source != null && source.failed();
    }

    public List<BlockFit.Box> boxes(Minecraft mc) {
        if (source == null || mc.player == null) return List.of();
        List<BlockFit.Box> out = new ArrayList<>();
        for (ForeignPanels.Panel p : source.read()) {
            if ("INVENTORY".equals(p.id())) {
                BlockFit.Box drawn = InventoryArea.drawnArea(p, occupied(mc.player.getInventory()));
                if (drawn != null) out.add(drawn);
            } else {
                out.add(new BlockFit.Box(p.x(), p.y(), p.x() + p.width(), p.y() + p.height()));
            }
        }
        return out;
    }

    private static boolean[] occupied(Inventory inventory) {
        boolean[] o = new boolean[InventoryArea.COLUMNS * InventoryArea.ROWS];
        for (int i = 0; i < o.length; i++) o[i] = !inventory.getItem(FIRST_SLOT + i).isEmpty();
        return o;
    }
}
