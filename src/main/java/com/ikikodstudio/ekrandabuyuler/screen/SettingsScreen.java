package com.ikikodstudio.ekrandabuyuler.screen;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.GuiCanvas;
import com.ikikodstudio.ekrandabuyuler.compat.McCompat;
import com.ikikodstudio.ekrandabuyuler.compat.ModScreen;
import com.ikikodstudio.ekrandabuyuler.compat.Widgets;
import com.ikikodstudio.ekrandabuyuler.core.ColorPalette;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.core.EnchantmentOrder;
import com.ikikodstudio.ekrandabuyuler.core.LineLimiter;
import com.ikikodstudio.ekrandabuyuler.core.ModSettings;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Ayar ekranı (B tuşu ya da Mod Menu). Değişiklikler hemen uygulanır, ekran kapanınca dosyaya yazılır.
 * Solda ayarlar, sağda örnek bir eşyayla canlı önizleme (oyunun kendi büyü çevirileriyle).
 */
public final class SettingsScreen extends ModScreen {
    public static final String KEY = "ekrandabuyuler.settings.";
    private static final int COLUMN_W = 200;
    private static final int GAP = 10;
    private static final int ROW_H = 24;
    private static final int BUTTON_H = 20;
    private static final int FOOTER_W = 120;
    private static final int TOP = 36;
    private static final int LINE_H = 10;

    /** Önizlemedeki örnek büyü: çeviri anahtarı, seviye, en yüksek seviye, lanet mi. */
    private record Sample(String key, int level, int maxLevel, boolean curse) {}

    /** 7 büyülü örnek kılıç (lanet dahil); N ayarı ve renkler önizlemede hemen görünür. */
    private static final List<Sample> SAMPLE = EnchantmentOrder.cursesFirst(List.of(
            new Sample("enchantment.minecraft.sharpness", 5, 5, false),
            new Sample("enchantment.minecraft.unbreaking", 2, 3, false),
            new Sample("enchantment.minecraft.mending", 1, 1, false),
            new Sample("enchantment.minecraft.looting", 3, 3, false),
            new Sample("enchantment.minecraft.fire_aspect", 1, 2, false),
            new Sample("enchantment.minecraft.knockback", 2, 2, false),
            new Sample("enchantment.minecraft.vanishing_curse", 1, 1, true)), Sample::curse);

    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
    }

    private static ModSettings settings() {
        return EkrandaBuyuler.settings();
    }

    @Override
    protected void init() {
        ModSettings s = settings();
        int left = width / 2 - COLUMN_W - GAP / 2;
        int y = TOP;

        addRenderableWidget(Widgets.toggle(text("enabled"), s.enabled, left, y, COLUMN_W, BUTTON_H, on -> s.enabled = on));
        y += ROW_H;
        AbstractWidget lines = Widgets.slider(left, y, COLUMN_W, BUTTON_H, ModSettings.MIN_LINES, ModSettings.MAX_LINES, 1,
                s.maxLines, v -> Component.translatable(KEY + "max_lines", v), v -> s.maxLines = v);
        lines.setTooltip(Tooltip.create(text("max_lines.tooltip")));
        addRenderableWidget(lines);
        y += ROW_H;
        addRenderableWidget(colorButton(ColorRule.NORMAL, "color_normal", left, y));
        y += ROW_H;
        addRenderableWidget(colorButton(ColorRule.MAX_LEVEL, "color_max_level", left, y));
        y += ROW_H;
        addRenderableWidget(colorButton(ColorRule.CURSE, "color_curse", left, y));

        int footerY = height - 28;
        int footerX = width / 2 - (2 * FOOTER_W + GAP) / 2;
        addRenderableWidget(Widgets.button(text("reset"), text("reset.tooltip"), footerX, footerY, FOOTER_W, BUTTON_H, () -> {
            EkrandaBuyuler.resetSettings();
            rebuildWidgets();
        }));
        addRenderableWidget(Widgets.button(CommonComponents.GUI_DONE, null, footerX + FOOTER_W + GAP, footerY,
                FOOTER_W, BUTTON_H, this::onClose));
    }

    /** "Sade renk: Açık gri" — renk adı kendi renginde; tıklayınca sıradaki hazır renk. */
    private AbstractWidget colorButton(ColorRule kind, String key, int x, int y) {
        Component label = Component.translatable(KEY + key, colorName(settings().rgb(kind)));
        return Widgets.button(label, text("color.tooltip"), x, y, COLUMN_W, BUTTON_H, () -> {
            settings().setRgb(kind, ColorPalette.next(settings().rgb(kind)).rgb);
            rebuildWidgets();
        });
    }

    /** Hazır rengin adı ya da "Özel (#RRGGBB)"; yazı o renkte. */
    static Component colorName(int rgb) {
        ColorPalette preset = ColorPalette.of(rgb);
        Component name = preset != null
                ? Component.translatable(preset.langKey())
                : Component.translatable("ekrandabuyuler.color.custom", Component.literal(ColorPalette.format(rgb)));
        return name.copy().withColor(rgb);
    }

    private static Component text(String key) {
        return Component.translatable(KEY + key);
    }

    @Override
    protected int backgroundColor() {
        return 0xB0101010; // arkadaki oyun soluk görünür, yazılar okunur
    }

    @Override
    protected void draw(GuiCanvas c, int mouseX, int mouseY) {
        c.text(title, (width - c.textWidth(title)) / 2, 14, 0xFFFFFFFF, true);
        drawPreview(c);
    }

    /** Sağ sütun: başlık + örnek kılıcın adı ve büyüleri, ayarlardaki satır sınırı ve renklerle. */
    private void drawPreview(GuiCanvas c) {
        ModSettings s = settings();
        int center = width / 2 + GAP / 2 + COLUMN_W / 2;
        int y = TOP + 6;
        Component heading = text("preview");
        c.text(heading, center - c.textWidth(heading) / 2, y, 0xFFA0A0A0, true);
        y += LINE_H + 6;
        Component name = Component.translatable("item.minecraft.diamond_sword").withStyle(ChatFormatting.AQUA);
        c.text(name, center - c.textWidth(name) / 2, y, 0xFFFFFFFF, true);
        if (!s.enabled) return;
        LineLimiter.Result r = LineLimiter.limit(SAMPLE.size(), s.maxLines);
        for (int i = 0; i < r.shown(); i++) {
            Sample e = SAMPLE.get(i);
            Component line = Component.translatable(e.key());
            if (e.level() != 1 || e.maxLevel() != 1) {
                line = line.copy().append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + e.level()));
            }
            y += LINE_H;
            int rgb = s.rgb(ColorRule.classify(e.curse(), e.level(), e.maxLevel()));
            c.text(line, center - c.textWidth(line) / 2, y, 0xFF000000 | rgb, true);
        }
        if (r.hasMoreLine()) {
            Component more = Component.translatable("ekrandabuyuler.more", r.hidden());
            y += LINE_H;
            c.text(more, center - c.textWidth(more) / 2, y, 0xFF000000 | s.moreRgb(), true);
        }
    }

    @Override
    public void removed() {
        EkrandaBuyuler.saveSettings();
    }

    @Override
    public void onClose() {
        McCompat.setScreen(minecraft, parent);
    }
}
