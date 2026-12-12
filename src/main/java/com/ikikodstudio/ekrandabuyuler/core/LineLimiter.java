package com.ikikodstudio.ekrandabuyuler.core;

/**
 * Büyü satırlarının sınırı. "+K daha" satırı N'nin içinde sayılır:
 * 7 büyü, N=5 → 4 büyü + "+3 daha" (toplam 5 satır). Eşya adı satırı N'ye dahil değildir.
 */
public final class LineLimiter {
    private LineLimiter() {}

    /**
     * @param shown  gösterilecek büyü sayısı (listenin başından)
     * @param hidden "+K daha" satırındaki K; 0 ise o satır yok
     */
    public record Result(int shown, int hidden) {
        public static final Result NONE = new Result(0, 0);

        public boolean hasMoreLine() {
            return hidden > 0;
        }

        /** Çizilecek büyü satırı sayısı ("+K daha" dahil, ad hariç). */
        public int lineCount() {
            return shown + (hasMoreLine() ? 1 : 0);
        }
    }

    /** {@code count} büyüyü en fazla {@code maxLines} satıra sığdırır. Hiç satır yoksa liste de "+K daha" da çizilmez. */
    public static Result limit(int count, int maxLines) {
        if (count <= 0 || maxLines <= 0) return Result.NONE;
        if (count <= maxLines) return new Result(count, 0);
        int shown = maxLines - 1;
        return new Result(shown, count - shown);
    }

    /**
     * Adın altına (ad yukarı kayarak) kaç satır sığar? Blok alttan vanilya adının yerine dayanır, yukarı büyür;
     * kaymış adın üst kenarı {@code ceilingY} çizgisinin üstüne çıkamaz (ekran koordinatı, aşağı doğru artar).
     */
    public static int fittingLines(int nameY, int ceilingY, int lineHeight) {
        if (lineHeight <= 0 || nameY <= ceilingY) return 0;
        return (nameY - ceilingY) / lineHeight;
    }
}
