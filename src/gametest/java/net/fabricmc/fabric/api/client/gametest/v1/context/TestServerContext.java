package net.fabricmc.fabric.api.client.gametest.v1.context;

import com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyHarness;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.server.MinecraftServer;

/** 1.21–1.21.3 uyum katmanı (bkz. FabricClientGameTest): tek oyunculu sunucuda çalıştırma. */
public final class TestServerContext {
    private final LegacyHarness harness;

    TestServerContext(LegacyHarness harness) {
        this.harness = harness;
    }

    public void runCommand(String command) {
        harness.command(command);
    }

    public void runOnServer(Consumer<MinecraftServer> action) {
        harness.computeOnServer(s -> {
            action.accept(s);
            return null;
        });
    }

    public <T> T computeOnServer(Function<MinecraftServer, T> function) {
        return harness.computeOnServer(function);
    }
}
