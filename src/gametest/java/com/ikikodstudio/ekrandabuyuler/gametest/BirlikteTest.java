package com.ikikodstudio.ekrandabuyuler.gametest;

import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.check;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.hotbar;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.lastLayout;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.screenshot;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.select;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.setWindow;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.texts;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.HudState;
import com.ikikodstudio.ekrandabuyuler.compat.InventoryModPanels;
import com.ikikodstudio.ekrandabuyuler.compat.McCompat;
import com.ikikodstudio.ekrandabuyuler.core.BlockFit;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.core.ForeignPanels;
import com.ikikodstudio.ekrandabuyuler.core.InventoryArea;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * Ekranda Envanter ile birlikte (./test.sh gametest-birlikte). Ekranda Envanter'e derleme bağımlılığı yok: panel
 * alanları yansıtmayla okunur ({@code EkrandaEnvanter.HUD.lastRects()}); yüklü değilse test atlanır.
 * - 1920×1080, GUI 2 ve 4, dolu envanter: blok hiçbir panelle kesişmez (15).
 * - a–e (1708×960 → 427×240, kullanıcının penceresi): satır sayıları kalıcı beklentiler; en az bir büyü, yalnızca
 *   "+K daha" asla; blok, gerçekten çizilen panel alanlarıyla ve durum çubuklarıyla kesişmez (d hariç: orada yer
 *   yok, "en az bir büyü" kuralı panele birkaç piksel girer).
 * - f/g: envanter paneli Ekranda Envanter'in yerleşim düzenleyicisinde gerçek fareyle sürüklenir (uzağa / adın hizasına).
 * - Panel bilgisi okunamazsa (sınıf ya da metot yok): çökme yok, bir kez uyarı, panel yokmuş gibi (yalnız durum çubukları).
 */
public final class BirlikteTest implements FabricClientGameTest {
    private static final String EE_ID = "ekrandaenvanter";
    private static final String EE_CLASS = "com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter";
    private static final String EE_LAYOUT = "com.ikikodstudio.ekrandaenvanter.screen.LayoutScreen";

    /** a–e için beklenen satır sayısı ("+K daha" dahil), 427×240 arayüzde, satır 9 px. */
    private static final Map<String, Integer> EXPECTED = Map.of("a", 5, "b", 3, "c", 3, "d", 2, "e", 5);

    private double windowScale;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!FabricLoader.getInstance().isModLoaded(EE_ID)) {
            EkrandaBuyuler.LOGGER.info("[birlikte] Ekranda Envanter yüklü değil; test atlandı");
            return;
        }
        TestSupport.switchLanguage(context, "tr_tr");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestSupport.setupWorld(context, world);
            fillInventory(world);
            hotbar(world, 1, TestSupport.SWORD_7);
            context.waitTicks(2);

            for (int scale : new int[] {2, 4}) {
                setWindow(context, 1920, 1080, scale);
                select(context, 1);
                screenshot(context, "15-birlikte-gui" + scale);
                EnchantmentHud.Layout layout = lastLayout(context);
                List<ForeignPanels.Panel> panels = context.computeOnClient(mc -> eePanels());
                check(layout.lines().size() == 5, "GUI " + scale + ": 5 satır olmalı: " + texts(layout.lines()));
                check(layout.lines().get(0).kind() == ColorRule.CURSE,
                        "GUI " + scale + ": lanet en üstte olmalı: " + texts(layout.lines()));
                check(panels.stream().anyMatch(p -> p.id().equals("INVENTORY")),
                        "GUI " + scale + ": Ekranda Envanter'in envanter paneli görünmeli: " + panels);
                for (ForeignPanels.Panel p : panels) {
                    check(!intersects(layout, new BlockFit.Box(p.x(), p.y(), p.x() + p.width(), p.y() + p.height())),
                            "GUI " + scale + ": blok " + layout + " ile panel " + p + " çakışıyor");
                }
            }

            setWindow(context, Scenarios.WIDTH, Scenarios.HEIGHT, 0);
            windowScale = context.computeOnClient(mc ->
                    (double) mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth());
            for (Scenarios.Scenario s : Scenarios.ALL) {
                Scenarios.prepare(context, world, s);
                screenshot(context, s.file());
                EnchantmentHud.Layout layout = lastLayout(context);
                int expected = EXPECTED.get(s.key());
                checkRules(s.key(), layout, expected);
                if (!s.key().equals("d")) checkNoOverlap(context, s.key(), layout);
                else checkStatusBars(context, s.key(), layout);
            }

            movedPanel(context, world);
            brokenReader(context, world);
            setWindow(context, 854, 480, 0);
        }
    }

    /** Satır sayısı, en az bir büyü, yalnızca "+K daha" asla, lanet en üstte. */
    private static void checkRules(String key, EnchantmentHud.Layout layout, int expected) {
        List<EnchantmentHud.Line> lines = layout.lines();
        EkrandaBuyuler.LOGGER.info("[senaryo] {}: {} satır {}; blok x {}..{} y {}..{}", key, lines.size(), texts(lines),
                layout.left(), layout.right(), layout.top(), layout.bottom());
        check(lines.size() == expected, key + ": " + expected + " satır olmalı: " + texts(lines));
        check(lines.stream().anyMatch(l -> !l.text().getString().startsWith("+")),
                key + ": en az bir büyü satırı olmalı (yalnızca \"+K daha\" olmamalı): " + texts(lines));
        check(lines.get(0).kind() == ColorRule.CURSE, key + ": lanet en üstte olmalı: " + texts(lines));
    }

    /** Blok; Ekranda Envanter'in gerçekten çizilen alanlarıyla ve durum çubuklarıyla kesişmez. */
    private static void checkNoOverlap(ClientGameTestContext context, String key, EnchantmentHud.Layout layout) {
        List<BlockFit.Box> drawn = context.computeOnClient(BirlikteTest::eeDrawnAreas);
        for (BlockFit.Box b : drawn) {
            check(!intersects(layout, b), key + ": blok " + layout + " ile çizilen panel alanı " + b + " çakışıyor");
        }
        checkStatusBars(context, key, layout);
    }

    private static void checkStatusBars(ClientGameTestContext context, String key, EnchantmentHud.Layout layout) {
        List<BlockFit.Box> bars = context.computeOnClient(mc -> HudState.statusBars(mc)
                .columns(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()));
        for (BlockFit.Box b : bars) {
            check(!intersects(layout, b), key + ": blok " + layout + " durum çubuğu " + b + " ile çakışıyor");
        }
    }

    /** Yerleşim düzenleyicide envanter panelini gerçek fareyle taşı: önce uzağa (f), sonra adın hizasına (g). */
    private void movedPanel(ClientGameTestContext context, TestSingleplayerContext world) {
        Scenarios.Scenario full = Scenarios.ALL.get(1); // b: dolu envanter
        Scenarios.prepare(context, world, full);
        ForeignPanels.Panel inv = inventoryRect(context);

        // f: sağ üste taşı → blok artık panelden kaçmaz, 5 satır
        drag(context, inv, 120, -70);
        ForeignPanels.Panel moved = inventoryRect(context);
        check(moved.x() == inv.x() + 120 && moved.y() == inv.y() - 70, "panel sağ üste taşınmalıydı: " + inv + " → " + moved);
        Scenarios.prepare(context, world, full);
        screenshot(context, "senaryo-f-panel-tasindi");
        EnchantmentHud.Layout layout = lastLayout(context);
        checkRules("f", layout, 5);
        checkNoOverlap(context, "f", layout);

        // g: adın hizasına (kısayol çubuğunun hemen üstü) taşı → blok panelin üstüne kalkar, yer yok → 1 büyü + "+K"
        drag(context, moved, inv.x() - moved.x(), 150 - moved.y());
        ForeignPanels.Panel low = inventoryRect(context);
        check(low.y() == 150, "panel y=150'ye taşınmalıydı: " + low);
        Scenarios.prepare(context, world, full);
        screenshot(context, "senaryo-g-panel-asagida");
        layout = lastLayout(context);
        checkRules("g", layout, 2);
        checkNoOverlap(context, "g", layout);

        // Varsayılana dön (Ekranda Envanter'in kendi düğmesi)
        openLayoutEditor(context);
        context.clickScreenButton("ekrandaenvanter.layout.reset");
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitFor(mc -> McCompat.screen(mc) == null);
        context.waitTicks(2);
        check(inventoryRect(context).equals(inv), "panel varsayılan yerine dönmeliydi: " + inventoryRect(context));
    }

    /**
     * Panel bilgisi okunamazsa: çökme yok, günlüğe tek uyarı, panel yokmuş gibi (yalnız durum çubuklarından kaçılır).
     * Dolu envanterde (b) normalde 3 satır; okunamayınca referanstaki gibi 5 satır.
     */
    private static void brokenReader(ClientGameTestContext context, TestSingleplayerContext world) {
        String[][] cases = {{EE_CLASS + "YokBoyleSinif", "HUD", "lastRects"}, {EE_CLASS, "HUD", "lastRectsYok"}};
        for (String[] c : cases) {
            AtomicInteger warnings = new AtomicInteger();
            InventoryModPanels broken = InventoryModPanels.of(c[0], c[1], c[2], msg -> {
                warnings.incrementAndGet();
                EkrandaBuyuler.LOGGER.warn("[bozuk-okuma] {}", msg);
            });
            context.runOnClient(mc -> EnchantmentHud.INSTANCE.setOtherPanels(broken));
            Scenarios.prepare(context, world, Scenarios.ALL.get(1));
            context.waitTicks(10); // birçok kare çizilsin
            EnchantmentHud.Layout layout = lastLayout(context);
            String name = c[0].substring(c[0].lastIndexOf('.') + 1) + "." + c[2];
            check(broken.failed(), name + ": okuma başarısız sayılmalı");
            check(warnings.get() == 1, name + ": tek uyarı yazılmalı, yazılan: " + warnings.get());
            checkRules("bozuk " + name, layout, 5);
            checkStatusBars(context, "bozuk " + name, layout);
        }
        context.runOnClient(mc -> EnchantmentHud.INSTANCE.setOtherPanels(InventoryModPanels.ekrandaEnvanter()));
        Scenarios.prepare(context, world, Scenarios.ALL.get(1));
        check(lastLayout(context).lines().size() == 3, "okuyucu geri gelince dolu envanterde yine 3 satır olmalı");
    }

    private void drag(ClientGameTestContext context, ForeignPanels.Panel from, int dx, int dy) {
        openLayoutEditor(context);
        double fx = from.x() + from.width() / 2.0, fy = from.y() + from.height() / 2.0;
        context.getInput().setCursorPos(fx * windowScale, fy * windowScale);
        context.waitTick();
        context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTick();
        int steps = 10;
        for (int i = 1; i <= steps; i++) {
            context.getInput().setCursorPos((fx + dx * i / (double) steps) * windowScale,
                    (fy + dy * i / (double) steps) * windowScale);
            context.waitTick();
        }
        context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(2);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitFor(mc -> McCompat.screen(mc) == null);
        context.waitTicks(2);
    }

    /** Ekranda Envanter'in yerleşim düzenleyicisi (oyuncunun ayar ekranından açtığı ekranın aynısı). */
    private static void openLayoutEditor(ClientGameTestContext context) {
        context.runOnClient(mc -> {
            try {
                Screen screen = (Screen) Class.forName(EE_LAYOUT).getConstructor(Screen.class).newInstance((Screen) null);
                McCompat.setScreen(mc, screen);
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("Ekranda Envanter yerleşim düzenleyicisi açılamadı", e);
            }
        });
        context.waitFor(mc -> McCompat.screen(mc) != null && McCompat.screen(mc).getClass().getName().equals(EE_LAYOUT));
        context.waitTicks(2);
    }

    private static ForeignPanels.Panel inventoryRect(ClientGameTestContext context) {
        return context.computeOnClient(mc -> eePanels().stream().filter(p -> p.id().equals("INVENTORY")).findFirst()
                .orElseThrow(() -> new AssertionError("envanter paneli bulunamadı")));
    }

    private static boolean intersects(EnchantmentHud.Layout l, BlockFit.Box b) {
        return l.left() < b.right() && b.left() < l.right() && l.top() < b.bottom() && b.top() < l.bottom();
    }

    /** Envanterin 27 yuvası, zırh ve yan el dolu (Ekranda Envanter'in envanter ve ekipman panelleri görünsün). */
    private static void fillInventory(TestSingleplayerContext world) {
        var server = world.getServer();
        String[] items = {"minecraft:oak_log 64", "minecraft:cobblestone 64", "minecraft:iron_ingot 32",
                "minecraft:bread 16", "minecraft:torch 48", "minecraft:arrow 64", "minecraft:diamond 5",
                "minecraft:redstone 40", "minecraft:glass 20"};
        for (int i = 0; i < 27; i++) {
            server.runCommand("item replace entity @a inventory." + i + " with " + items[i % items.length]);
        }
        server.runCommand("item replace entity @a armor.head with minecraft:diamond_helmet");
        server.runCommand("item replace entity @a armor.chest with minecraft:diamond_chestplate");
        server.runCommand("item replace entity @a armor.legs with minecraft:diamond_leggings");
        server.runCommand("item replace entity @a armor.feet with minecraft:diamond_boots");
        server.runCommand("item replace entity @a weapon.offhand with minecraft:shield");
    }

    /**
     * Ekranda Envanter'in gerçekten çizdiği alanlar, testin kendi hesabıyla: envanter panelinde yalnızca dolu
     * yuvalar (core/InventoryArea), diğer panellerin tamamı.
     */
    private static List<BlockFit.Box> eeDrawnAreas(Minecraft mc) {
        boolean[] occupied = new boolean[27];
        for (int i = 0; i < 27; i++) occupied[i] = !mc.player.getInventory().getItem(9 + i).isEmpty();
        List<BlockFit.Box> out = new ArrayList<>();
        for (ForeignPanels.Panel p : eePanels()) {
            if (p.id().equals("INVENTORY")) {
                BlockFit.Box b = InventoryArea.drawnArea(p, occupied);
                if (b != null) out.add(b);
            } else {
                out.add(new BlockFit.Box(p.x(), p.y(), p.x() + p.width(), p.y() + p.height()));
            }
        }
        return out;
    }

    /** Ekranda Envanter'in son karede çizdiği paneller (boş yer tutucular hariç), doğrudan yansıtmayla. */
    private static List<ForeignPanels.Panel> eePanels() {
        try {
            Object hud = Class.forName(EE_CLASS).getField("HUD").get(null);
            List<?> rects = (List<?>) hud.getClass().getMethod("lastRects").invoke(hud);
            List<ForeignPanels.Panel> out = new ArrayList<>();
            for (Object r : rects) {
                Class<?> c = r.getClass();
                if ((boolean) call(c, r, "placeholder")) continue;
                out.add(new ForeignPanels.Panel(String.valueOf(call(c, r, "id")), (int) call(c, r, "x"),
                        (int) call(c, r, "y"), (int) call(c, r, "width"), (int) call(c, r, "height")));
            }
            return out;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Ekranda Envanter panel alanları okunamadı", e);
        }
    }

    private static Object call(Class<?> c, Object target, String name) throws ReflectiveOperationException {
        Method m = c.getMethod(name);
        return m.invoke(target);
    }
}
