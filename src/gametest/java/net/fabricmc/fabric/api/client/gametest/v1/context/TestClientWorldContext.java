package net.fabricmc.fabric.api.client.gametest.v1.context;

import com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyHarness;

/** 1.21–1.21.3 uyum katmanı (bkz. FabricClientGameTest). */
public final class TestClientWorldContext {
    private final LegacyHarness harness;

    TestClientWorldContext(LegacyHarness harness) {
        this.harness = harness;
    }

    public int waitForChunksRender() {
        return harness.waitForChunksRender();
    }
}
