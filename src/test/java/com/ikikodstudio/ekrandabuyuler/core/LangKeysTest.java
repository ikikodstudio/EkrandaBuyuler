package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Koddan üretilen dil anahtarları (hazır renk adları) iki dil dosyasında da var mı? */
class LangKeysTest {
    private static JsonObject lang(String code) throws Exception {
        var in = LangKeysTest.class.getResourceAsStream("/assets/ekrandabuyuler/lang/" + code + ".json");
        assertNotNull(in, code + ".json bulunamadı");
        try (var r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(r).getAsJsonObject();
        }
    }

    @Test
    void hazirRenkAdlariIkiDildeDeVar() throws Exception {
        for (String code : new String[] {"tr_tr", "en_us"}) {
            JsonObject l = lang(code);
            for (ColorPalette c : ColorPalette.values()) {
                assertTrue(l.has(c.langKey()), code + " içinde eksik: " + c.langKey());
            }
            assertTrue(l.has("ekrandabuyuler.color.custom"), code + " içinde eksik: ekrandabuyuler.color.custom");
            assertTrue(l.has("ekrandabuyuler.more"), code + " içinde eksik: ekrandabuyuler.more");
        }
    }
}
