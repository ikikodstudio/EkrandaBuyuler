package com.ikikodstudio.ekrandabuyuler.gametest;

import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.check;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.hotbar;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.lastLayout;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.screenshot;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.select;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.setWindow;
import static com.ikikodstudio.ekrandabuyuler.gametest.TestSupport.texts;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.core.ColorRule;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;

/**
 * 5. adım: Ekranda Envanter ile birlikte (./test.sh gametest-birlikte). Envanter dolu, zırh giyili, elde 7 büyülü
 * kılıç; 1920×1080'de GUI ölçeği 2 ve 4. Bizim blok, Ekranda Envanter'in o karede çizdiği hiçbir panelle kesişmemeli.
 * Ekranda Envanter'e derleme bağımlılığı yok: panel alanları yansıtmayla okunur
 * ({@code EkrandaEnvanter.HUD.lastRects()}). Ekranda Envanter yüklü değilse test atlanır.
 */
public final class BirlikteTest implements FabricClientGameTest {
    private static final String EE_ID = "ekrandaenvanter";

    /** Ekranda Envanter panelinin karedeki alanı. */
    private record Panel(String id, int x, int y, int width, int height) {}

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
                List<Panel> panels = context.computeOnClient(mc -> eePanels());
                check(!layout.lines().isEmpty(), "GUI " + scale + ": liste çizilmeli");
                check(layout.lines().get(0).kind() == ColorRule.CURSE,
                        "GUI " + scale + ": lanet en üstte olmalı: " + texts(layout.lines()));
                check(panels.stream().anyMatch(p -> p.id().equals("INVENTORY")),
                        "GUI " + scale + ": Ekranda Envanter'in envanter paneli görünmeli: " + panels);
                for (Panel p : panels) {
                    boolean overlap = layout.left() < p.x() + p.width() && p.x() < layout.right()
                            && layout.top() < p.y() + p.height() && p.y() < layout.bottom();
                    check(!overlap, "GUI " + scale + ": blok " + layout + " ile panel " + p + " çakışıyor");
                }
                EkrandaBuyuler.LOGGER.info("[birlikte] GUI {}: {} satır, blok x {}..{} y {}..{}; paneller {}", scale,
                        layout.lines().size(), layout.left(), layout.right(), layout.top(), layout.bottom(), panels);
            }
            setWindow(context, 854, 480, 0);
        }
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

    /** Ekranda Envanter'in son karede çizdiği paneller (boş yer tutucular hariç). */
    private static List<Panel> eePanels() {
        try {
            Object hud = Class.forName("com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter").getField("HUD").get(null);
            List<?> rects = (List<?>) hud.getClass().getMethod("lastRects").invoke(hud);
            List<Panel> out = new ArrayList<>();
            for (Object r : rects) {
                Class<?> c = r.getClass();
                if ((boolean) call(c, r, "placeholder")) continue;
                out.add(new Panel(String.valueOf(call(c, r, "id")), (int) call(c, r, "x"), (int) call(c, r, "y"),
                        (int) call(c, r, "width"), (int) call(c, r, "height")));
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
