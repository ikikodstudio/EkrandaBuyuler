package com.ikikodstudio.ekrandabuyuler.hud;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.Enchantments;
import com.ikikodstudio.ekrandabuyuler.compat.GuiCanvas;
import com.ikikodstudio.ekrandabuyuler.compat.HudState;
import com.ikikodstudio.ekrandabuyuler.compat.InventoryModPanels;
import com.ikikodstudio.ekrandabuyuler.compat.McCompat;
import com.ikikodstudio.ekrandabuyuler.core.BlockFit;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.core.CrosshairClearance;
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
 * Kalp/zırh ya da kabarcık sırası adın hizasına çıkmışsa ya da eylem çubuğu yazısı görünüyorsa blok onların üstüne
 * kalkar (core/StatusBars, core/ActionBar); yukarıda
 * nişangâh ve saldırı göstergesinin (core/CrosshairClearance) ve Ekranda Envanter'in gerçekten çizilen panel
 * alanlarının (compat/InventoryModPanels) altında durur (core/BlockFit). Yer olmasa da en az bir büyü gösterilir.
 * Zamanlama ve saydamlık vanilya adınınkiyle aynıdır (core/HighlightTimer).
 */
public final class EnchantmentHud {
    public static final EnchantmentHud INSTANCE = new EnchantmentHud();

    /** Satır aralığı: oyunun yazı satır yüksekliği (sohbetteki gibi; kullanıcı kararı, 10 px'ten 9 px'e). */
    public static final int LINE_HEIGHT = 9;
    /** Vanilya adının y'si: ekranın altından 59 px yukarıda; yaratıcı/izleyici kipte 14 px aşağı. */
    static final int NAME_FROM_BOTTOM = 59;
    static final int NO_HEALTH_SHIFT = 14;
    /** Yazının arka şeridi (textWithBackdrop) metnin iki yanından taşar; genişliğe eklenir. */
    private static final int BACKDROP_PAD = 4;

    /** Çizilecek bir satır: metin + 0xRRGGBB renk. */
    public record Line(Component text, int rgb, ColorRule kind) {}

    /**
     * Bir karede çizilecekler: satırlar, en alt satırın y'si ve bloğun (ad dahil) kapladığı alan.
     * {@code top} adın yazısının üst kenarı, {@code bottom} son satırın alt kenarı (dahil değil; yazı + gölge 9 px).
     */
    public record Layout(List<Line> lines, int baseY, int left, int top, int right, int bottom) {
        static final Layout EMPTY = new Layout(List.of(), 0, 0, 0, 0, 0);
    }

    /** Başka modun panelleri (Ekranda Envanter yüklüyse fabric/ verir). */
    private volatile InventoryModPanels otherPanels = InventoryModPanels.NONE;
    /** Son çizilen blok (oyun testleri için); liste yoksa boş. */
    private volatile Layout lastLayout = Layout.EMPTY;

    private final HighlightTimer<ItemStack> timer = new HighlightTimer<>(
            // Vanilya: aynı tür ve aynı görünen ad
            (current, last) -> current.is(last.getItem()) && current.getHoverName().equals(last.getHoverName()));
    private ItemStack current = ItemStack.EMPTY;

    private EnchantmentHud() {}

    /** Her istemci tikinin başında (vanilya Hud.tick gibi: aynı tikte, kısayol tuşları işlenmeden önce). */
    public void tick(Minecraft mc) {
        // Vanilya: Hud.tick(paused) duraklatılmışken ilerlemez; oyuncu yoksa hiçbir şey yapmaz
        if (mc.player == null || mc.isPaused()) return;
        ItemStack selected = McCompat.selectedItem(mc.player);
        timer.tick(selected, selected.isEmpty(), mc.options.notificationDisplayTime().get());
        current = selected;
    }

    public void setOtherPanels(InventoryModPanels panels) {
        otherPanels = panels;
    }

    public InventoryModPanels otherPanels() {
        return otherPanels;
    }

    public Layout lastLayout() {
        return lastLayout;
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
    public List<Line> currentLines(Minecraft mc, int guiWidth, int guiHeight) {
        return layout(mc, guiWidth, guiHeight).lines();
    }

    /**
     * Bloğun yeri ve sığan satırlar. Önce ayardaki kadar satırla en geniş satır ölçülür; blok bir durum çubuğu
     * sütunuyla yatayda çakışıyorsa taban o sütunun üstüne kalkar. Sonra taban ile tavan arasına sığan kadar satır alınır.
     */
    public Layout layout(Minecraft mc, int w, int h) {
        ModSettings s = EkrandaBuyuler.settings();
        List<Line> lines = lines(current, mc, s, s.maxLines);
        if (lines.isEmpty()) return Layout.EMPTY;
        int width = mc.font.width(current.getHoverName());
        for (Line line : lines) width = Math.max(width, mc.font.width(line.text()));
        width += BACKDROP_PAD;

        int left = (w - width) / 2;
        List<BlockFit.Box> obstacles = new ArrayList<>(HudState.statusBars(mc).columns(w, h));
        BlockFit.Box actionBar = HudState.actionBar(mc, w, h);
        if (actionBar != null) obstacles.add(actionBar);
        obstacles.addAll(otherPanels.boxes(mc));
        int ceiling = h / 2 + CrosshairClearance.margin(HudState.indicatorMode(mc), HudState.fullAttackIndicator(mc));
        BlockFit.Result fit = BlockFit.place(nameY(mc, h), ceiling, left, left + width, obstacles, LINE_HEIGHT);
        int base = fit.base();
        // Yer olmasa da en az bir büyü (LineLimiter: 1 büyü + "+K daha"; yalnızca "+K daha" asla)
        if (fit.room() < lines.size()) lines = lines(current, mc, s, Math.max(1, Math.min(s.maxLines, fit.room())));
        if (lines.isEmpty()) return Layout.EMPTY;
        return new Layout(lines, base, left, base - lines.size() * LINE_HEIGHT, left + width, base + 9);
    }

    /**
     * Vanilya eşya adı öğesinin yerine çağrılır. {@code vanillaName}: oyunun kendi ad çizimi.
     * Liste yoksa vanilya olduğu gibi çizilir (görüntü vanilyayla birebir aynı).
     */
    public void render(GuiCanvas canvas, Minecraft mc, Runnable vanillaName) {
        int alpha = timer.alpha();
        // Vanilya: izleyici kipinde ad çizilmez
        boolean spectator = mc.gameMode != null && mc.gameMode.getPlayerMode() == GameType.SPECTATOR;
        Layout layout = alpha > 0 && !spectator ? layout(mc, canvas.width(), canvas.height()) : Layout.EMPTY;
        lastLayout = layout;
        List<Line> lines = layout.lines();
        if (lines.isEmpty()) {
            vanillaName.run();
            return;
        }
        int k = lines.size();
        int base = layout.baseY();
        // Ad: satır sayısı kadar, taban kalktıysa o kadar da yukarı
        canvas.pushOffsetY(base - nameY(mc, canvas.height()) - k * LINE_HEIGHT);
        vanillaName.run();
        canvas.pop();
        for (int i = 0; i < k; i++) {
            Line line = lines.get(i);
            int x = (canvas.width() - canvas.textWidth(line.text())) / 2;
            int y = base - (k - 1 - i) * LINE_HEIGHT;
            canvas.textWithBackdrop(line.text(), x, y, alpha << 24 | line.rgb());
        }
    }
}
