package com.ikikodstudio.ekrandabuyuler.gametest;

import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.check;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.hotbar;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.lastLayout;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.lines;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.screenshot;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.select;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.setWindow;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.texts;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.HudState;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.core.HighlightTimer;
import com.ikikodstudio.ekrandabuyuler.core.StatusBars;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;

/**
 * 3. adım: büyü listesinin ekran görüntüleri ve satır denetimleri.
 * Pencere 1920×1080 (otomatik GUI ölçeği 4 → arayüz 480×270, en yaygın kurulum). 854×480'de (427×240) nişangâh
 * sınırı yüzünden en fazla 4 satır sığar; onun için ayrı kare (03b).
 * Kısayol: 1 = 3 büyülü kılıç, 2 = 7 büyülü kılıç, 3 = büyülü kitap, 4 = gizli büyüler, 5 = tüm ipucu gizli,
 * 6 = büyüsüz kazma, 9 = boş.
 * 5. adım: kalabalık durum çubukları (08) ve büyük saldırı göstergesi (16). Ekranda Envanter yüklüyken atlanır
 * (tavan farklı; o durumu BirlikteTest denetler).
 */
public final class HudScreenshotTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (FabricLoader.getInstance().isModLoaded("ekrandaenvanter") || Scenarios.referenceMode()) return;
        TestSupport.switchLanguage(context, "tr_tr");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestSupport.setupWorld(context, world);
            setWindow(context, 1920, 1080, 0);
            hotbar(world, 0, TestSupport.SWORD_3);
            hotbar(world, 1, TestSupport.SWORD_7);
            hotbar(world, 2, TestSupport.BOOK);
            hotbar(world, 3, TestSupport.HIDDEN);
            hotbar(world, 4, TestSupport.HIDE_ALL);
            hotbar(world, 5, TestSupport.PLAIN);
            context.waitTicks(2);

            // 1. Hayatta kalma: 3 büyülü kılıç
            select(context, 0);
            List<EnchantmentHud.Line> lines = lines(context);
            check(lines.size() == 3, "3 büyülü kılıçta 3 satır olmalı: " + texts(lines));
            check(lines.get(0).kind() == ColorRule.MAX_LEVEL, "Keskinlik V en yüksek seviye rengi almalı");
            check(lines.get(0).text().getString().equals("Keskinlik V"), "ilk satır 'Keskinlik V' olmalı: " + texts(lines));
            check(lines.get(1).kind() == ColorRule.NORMAL && lines.get(2).kind() == ColorRule.NORMAL,
                    "Kırılmazlık II ve Onarım sade renkte olmalı");
            check(lines.get(2).text().getString().equals("Onarım"), "tek seviyeli büyüde seviye yazılmamalı: " + texts(lines));
            screenshot(context, "01-hayatta-kalma-3-buyu");

            // 2. Yaratıcı: ad ve liste 14 px aşağıda (can/açlık yok)
            world.getServer().runCommand("gamemode creative @a");
            context.waitTicks(2);
            select(context, 0);
            check(lines(context).size() == 3, "yaratıcı kipte de 3 satır olmalı");
            screenshot(context, "02-yaratici-3-buyu");
            world.getServer().runCommand("gamemode survival @a");
            context.waitTicks(2);

            // 3. 7 büyü, lanet en üstte, 4 satır + "+3 daha"
            select(context, 1);
            lines = lines(context);
            check(lines.size() == 5, "7 büyüde N=5 satır olmalı: " + texts(lines));
            check(lines.get(0).kind() == ColorRule.CURSE, "lanet en üstte olmalı: " + texts(lines));
            check(lines.get(4).text().getString().equals("+3 daha"), "son satır '+3 daha' olmalı: " + texts(lines));
            screenshot(context, "03-yedi-buyu-lanet-ustte");

            // 3b. Küçük arayüz (854×480 → 427×240): nişangâh sınırıyla, satır 9 px → 5 satır (lanet + 3 büyü + "+3 daha")
            setWindow(context, 854, 480, 0);
            select(context, 1);
            lines = lines(context);
            check(lines.size() == 5 && lines.get(0).kind() == ColorRule.CURSE
                    && lines.get(4).text().getString().equals("+3 daha"), "427×240'ta 5 satır olmalı: " + texts(lines));
            screenshot(context, "03b-kucuk-pencere-yedi-buyu");
            setWindow(context, 1920, 1080, 0);

            // 4. Büyülü kitap (saklanan büyüler)
            select(context, 2);
            lines = lines(context);
            check(lines.size() == 3, "kitapta 3 satır olmalı: " + texts(lines));
            screenshot(context, "04-buyulu-kitap");

            // 5. Büyüleri ipucunda gizli → liste yok (yalnız vanilya adı)
            select(context, 3);
            check(lines(context).isEmpty(), "ipucunda gizlenen büyüler gösterilmemeli: " + texts(lines(context)));
            screenshot(context, "05-gizli-buyuler");
            select(context, 4);
            check(lines(context).isEmpty(), "tüm ipucu gizliyken liste olmamalı");
            select(context, 5);
            check(lines(context).isEmpty(), "büyüsüz eşyada liste olmamalı");

            // Liste kapalıyken satır yok
            context.runOnClient(mc -> EkrandaBuyuler.settings().enabled = false);
            select(context, 0);
            check(lines(context).isEmpty(), "liste kapalıyken satır olmamalı");
            context.runOnClient(mc -> EkrandaBuyuler.settings().enabled = true);

            // En fazla satır 1 iken bile en az bir büyü: yalnızca "+K daha" asla (lanet + "+6 daha")
            context.runOnClient(mc -> EkrandaBuyuler.settings().maxLines = 1);
            select(context, 1);
            lines = lines(context);
            check(lines.size() == 2 && lines.get(0).kind() == ColorRule.CURSE
                    && lines.get(1).text().getString().equals("+6 daha"), "N=1'de 1 büyü + \"+6 daha\" olmalı: " + texts(lines));
            select(context, 0);
            check(lines(context).size() == 2 && lines(context).get(1).text().getString().equals("+2 daha"),
                    "N=1'de 3 büyülü kılıç: 1 büyü + \"+2 daha\": " + texts(lines(context)));
            context.runOnClient(mc -> EkrandaBuyuler.settings().maxLines = 5);

            // 6. Solma: zamanlayıcı 5'teyken saydamlık 128 (yarı saydam)
            select(context, 0);
            context.waitFor(mc -> EnchantmentHud.INSTANCE.timerTicks() == 5);
            int alpha = context.computeOnClient(mc -> HighlightTimer.alpha(EnchantmentHud.INSTANCE.timerTicks()));
            check(alpha == 128, "solma karesinde saydamlık 128 olmalı: " + alpha);
            screenshot(context, "06-solma-yari-saydam");

            // 7. GUI ölçeği 2 ve 4 (1920×1080 pencere; 854×480'de ölçek en fazla 2 olabiliyor)
            for (int scale : new int[] {2, 4}) {
                setWindow(context, 1920, 1080, scale);
                select(context, 1);
                check(lines(context).size() == 5, "GUI ölçeği " + scale + "'te 5 satır olmalı: " + texts(lines(context)));
                screenshot(context, "07-gui-olcegi-" + scale);
            }

            // 16. Canlıya bakarken tam şarjda büyük (16×16) saldırı göstergesi: blok onun altında kalır
            setWindow(context, 1920, 1080, 0);
            bigAttackIndicator(context, world);

            // 8. Kalabalık durum çubukları: tam elmas zırh, su altında (kabarcıklar), emilimle 2 sıra sarı kalp
            crowdedStatusBars(context, world);

            setWindow(context, 854, 480, 0);
        }
    }

    /** Nişangâhın önüne yapay zekâsız bir köylü; kılıç tam şarj olunca büyük gösterge çizilir. */
    private static void bigAttackIndicator(ClientGameTestContext context, TestSingleplayerContext world) {
        var server = world.getServer();
        server.runCommand("tp @a ~ ~ ~ 0 0");
        server.runCommand("execute at @a run summon minecraft:villager ~ ~ ~2.5 {NoAI:1b,Silent:1b,Invulnerable:1b}");
        context.waitFor(mc -> mc.crosshairPickEntity instanceof LivingEntity);
        // Eşya değişince saldırı gücü sıfırlanır; kılıç ~13 tikte dolar (ad zamanlayıcısı 40'tan ~27'ye iner)
        select(context, 1);
        context.waitFor(mc -> HudState.fullAttackIndicator(mc));
        int timer = context.computeOnClient(mc -> EnchantmentHud.INSTANCE.timerTicks());
        check(timer > 10, "görüntüde liste tam görünür olmalı (zamanlayıcı " + timer + ")");
        List<EnchantmentHud.Line> lines = lines(context);
        // 480×270: tavan 135 + 27 = 162, ad 211, satır 9 px → 5 satır (lanet + 3 büyü + "+3 daha")
        check(lines.size() == 5 && lines.get(4).text().getString().equals("+3 daha"),
                "büyük göstergede 5 satır olmalı: " + texts(lines));
        screenshot(context, "16-saldiri-buyuk");
        EnchantmentHud.Layout layout = lastLayout(context);
        int indicatorBottom = context.computeOnClient(mc -> mc.getWindow().getGuiScaledHeight() / 2 + 25);
        check(layout.lines().size() == 5, "çizilen karede 5 satır olmalı: " + texts(layout.lines()));
        check(layout.top() >= indicatorBottom,
                "blok (üst " + layout.top() + ") göstergenin altında (" + indicatorBottom + ") kalmalı");
        server.runCommand("kill @e[type=minecraft:villager]");
        context.waitTicks(2);
    }

    /**
     * Zırh + su altı + emilim (seviye 10 → 20 sarı kalp = 2 sıra; can 10 kalp ile toplam 3 sıra). Blok zırh
     * sırasının üstüne kalkar: 480×270'te zırh h−67, taban h−77 = 193, tavan 150, satır 9 px → 4 satır.
     */
    private static void crowdedStatusBars(ClientGameTestContext context, TestSingleplayerContext world) {
        var server = world.getServer();
        server.runCommand("item replace entity @a armor.head with minecraft:diamond_helmet");
        server.runCommand("item replace entity @a armor.chest with minecraft:diamond_chestplate");
        server.runCommand("item replace entity @a armor.legs with minecraft:diamond_leggings");
        server.runCommand("item replace entity @a armor.feet with minecraft:diamond_boots");
        server.runCommand("effect give @a minecraft:absorption infinite 9 true");
        server.runCommand("execute at @a run fill ~-3 ~ ~-3 ~3 ~4 ~3 minecraft:water replace minecraft:air");
        // Hava 300'den tik başına 1 azalır; 70 tik sonra 2 kabarcık söner, çubuk görünür
        context.waitTicks(70);
        boolean ready = context.computeOnClient(mc -> mc.player.getAbsorptionAmount() >= 40f
                && mc.player.getAirSupply() < mc.player.getMaxAirSupply() && mc.player.getArmorValue() == 20);
        check(ready, "zırh 20, emilim 40 ve su altında hava azalıyor olmalı");
        select(context, 1);
        List<EnchantmentHud.Line> lines = lines(context);
        check(lines.size() == 4 && lines.get(3).text().getString().equals("+4 daha"),
                "zırh sırasının üstünde 4 satır olmalı: " + texts(lines));
        screenshot(context, "08-zirh-kabarcik-sari-kalp");
        EnchantmentHud.Layout layout = lastLayout(context);
        int[] tops = context.computeOnClient(mc -> {
            int h = mc.getWindow().getGuiScaledHeight();
            StatusBars bars = HudState.statusBars(mc);
            return new int[] {bars.leftTop(h), bars.rightTop(h), h};
        });
        check(tops[0] == tops[2] - 67 && tops[1] == tops[2] - 49,
                "sol sütun h−67 (zırh), sağ sütun h−49 (kabarcık) olmalı: " + tops[0] + ", " + tops[1]);
        check(layout.bottom() <= Math.min(tops[0], tops[1]),
                "blok (alt " + layout.bottom() + ") durum çubuklarının (" + tops[0] + ", " + tops[1] + ") üstünde kalmalı");
    }
}
