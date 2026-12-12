package net.fabricmc.fabric.api.client.gametest.v1.world;

import com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyHarness;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** 1.21–1.21.3 uyum katmanı (bkz. FabricClientGameTest): Fabric'in "tutarlı ayarlar" dünyası. */
public final class TestWorldBuilder {
    private final LegacyHarness harness;

    public TestWorldBuilder(LegacyHarness harness) {
        this.harness = harness;
    }

    public TestSingleplayerContext create() {
        harness.createWorld();
        return new TestSingleplayerContext(harness);
    }
}
