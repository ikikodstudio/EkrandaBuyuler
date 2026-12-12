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
import com.ikikodstudio.ekrandabuyuler.compat.InventoryModPanels;
import com.ikikodstudio.ekrandabuyuler.core.BlockFit;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.core.HighlightTimer;
import com.ikikodstudio.ekrandabuyuler.core.StatusBars;
import com.ikikodstudio.ekrandabuyuler.gametest.compat.TestCompat;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;

/**
 * 3. adım: büyü listesinin ekran görüntüleri ve satır denetimleri.
 * Pencere 1920×1080 (otomatik GUI ölçeği 4 → arayüz 480×270, en yaygın kurulum). 854×480'de (427×240) nişangâh
 * sınırı yüzünden en fazla 4 satır sığar; onun için ayrı kare (03b).
 * Kısayol: 1 = 3 büyülü kılıç, 2 = 7 büyülü kılıç, 3 = büyülü kitap, 4 = gizli büyüler, 5 = tüm ipucu gizli,
 * 6 = büyüsüz kazma, 7 = saklanan büyüleri gizli kitap, 8 = başka parçası gizli kitap, 9 = boş.
 * 5. adım: kalabalık durum çubukları (08) ve büyük saldırı göstergesi (16). Ekranda Envanter yüklüyken atlanır
 * (tavan farklı; o durumu BirlikteTest denetler).
 * v0.2 (her sürümde): binek canı (09), eylem çubuğu yazısı (18), sahte panelle en az bir büyü (17), büyüsüz eşyada mod açık/kapalı görüntü
 * aynı (05b), gizli/görünür kitap.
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
            hotbar(world, 6, TestSupport.BOOK_HIDDEN);
            hotbar(world, 7, TestSupport.BOOK_OTHER_HIDDEN);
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
            // Kanca çalışıyor: vanilya ad öğesi sarmalayıcısı (1.21.6+ Fabric, öncesinde mixin) gerçekten çizdi
            check(lastLayout(context).lines().size() == 3, "çizilen karede 3 satır olmalı (kanca çağrılmadı mı?)");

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
            plainIsVanilla(context);

            // Kitap: saklanan büyüler gizli → liste yok; başka bir ipucu parçası gizli → liste var (vanilya ipucuyla aynı)
            select(context, 6);
            check(lines(context).isEmpty(), "saklanan büyüleri gizli kitapta liste olmamalı: " + texts(lines(context)));
            select(context, 7);
            check(lines(context).size() == 3, "başka parçası gizli kitapta 3 satır olmalı: " + texts(lines(context)));
            screenshot(context, "05c-kitap-baska-parca-gizli");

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

            // 17. Yer hiç yokken (sahte panel adın hemen üstüne kadar) yine en az bir büyü: lanet + "+6 daha"
            atLeastOne(context);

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

            // 9. Binek canı: 30 kalplik at → sağ sütunda 3 sıra; blok onların üstüne kalkar
            vehicleHealth(context, world);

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

    /** Büyüsüz eşyada mod açık ve kapalıyken adın çevresi piksel piksel aynı (vanilya davranışı bozulmuyor). */
    private static void plainIsVanilla(ClientGameTestContext context) {
        select(context, 5);
        Path on = context.takeScreenshot(TestCompat.withFixedPartialTick(
                TestScreenshotOptions.of("05b-buyusuz-mod-acik").disableCounterPrefix()));
        context.runOnClient(mc -> EkrandaBuyuler.settings().enabled = false);
        Path off = context.takeScreenshot(TestCompat.withFixedPartialTick(
                TestScreenshotOptions.of("05b-buyusuz-mod-kapali").disableCounterPrefix()));
        context.runOnClient(mc -> EkrandaBuyuler.settings().enabled = true);
        int[] area = context.computeOnClient(mc -> {
            int h = mc.getWindow().getGuiScaledHeight();
            int scale = mc.getWindow().getScreenHeight() / h;
            int nameY = EnchantmentHud.nameY(mc, h);
            return new int[] {(nameY - 4) * scale, (nameY + 13) * scale};
        });
        int diff = differentPixels(on, off, area[0], area[1]);
        check(diff == 0, "büyüsüz eşyada adın çevresinde mod açık/kapalı " + diff + " piksel farklı");
    }

    private static int differentPixels(Path a, Path b, int y0, int y1) {
        try {
            BufferedImage ia = ImageIO.read(a.toFile()), ib = ImageIO.read(b.toFile());
            check(ia.getWidth() == ib.getWidth() && ia.getHeight() == ib.getHeight(), "görüntü boyutları farklı");
            int n = 0;
            for (int y = Math.max(0, y0); y < Math.min(ia.getHeight(), y1); y++) {
                for (int x = 0; x < ia.getWidth(); x++) {
                    if (channelDiff(ia.getRGB(x, y), ib.getRGB(x, y)) > TestCompat.SCREENSHOT_NOISE) n++;
                }
            }
            return n;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static int channelDiff(int p, int q) {
        int d = 0;
        for (int shift = 0; shift <= 16; shift += 8) d = Math.max(d, Math.abs((p >> shift & 0xFF) - (q >> shift & 0xFF)));
        return d;
    }

    /** Sahte panel (gametest/FakePanels) listeye hiç yer bırakmaz: yine de 1 büyü + "+K daha". */
    private static void atLeastOne(ClientGameTestContext context) {
        InventoryModPanels fake = InventoryModPanels.of(FakePanels.class.getName(), "HUD", "lastRects", msg -> {
            throw new AssertionError("sahte panel okunamadı: " + msg);
        });
        context.runOnClient(mc -> EnchantmentHud.INSTANCE.setOtherPanels(fake));
        select(context, 1);
        List<EnchantmentHud.Line> lines = lines(context);
        check(lines.size() == 2 && lines.get(0).kind() == ColorRule.CURSE
                && lines.get(1).text().getString().equals("+6 daha"),
                "yer yokken 1 büyü (lanet) + \"+6 daha\" olmalı: " + texts(lines));
        screenshot(context, "17-en-az-bir-buyu");
        check(lastLayout(context).lines().size() == 2, "çizilen karede de 2 satır olmalı");
        context.runOnClient(mc -> EnchantmentHud.INSTANCE.setOtherPanels(InventoryModPanels.NONE));
    }

    /**
     * Ata binilmiş (en çok can 60 → 30 kalp, sağ sütunda yiyecek yerine 3 sıra binek canı): sağ sütunun üstü h−59,
     * blok onun üstünde kalır.
     */
    private static void vehicleHealth(ClientGameTestContext context, TestSingleplayerContext world) {
        var server = world.getServer();
        server.runCommand("execute at @a run summon minecraft:horse ~ ~ ~3 "
                + "{Tame:1b,NoAI:1b,Silent:1b,Invulnerable:1b,Tags:[\"binek\"]}");
        server.runCommand("attribute @e[tag=binek,limit=1] " + TestCompat.MAX_HEALTH_ATTRIBUTE + " base set 60");
        server.runCommand("data merge entity @e[tag=binek,limit=1] {Health:60f}");
        // At görünmez: birinci şahısta boynu ekranın ortasını kapatmasın
        server.runCommand("effect give @e[tag=binek] minecraft:invisibility infinite 0 true");
        server.runCommand("ride @p mount @e[tag=binek,limit=1]");
        context.waitFor(mc -> mc.player.getVehicle() instanceof LivingEntity v && v.getHealth() >= 60f);

        // 18. Vanilyanın "İnmek için … basın" eylem çubuğu yazısı (60 tik) görünürken blok yazının üstüne kalkar
        select(context, 1);
        List<EnchantmentHud.Line> lines = lines(context);
        screenshot(context, "18-eylem-cubugu");
        EnchantmentHud.Layout layout = lastLayout(context);
        BlockFit.Box bar = context.computeOnClient(mc -> HudState.actionBar(mc,
                mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()));
        check(bar != null, "ata binince eylem çubuğu yazısı görünmeli");
        EkrandaBuyuler.LOGGER.info("[eylem-çubuğu] yazı {}–{} ({}–{}), blok {}–{}, satır {}", bar.top(), bar.left(),
                bar.right(), bar.bottom(), layout.top(), layout.bottom(), texts(lines));
        check(!lines.isEmpty() && lines.get(0).kind() == ColorRule.CURSE, "yazı varken de liste olmalı, lanet üstte: " + texts(lines));
        check(layout.bottom() <= bar.top(), "blok (alt " + layout.bottom() + ") eylem çubuğu yazısının (" + bar.top() + ") üstünde kalmalı");
        int barTop = bar.top();

        // Yazı kaybolunca liste normal yerine (binek canının üstü) döner
        context.waitFor(mc -> HudState.actionBar(mc, mc.getWindow().getGuiScaledWidth(),
                mc.getWindow().getGuiScaledHeight()) == null);
        select(context, 1);
        lines = lines(context);
        screenshot(context, "09-binek-cani");
        layout = lastLayout(context);
        check(layout.bottom() > barTop, "yazı kaybolunca blok aşağı, normal yerine dönmeli (alt " + layout.bottom() + ")");
        int[] t = context.computeOnClient(mc -> {
            int h = mc.getWindow().getGuiScaledHeight();
            StatusBars bars = HudState.statusBars(mc);
            return new int[] {bars.vehicleHearts(), bars.rightTop(h), bars.leftTop(h), h};
        });
        EkrandaBuyuler.LOGGER.info("[binek] kalp {}, sağ sütun üstü h−{}, sol h−{}, blok {}–{}, satır {}",
                t[0], t[3] - t[1], t[3] - t[2], layout.top(), layout.bottom(), texts(lines));
        check(t[0] == 30, "binek canı 30 kalp olmalı: " + t[0]);
        check(t[1] == t[3] - 59, "sağ sütun (3 sıra binek canı) h−59 olmalı: h−" + (t[3] - t[1]));
        check(!lines.isEmpty() && lines.get(0).kind() == ColorRule.CURSE, "binekte de liste olmalı, lanet üstte: " + texts(lines));
        check(layout.bottom() <= t[1], "blok (alt " + layout.bottom() + ") binek canının (" + t[1] + ") üstünde kalmalı");
        server.runCommand("ride @p dismount");
        server.runCommand("kill @e[tag=binek]");
        // Atın düşürdüğü deri toplanmasın (9. yuva testlerde "boş el")
        server.runCommand("kill @e[type=minecraft:item]");
        context.waitTicks(2);
    }
}
