package net.fabricmc.fabric.api.client.gametest.v1.context;

import com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyHarness;

/** 1.21–1.21.3 uyum katmanı (bkz. FabricClientGameTest). Kapatınca dünyadan çıkılır. */
public final class TestSingleplayerContext implements AutoCloseable {
    private final LegacyHarness harness;
    private final TestServerContext server;
    private final TestClientWorldContext clientWorld;

    public TestSingleplayerContext(LegacyHarness harness) {
        this.harness = harness;
        this.server = new TestServerContext(harness);
        this.clientWorld = new TestClientWorldContext(harness);
    }

    public TestServerContext getServer() {
        return server;
    }

    public TestClientWorldContext getClientWorld() {
        return clientWorld;
    }

    @Override
    public void close() {
        harness.leaveWorld();
    }
}
