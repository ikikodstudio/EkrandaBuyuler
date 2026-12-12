package com.ikikodstudio.ekrandabuyuler.gametest;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Yalnızca ./test.sh gametest-referans: referans modlar (git'e girmeyen yan-modlar/referans/) yüklüyken a–e
 * senaryolarının görüntüsü. Bizim liste kapatılır (yalnızca referans görünsün; ayar dosyaya yazılmaz).
 * Referans modların kaynak koduna bakılmaz; yalnızca oyundaki görüntüleri karşılaştırılır.
 */
public final class ReferansTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Scenarios.referenceMode()) return;
        context.runOnClient(mc -> EkrandaBuyuler.settings().enabled = false);
        TestSupport.switchLanguage(context, "tr_tr");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestSupport.setupWorld(context, world);
            TestSupport.setWindow(context, Scenarios.WIDTH, Scenarios.HEIGHT, 0);
            for (Scenarios.Scenario s : Scenarios.ALL) {
                Scenarios.prepare(context, world, s);
                TestSupport.screenshot(context, s.file());
            }
            TestSupport.setWindow(context, 854, 480, 0);
        }
        context.runOnClient(mc -> EkrandaBuyuler.settings().enabled = true);
    }
}
