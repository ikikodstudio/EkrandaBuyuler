package net.fabricmc.fabric.api.client.gametest.v1;

import com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyHarness;

/** 1.21–1.21.3 uyum katmanı (bkz. FabricClientGameTest): oyunun kendi tuş/fare işleyicilerine sahte girdi. */
public final class TestInput {
    private final LegacyHarness harness;

    public TestInput(LegacyHarness harness) {
        this.harness = harness;
    }

    public void holdKey(int key) {
        harness.key(key, true);
    }

    public void releaseKey(int key) {
        harness.key(key, false);
    }

    public void pressKey(int key) {
        harness.key(key, true);
        harness.key(key, false);
    }

    public void holdMouse(int button) {
        harness.mouse(button, true);
    }

    public void releaseMouse(int button) {
        harness.mouse(button, false);
    }

    public void pressMouse(int button) {
        harness.mouse(button, true);
        harness.mouse(button, false);
    }

    /** Pencere koordinatı (sanal pencere: çizim pikseliyle aynı). */
    public void setCursorPos(double x, double y) {
        harness.cursor(x, y);
    }

    /** Sanal pencere boyutu: gerçek pencere değişmez, çizim hedefi bu boyuta getirilir (Fabric'teki gibi). */
    public void resizeWindow(int width, int height) {
        harness.resize(width, height);
    }
}
