package com.ikikodstudio.ekrandabuyuler.core;

/** Ayar modeli; config/ekrandabuyuler.json ile birebir (Gson). Alanlar dosyadaki anahtarlardır. */
public final class ModSettings {
    public static final int MIN_LINES = 1;
    public static final int MAX_LINES = 10;
    public static final int DEFAULT_LINES = 5;
    public static final int DEFAULT_NORMAL = ColorPalette.LIGHT_GRAY.rgb;
    public static final int DEFAULT_MAX_LEVEL = ColorPalette.GOLD.rgb;
    public static final int DEFAULT_CURSE = ColorPalette.RED.rgb;

    /** Büyü listesi açık mı */
    public boolean enabled = true;
    /** En fazla büyü satırı ("+K daha" dahil, ad hariç) */
    public int maxLines = DEFAULT_LINES;
    public String normalColor = ColorPalette.format(DEFAULT_NORMAL);
    public String maxLevelColor = ColorPalette.format(DEFAULT_MAX_LEVEL);
    public String curseColor = ColorPalette.format(DEFAULT_CURSE);

    public static ModSettings defaults() {
        return new ModSettings();
    }

    /** Dosyadan gelen değerleri sınırlar; geçersiz renk varsayılana döner. Aynı nesneyi döndürür. */
    public ModSettings sanitize() {
        maxLines = Math.clamp(maxLines, MIN_LINES, MAX_LINES);
        normalColor = ColorPalette.format(rgbOr(normalColor, DEFAULT_NORMAL));
        maxLevelColor = ColorPalette.format(rgbOr(maxLevelColor, DEFAULT_MAX_LEVEL));
        curseColor = ColorPalette.format(rgbOr(curseColor, DEFAULT_CURSE));
        return this;
    }

    /** Renk türünün 0xRRGGBB değeri. */
    public int rgb(ColorRule kind) {
        return switch (kind) {
            case CURSE -> rgbOr(curseColor, DEFAULT_CURSE);
            case MAX_LEVEL -> rgbOr(maxLevelColor, DEFAULT_MAX_LEVEL);
            case NORMAL -> rgbOr(normalColor, DEFAULT_NORMAL);
        };
    }

    public void setRgb(ColorRule kind, int rgb) {
        String hex = ColorPalette.format(rgb);
        switch (kind) {
            case CURSE -> curseColor = hex;
            case MAX_LEVEL -> maxLevelColor = hex;
            case NORMAL -> normalColor = hex;
        }
    }

    /** "+K daha" satırının rengi. */
    public int moreRgb() {
        return ColorPalette.dim(rgb(ColorRule.NORMAL));
    }

    private static int rgbOr(String hex, int fallback) {
        return ColorPalette.parse(hex).orElse(fallback);
    }
}
