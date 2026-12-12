package com.ikikodstudio.ekrandabuyuler.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ikikodstudio.ekrandabuyuler.core.ModSettings;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigStoreTest {
    @TempDir
    Path dir;

    @Test
    void dosyaYoksaVarsayilanlar() {
        ModSettings s = new ConfigStore(dir.resolve("yok.json")).load();
        assertTrue(s.enabled);
        assertEquals(5, s.maxLines);
    }

    @Test
    void kaydetVeGeriOku() throws Exception {
        Path f = dir.resolve("config/ekrandabuyuler.json");
        ConfigStore store = new ConfigStore(f);
        ModSettings s = ModSettings.defaults();
        s.enabled = false;
        s.maxLines = 8;
        s.curseColor = "#B48CFF";
        store.save(s);

        ModSettings r = store.load();
        assertFalse(r.enabled);
        assertEquals(8, r.maxLines);
        assertEquals("#B48CFF", r.curseColor);
        assertFalse(Files.exists(dir.resolve("config/ekrandabuyuler.json.tmp")));
        // Dosya elle okunabilir JSON
        String json = Files.readString(f);
        assertTrue(json.contains("\"maxLines\": 8"), json);
        assertTrue(json.contains("\"curseColor\": \"#B48CFF\""), json);
    }

    @Test
    void bozukDosyaYedeklenirVeVarsayilanaDonulur() throws Exception {
        Path f = dir.resolve("ekrandabuyuler.json");
        Files.writeString(f, "{ bu json değil");
        ModSettings s = new ConfigStore(f).load();
        assertEquals(5, s.maxLines);
        assertTrue(Files.exists(dir.resolve("ekrandabuyuler.json.bozuk")));
    }

    @Test
    void eksikAlanlarVarsayilanlaDolarGecersizlerDuzeltilir() throws Exception {
        Path f = dir.resolve("ekrandabuyuler.json");
        Files.writeString(f, "{\"maxLines\": 42, \"normalColor\": \"kırmızı\", \"maxLevelColor\": \"#123abc\"}");
        ModSettings s = new ConfigStore(f).load();
        assertTrue(s.enabled);
        assertEquals(10, s.maxLines);
        assertEquals("#C9CCD6", s.normalColor);
        assertEquals("#123ABC", s.maxLevelColor);
        assertEquals("#FF5C5C", s.curseColor);
    }

    @Test
    void bosDosyaVarsayilan() throws Exception {
        Path f = dir.resolve("ekrandabuyuler.json");
        Files.writeString(f, "");
        assertEquals(5, new ConfigStore(f).load().maxLines);
    }
}
