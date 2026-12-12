package com.ikikodstudio.ekrandabuyuler.core;

/**
 * Vanilya eylem çubuğu yazısının (overlay message: "İnmek için … basın", /title actionbar, çalan plak adı) kapladığı
 * alan (Minecraft'tan bağımsız; vanilya Gui/Hud.renderOverlayMessage, 1.21 → 26.4 aynı). Yazı görünürken büyü
 * bloğu için engeldir (kullanıcı kararı, 2026-12-12): blok onun üstüne kalkar, yazı kaybolunca yerine döner.
 * Yazı adın hemen üstünde durduğu için engel durum çubuğu sütunları gibi ekranın altına kadar uzatılır; böylece
 * core/BlockFit tabanı yazının üstüne kaldırır (yazının altında, adın yerinde sıkışmaz).
 */
public final class ActionBar {
    private ActionBar() {}

    /** Yazının dikey yeri: ekranın altından 68 px yukarıya ötelenir, yazı oradan 4 px yukarıda başlar. */
    public static final int FROM_BOTTOM = 68;
    public static final int TEXT_OFFSET = -4;
    /** Yazı arka planının (textWithBackdrop) metnin çevresine taşması. */
    public static final int BACKDROP = 2;

    /**
     * @param textWidth yazının genişliği (font.width)
     * @return engel kutusu: yazı ve arka planı yatayda, üstte arka planın üst kenarından ekranın altına kadar
     */
    public static BlockFit.Box box(int guiWidth, int guiHeight, int textWidth) {
        // Vanilya: öteleme guiWidth/2, yazı x = -genişlik/2 (tam sayı bölmesi, sıfıra doğru)
        int x = guiWidth / 2 + (-textWidth) / 2;
        int y = guiHeight - FROM_BOTTOM + TEXT_OFFSET;
        return new BlockFit.Box(x - BACKDROP, y - BACKDROP, x + textWidth + BACKDROP, guiHeight);
    }
}
