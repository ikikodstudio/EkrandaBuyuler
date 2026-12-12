package net.fabricmc.fabric.api.client.gametest.v1.screenshot;

/** 1.21–1.21.3 uyum katmanı (bkz. FabricClientGameTest). Kısmi tik sabitlenemez; değer yok sayılır. */
public final class TestScreenshotOptions {
    private final String name;
    private boolean counterPrefix = true;

    private TestScreenshotOptions(String name) {
        this.name = name;
    }

    public static TestScreenshotOptions of(String name) {
        return new TestScreenshotOptions(name);
    }

    public TestScreenshotOptions disableCounterPrefix() {
        counterPrefix = false;
        return this;
    }

    public TestScreenshotOptions withTickDelta(float tickDelta) {
        return this;
    }

    public String name() {
        return name;
    }

    public boolean counterPrefix() {
        return counterPrefix;
    }
}
