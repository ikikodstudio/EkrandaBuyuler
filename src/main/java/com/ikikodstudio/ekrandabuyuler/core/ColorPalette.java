package com.ikikodstudio.ekrandabuyuler.core;

import java.util.Locale;
import java.util.OptionalInt;

/**
 * Ayar ekranındaki hazır renkler (bizim paletimiz). Düğme bunlar arasında döner; serbest renk yalnızca
 * JSON'dan ("#RRGGBB") girilir. Ad = dil anahtarı "ekrandabuyuler.color.<küçük harf ad>".
 */
public enum ColorPalette {
    LIGHT_GRAY(0xC9CCD6),
    WHITE(0xFFFFFF),
    GOLD(0xF2C14E),
    ORANGE(0xFF9F43),
    RED(0xFF5C5C),
    PINK(0xFF7AC6),
    PURPLE(0xB48CFF),
    SKY_BLUE(0x5CC8FF),
    TURQUOISE(0x4FE0C0),
    GREEN(0x7BE07B);

    public final int rgb;

    ColorPalette(int rgb) {
        this.rgb = rgb;
    }

    public String langKey() {
        return "ekrandabuyuler.color." + name().toLowerCase(Locale.ROOT);
    }

    /** Hazır renk mi? (JSON'dan girilmiş serbest renkse null) */
    public static ColorPalette of(int rgb) {
        for (ColorPalette c : values()) if (c.rgb == (rgb & 0xFFFFFF)) return c;
        return null;
    }

    /** Düğmeye basınca sıradaki renk; serbest renkten listenin başına geçilir. */
    public static ColorPalette next(int rgb) {
        ColorPalette c = of(rgb);
        ColorPalette[] all = values();
        return c == null ? all[0] : all[(c.ordinal() + 1) % all.length];
    }

    /** "#RRGGBB" (büyük/küçük harf fark etmez) → 0xRRGGBB. Geçersizse boş. */
    public static OptionalInt parse(String hex) {
        if (hex == null || hex.length() != 7 || hex.charAt(0) != '#') return OptionalInt.empty();
        try {
            return OptionalInt.of(Integer.parseInt(hex.substring(1), 16));
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    public static String format(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    /** "+K daha" satırı: sade rengin koyulaştırılmışı (her kanal × 0,7). */
    public static int dim(int rgb) {
        int r = (rgb >> 16 & 0xFF) * 7 / 10, g = (rgb >> 8 & 0xFF) * 7 / 10, b = (rgb & 0xFF) * 7 / 10;
        return r << 16 | g << 8 | b;
    }
}
