package com.ikikodstudio.ekrandabuyuler.gametest;

import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.check;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.hotbar;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.screenshot;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.core.HighlightTimer;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * 3. adım: büyü listesinin ekran görüntüleri ve satır denetimleri.
 * Pencere 1920×1080 (otomatik GUI ölçeği 4 → arayüz 480×270, en yaygın kurulum). 854×480'de (427×240) nişangâh
 * sınırı yüzünden en fazla 4 satır sığar; onun için ayrı kare (03b).
 * Kısayol: 1 = 3 büyülü kılıç, 2 = 7 büyülü kılıç, 3 = büyülü kitap, 4 = gizli büyüler, 5 = tüm ipucu gizli,
 * 6 = büyüsüz kazma, 9 = boş.
 */
public final class HudScreenshotTest implements FabricClientGameTest {
    private static final int[] KEYS = {InputConstants.KEY_1, InputConstants.KEY_2, InputConstants.KEY_3,
            InputConstants.KEY_4, InputConstants.KEY_5, InputConstants.KEY_6, InputConstants.KEY_7,
            InputConstants.KEY_8, InputConstants.KEY_9};

    @Override
    public void runTest(ClientGameTestContext context) {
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

            // 3b. Küçük arayüz (854×480 → 427×240): nişangâh sınırıyla 4 satır → lanet + 2 büyü + "+4 daha"
            setWindow(context, 854, 480, 0);
            select(context, 1);
            lines = lines(context);
            check(lines.size() == 4 && lines.get(0).kind() == ColorRule.CURSE
                    && lines.get(3).text().getString().equals("+4 daha"), "427×240'ta 4 satır olmalı: " + texts(lines));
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

            // 8. Kalabalık durum çubukları: tam elmas zırh, su altında (kabarcıklar), emilimle 2 sıra sarı kalp
            setWindow(context, 1920, 1080, 0);
            crowdedStatusBars(context, world);
            screenshot(context, "08-zirh-kabarcik-sari-kalp");

            setWindow(context, 854, 480, 0);
        }
    }

    /** Zırh + su altı + emilim (seviye 10 → 20 sarı kalp = 2 sıra; can 10 kalp ile toplam 3 sıra). */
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
        check(lines(context).size() == 5, "7 büyülü kılıçta 5 satır olmalı: " + texts(lines(context)));
    }

    /** Pencere boyutu ve GUI ölçeği (0 = otomatik). */
    private static void setWindow(ClientGameTestContext context, int width, int height, int guiScale) {
        context.getInput().resizeWindow(width, height);
        context.runOnClient(mc -> {
            mc.options.guiScale().set(guiScale);
            mc.resizeGui();
        });
        context.waitTicks(2);
    }

    /** Önce boş yuvaya, sonra istenen yuvaya geçer (vanilya ad zamanlayıcısı baştan başlar). */
    private static void select(ClientGameTestContext context, int slot) {
        context.getInput().pressKey(KEYS[8]);
        context.waitTicks(1);
        context.getInput().pressKey(KEYS[slot]);
        context.waitTicks(3);
    }

    private static List<EnchantmentHud.Line> lines(ClientGameTestContext context) {
        return context.computeOnClient(mc -> EnchantmentHud.INSTANCE.currentLines(mc, mc.getWindow().getGuiScaledHeight()));
    }

    private static String texts(List<EnchantmentHud.Line> lines) {
        return lines.stream().map(l -> l.text().getString()).toList().toString();
    }
}
