package com.ikikodstudio.ekrandabuyuler.hud;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.Enchantments;
import com.ikikodstudio.ekrandabuyuler.compat.GuiCanvas;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.core.EnchantmentOrder;
import com.ikikodstudio.ekrandabuyuler.core.HighlightTimer;
import com.ikikodstudio.ekrandabuyuler.core.LineLimiter;
import com.ikikodstudio.ekrandabuyuler.core.ModSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/**
 * Eşya adının altındaki büyü listesi. Vanilya adı (oyunun kendi koduyla) satır sayısı kadar yukarı kaydırılır,
 * büyüler adın altına, adın eski yerine doğru çizilir: blok alttan vanilya adının yerine dayanır, yukarı büyür.
 * Zamanlama ve saydamlık vanilya adınınkiyle aynıdır (core/HighlightTimer).
 */
public final class EnchantmentHud {
    public static final EnchantmentHud INSTANCE = new EnchantmentHud();

    /** Satır aralığı (yazı 9 px + 1). */
    public static final int LINE_HEIGHT = 10;
    /** Vanilya adının y'si: ekranın altından 59 px yukarıda; yaratıcı/izleyici kipte 14 px aşağı. */
    static final int NAME_FROM_BOTTOM = 59;
    static final int NO_HEALTH_SHIFT = 14;
    /**
     * Blok, ekran ortasının bu kadar altını geçmez. Nişangâhın altındaki saldırı göstergesi (eşya değişince görünür)
     * 26.2'de orta + 9 ile orta + 13 arasında; 2 px boşluk bırakılır.
     */
    static final int CROSSHAIR_MARGIN = 15;

    /** Çizilecek bir satır: metin + 0xRRGGBB renk. */
    public record Line(Component text, int rgb, ColorRule kind) {}

    private final HighlightTimer<ItemStack> timer = new HighlightTimer<>(
            // Vanilya: aynı tür ve aynı görünen ad
            (current, last) -> current.is(last.getItem()) && current.getHoverName().equals(last.getHoverName()));
    private ItemStack current = ItemStack.EMPTY;

    private EnchantmentHud() {}

    /** Her istemci tikinin başında (vanilya Hud.tick gibi: aynı tikte, kısayol tuşları işlenmeden önce). */
    public void tick(Minecraft mc) {
        // Vanilya: Hud.tick(paused) duraklatılmışken ilerlemez; oyuncu yoksa hiçbir şey yapmaz
        if (mc.player == null || mc.isPaused()) return;
        ItemStack selected = mc.player.getInventory().getSelectedItem();
        timer.tick(selected, selected.isEmpty(), mc.options.notificationDisplayTime().get());
        current = selected;
    }

    /** Bizim zamanlayıcının değeri (oyun testi vanilyanınkiyle karşılaştırır). */
    public int timerTicks() {
        return timer.ticks();
    }

    /** Vanilya adın çizildiği yer (ekran altından). */
    public static int nameY(Minecraft mc, int guiHeight) {
        boolean noHealth = mc.gameMode != null && !mc.gameMode.canHurtPlayer();
        return guiHeight - NAME_FROM_BOTTOM + (noHealth ? NO_HEALTH_SHIFT : 0);
    }

    /**
     * Eldeki eşya için çizilecek satırlar ("+K daha" dahil, ad hariç). Liste kapalıysa, eşyada (görünür) büyü
     * yoksa ya da yer yoksa boş. {@code maxLines}: ayar ile tavana sığan satırın küçüğü.
     */
    public static List<Line> lines(ItemStack stack, Minecraft mc, ModSettings settings, int maxLines) {
        List<Line> out = new ArrayList<>();
        if (!settings.enabled || stack.isEmpty()) return out;
        List<Enchantments.Entry> entries = EnchantmentOrder.cursesFirst(
                Enchantments.read(stack, mc.level == null ? null : mc.level.registryAccess()),
                Enchantments.Entry::curse);
        LineLimiter.Result r = LineLimiter.limit(entries.size(), maxLines);
        for (int i = 0; i < r.shown(); i++) {
            Enchantments.Entry e = entries.get(i);
            ColorRule kind = ColorRule.classify(e.curse(), e.level(), e.maxLevel());
            out.add(new Line(e.name(), settings.rgb(kind), kind));
        }
        if (r.hasMoreLine()) {
            out.add(new Line(Component.translatable("ekrandabuyuler.more", r.hidden()), settings.moreRgb(), ColorRule.NORMAL));
        }
        return out;
    }

    /** Ekrandaki duruma göre satırlar (tavan dahil). Oyun testi de kullanır. */
    public List<Line> currentLines(Minecraft mc, int guiHeight) {
        ModSettings s = EkrandaBuyuler.settings();
        int fit = LineLimiter.fittingLines(nameY(mc, guiHeight), guiHeight / 2 + CROSSHAIR_MARGIN, LINE_HEIGHT);
        return lines(current, mc, s, Math.min(s.maxLines, fit));
    }

    /**
     * Vanilya eşya adı öğesinin yerine çağrılır. {@code vanillaName}: oyunun kendi ad çizimi.
     * Liste yoksa vanilya olduğu gibi çizilir (görüntü vanilyayla birebir aynı).
     */
    public void render(GuiCanvas canvas, Minecraft mc, Runnable vanillaName) {
        int alpha = timer.alpha();
        // Vanilya: izleyici kipinde ad çizilmez
        boolean spectator = mc.gameMode != null && mc.gameMode.getPlayerMode() == GameType.SPECTATOR;
        List<Line> lines = alpha > 0 && !spectator ? currentLines(mc, canvas.height()) : List.of();
        if (lines.isEmpty()) {
            vanillaName.run();
            return;
        }
        int k = lines.size();
        int nameY = nameY(mc, canvas.height());
        canvas.pushOffsetY(-k * LINE_HEIGHT);
        vanillaName.run();
        canvas.pop();
        for (int i = 0; i < k; i++) {
            Line line = lines.get(i);
            int x = (canvas.width() - canvas.textWidth(line.text())) / 2;
            int y = nameY - (k - 1 - i) * LINE_HEIGHT;
            canvas.textWithBackdrop(line.text(), x, y, alpha << 24 | line.rgb());
        }
    }
}
