package com.ikikodstudio.ekrandabuyuler.core;

/** Bir büyü satırının renk türü. Öncelik: lanet > en yüksek seviye > sade. */
public enum ColorRule {
    CURSE,
    MAX_LEVEL,
    NORMAL;

    /**
     * Tek seviyeli büyüler (ör. Onarım, en yüksek seviye 1) sade kalır: "en yüksek" rengi yalnızca seviyesi
     * yükseltilebilen büyülerde anlamlıdır. Komutla verilen aşırı seviyeler (Keskinlik X) de en yüksek sayılır.
     */
    public static ColorRule classify(boolean curse, int level, int maxLevel) {
        if (curse) return CURSE;
        if (maxLevel > 1 && level >= maxLevel) return MAX_LEVEL;
        return NORMAL;
    }
}
