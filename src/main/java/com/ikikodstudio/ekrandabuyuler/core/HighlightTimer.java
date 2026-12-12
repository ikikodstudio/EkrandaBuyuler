package com.ikikodstudio.ekrandabuyuler.core;

import java.util.function.BiPredicate;

/**
 * Vanilya eşya adı zamanlayıcısının birebir aynası (26.2 Hud.tick / extractSelectedItemName).
 * Vanilya alanı özel ve okuyucusu yok; mixin kullanmamak için aynı kural burada işletilir.
 * Oyun testi her tikte bu değeri vanilyanınkiyle karşılaştırır.
 *
 * Her (duraklatılmamış) tikte:
 * - elde eşya yoksa 0;
 * - önceki eşya boşsa ya da tür/görünen ad değiştiyse (int)(40 × bildirim süresi);
 * - aynı eşyaysa 0'dan büyükken 1 azalır.
 * Saydamlık: min(255, (int)(tik × 256 / 10)) → son 10 tikte kaybolur.
 *
 * @param <T> eşya yığını türü (oyunda ItemStack; testlerde basit bir kayıt)
 */
public final class HighlightTimer<T> {
    public static final int BASE_TICKS = 40;

    private final BiPredicate<T, T> sameItem;
    private T last;
    private boolean lastEmpty = true;
    private int ticks;

    /** {@code sameItem(yeni, önceki)}: vanilyadaki "aynı tür ve aynı görünen ad" denetimi. */
    public HighlightTimer(BiPredicate<T, T> sameItem) {
        this.sameItem = sameItem;
    }

    public void tick(T selected, boolean empty, double notificationDisplayTime) {
        if (empty) {
            ticks = 0;
        } else if (!lastEmpty && sameItem.test(selected, last)) {
            if (ticks > 0) ticks--;
        } else {
            ticks = (int) (BASE_TICKS * notificationDisplayTime);
        }
        last = selected;
        lastEmpty = empty;
    }

    public int ticks() {
        return ticks;
    }

    /** Dünyadan çıkınca vb. */
    public void reset() {
        last = null;
        lastEmpty = true;
        ticks = 0;
    }

    public int alpha() {
        return alpha(ticks);
    }

    /** Vanilya formülü (float ile, kısmi tik yok). */
    public static int alpha(int ticks) {
        int a = (int) (ticks * 256.0f / 10.0f);
        return Math.min(a, 255);
    }
}
