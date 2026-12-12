package net.fabricmc.fabric.api.client.gametest.v1.context;

import com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyHarness;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** 1.21–1.21.3 uyum katmanı (bkz. FabricClientGameTest). Süreler tik cinsinden. */
public final class ClientGameTestContext {
    public static final int DEFAULT_TIMEOUT = 10 * 60 * 20;

    private final LegacyHarness harness;
    private final TestInput input;

    public ClientGameTestContext(LegacyHarness harness) {
        this.harness = harness;
        this.input = new TestInput(harness);
    }

    public void waitTick() {
        harness.waitTicks(1);
    }

    public void waitTicks(int ticks) {
        harness.waitTicks(ticks);
    }

    public int waitFor(Predicate<Minecraft> predicate) {
        return harness.waitFor(predicate, DEFAULT_TIMEOUT);
    }

    public int waitFor(Predicate<Minecraft> predicate, int timeout) {
        return harness.waitFor(predicate, timeout);
    }

    public int waitForScreen(Class<? extends Screen> type) {
        return harness.waitFor(mc -> type == null ? mc.screen == null : type.isInstance(mc.screen), DEFAULT_TIMEOUT);
    }

    public void clickScreenButton(String translationKey) {
        harness.clickScreenButton(translationKey);
    }

    public Path takeScreenshot(String name) {
        return takeScreenshot(TestScreenshotOptions.of(name));
    }

    public Path takeScreenshot(TestScreenshotOptions options) {
        return harness.screenshot(options.name(), options.counterPrefix());
    }

    public TestInput getInput() {
        return input;
    }

    public TestWorldBuilder worldBuilder() {
        return new TestWorldBuilder(harness);
    }

    public void runOnClient(Consumer<Minecraft> action) {
        harness.computeOnClient(mc -> {
            action.accept(mc);
            return null;
        });
    }

    public <T> T computeOnClient(Function<Minecraft, T> function) {
        return harness.computeOnClient(function);
    }
}
