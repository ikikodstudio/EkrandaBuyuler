package com.ikikodstudio.ekrandabuyuler.gametest;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Referans karşılaştırması ve birlikte testi için ortak senaryolar (a–e). Pencere 1708×960: kullanıcının gerçek
 * oyunundaki boyut (otomatik GUI ölçeği 4 → arayüz 427×240). Elde yalnızca 7 büyülü lanetli kılıç (yuva 1).
 */
final class Scenarios {
    private Scenarios() {}

    static final int WIDTH = 1708, HEIGHT = 960;

    record Scenario(String key, String name, boolean fullInventory, boolean armor, boolean absorption, boolean creative) {
        String file() {
            return "senaryo-" + key + "-" + name;
        }
    }

    static final List<Scenario> ALL = List.of(
            new Scenario("a", "bos-envanter", false, false, false, false),
            new Scenario("b", "dolu-envanter", true, false, false, false),
            new Scenario("c", "zirh-emilim-bos-envanter", false, true, true, false),
            new Scenario("d", "zirh-emilim-dolu-envanter", true, true, true, false),
            new Scenario("e", "yaratici", false, true, false, true));

    /** Referans modlar (Held Item Info, Inventory HUD+) yüklü mü: ./test.sh gametest-referans. */
    static boolean referenceMode() {
        return FabricLoader.getInstance().isModLoaded("held-item-info")
                || FabricLoader.getInstance().isModLoaded("inventoryhud");
    }

    /** Senaryonun durumunu kurar ve kılıca geçer (ad ve liste görünür). */
    static void prepare(ClientGameTestContext context, TestSingleplayerContext world, Scenario s) {
        var server = world.getServer();
        server.runCommand("clear @a");
        server.runCommand("effect clear @a");
        server.runCommand("gamemode " + (s.creative() ? "creative" : "survival") + " @a");
        TestSupport.hotbar(world, 0, TestSupport.SWORD_7);
        if (s.armor()) {
            server.runCommand("item replace entity @a armor.head with minecraft:diamond_helmet");
            server.runCommand("item replace entity @a armor.chest with minecraft:diamond_chestplate");
            server.runCommand("item replace entity @a armor.legs with minecraft:diamond_leggings");
            server.runCommand("item replace entity @a armor.feet with minecraft:diamond_boots");
        }
        // Emilim X: 40 can = 20 sarı kalp = 2 fazladan kalp sırası (toplam 3 sıra)
        if (s.absorption()) server.runCommand("effect give @a minecraft:absorption infinite 9 true");
        if (s.fullInventory()) {
            String[] items = {"minecraft:oak_log 64", "minecraft:cobblestone 64", "minecraft:iron_ingot 32",
                    "minecraft:bread 16", "minecraft:torch 48", "minecraft:arrow 64", "minecraft:diamond 5",
                    "minecraft:redstone 40", "minecraft:glass 20"};
            for (int i = 0; i < 27; i++) {
                server.runCommand("item replace entity @a inventory." + i + " with " + items[i % items.length]);
            }
        }
        context.waitTicks(5);
        TestSupport.select(context, 0);
    }
}
