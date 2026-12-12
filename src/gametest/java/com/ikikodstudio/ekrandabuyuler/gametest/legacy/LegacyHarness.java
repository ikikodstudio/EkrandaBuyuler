package com.ikikodstudio.ekrandabuyuler.gametest.legacy;

import com.ikikodstudio.ekrandabuyuler.gametest.compat.LegacyCompat;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 1.21–1.21.3 oyun testi düzeneği: Fabric'in istemci oyun testi API'sinin (1.21.4+) testlerimizin kullandığı kadarı
 * (net.fabricmc…gametest.v1 uyum katmanı bunu çağırır). Testler ayrı iş parçacığında çalışır; oyunla ilgili her şey
 * istemci (ya da sunucu) iş parçacığına gönderilip sonucu beklenir. Oyun serbest akar (Fabric'teki gibi tik tik
 * kilitlenmez); bekleme koşulları her istemci tikinin SONUNDA denetlenir, böylece tam tik değeri kaçmaz.
 * Pencere boyutu sanaldır (gerçek pencere değişmez, çizim hedefi istenen boyuta getirilir; retina ekranda da görüntü
 * istenen piksel boyutunda). Görüntü oyunun kendi çizim belleğinden alınır; ekran izni gerekmez.
 * Yalnızca geliştirme ortamında (oyun Mojang adlarıyla) çalışır; özel alan/yöntemlere adla erişilir.
 */
public final class LegacyHarness {
    static final Logger LOG = LoggerFactory.getLogger("ekrandabuyuler/eski-test");
    private static final long TIMEOUT_MS = 120_000;
    /** Basılı tutulan tuşlar: gametest/mixin/LegacyKeyStateMixin oyunun tuş durumu sorgusuna bunları "basılı" verir. */
    public static final Set<Integer> HELD_KEYS = ConcurrentHashMap.newKeySet();

    final Minecraft mc = Minecraft.getInstance();
    private final Path screenshots;
    private final AtomicLong ticks = new AtomicLong();
    private static final AtomicLong frames = new AtomicLong();
    private volatile Waiter waiter;
    private int counter;
    private int worldCounter;

    private record Waiter(Predicate<Minecraft> predicate, CompletableFuture<Void> done) {}

    LegacyHarness(Path screenshots) {
        this.screenshots = screenshots;
    }

    // ---- oyun olayları (istemci iş parçacığı) ----

    void onTickEnd(Minecraft m) {
        ticks.incrementAndGet();
        Waiter w = waiter;
        if (w == null || w.done.isDone()) return;
        try {
            if (w.predicate.test(m)) w.done.complete(null);
        } catch (Throwable t) {
            w.done.completeExceptionally(t);
        }
    }

    /** gametest/mixin/LegacyFrameMixin: her kare çizildikten sonra. */
    public static void frameRendered() {
        frames.incrementAndGet();
    }

    // ---- istemci / sunucu iş parçacığı ----

    public <T> T computeOnClient(Function<Minecraft, T> f) {
        if (mc.isSameThread()) return f.apply(mc);
        return await(CompletableFuture.supplyAsync(() -> f.apply(mc), mc));
    }

    public <T> T computeOnServer(Function<MinecraftServer, T> f) {
        MinecraftServer server = computeOnClient(Minecraft::getSingleplayerServer);
        if (server == null) throw new AssertionError("tek oyunculu sunucu yok");
        return await(CompletableFuture.supplyAsync(() -> f.apply(server), server));
    }

    public void command(String cmd) {
        computeOnServer(s -> {
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), cmd);
            return null;
        });
    }

    private static <T> T await(CompletableFuture<T> future) {
        try {
            return future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() instanceof java.util.concurrent.CompletionException ce ? ce.getCause() : e.getCause();
            if (cause instanceof Error err) throw err;
            if (cause instanceof RuntimeException re) throw re;
            throw new RuntimeException(cause);
        } catch (InterruptedException | TimeoutException e) {
            throw new AssertionError("oyun " + TIMEOUT_MS / 1000 + " sn içinde yanıt vermedi", e);
        }
    }

    // ---- bekleme ----

    public void waitTicks(int n) {
        long target = ticks.get() + n;
        waitUntil(() -> ticks.get() >= target, n + " tik");
    }

    /** Koşul önce hemen, sonra her tikin sonunda denetlenir. Dönen değer: beklenen tik sayısı. */
    public int waitFor(Predicate<Minecraft> predicate, int timeoutTicks) {
        if (computeOnClient(predicate::test)) return 0;
        long start = ticks.get();
        Waiter w = new Waiter(predicate, new CompletableFuture<>());
        waiter = w;
        try {
            waitUntil(() -> w.done.isDone() || ticks.get() - start > timeoutTicks, "koşul");
            if (!w.done.isDone()) throw new AssertionError("koşul " + timeoutTicks + " tikte sağlanmadı");
            w.done.join();
            return (int) (ticks.get() - start);
        } finally {
            waiter = null;
        }
    }

    private void waitFrames(int n) {
        long target = frames.get() + n;
        waitUntil(() -> frames.get() >= target, n + " kare");
    }

    private static void waitUntil(BooleanSupplier condition, String what) {
        long end = System.currentTimeMillis() + TIMEOUT_MS;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > end) throw new AssertionError("beklenen olmadı: " + what);
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                throw new AssertionError("kesildi", e);
            }
        }
    }

    // ---- dünya ----

    /** Fabric'in "tutarlı ayarlar" dünyası: düz, tohum 1, yapı yok, gün/hava döngüsü ve yaratık doğması kapalı. */
    public void createWorld() {
        String name = "ekrandabuyuler-test-" + (++worldCounter);
        computeOnClient(m -> {
            GameRules rules = LegacyCompat.gameRules();
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            m.createWorldOpenFlows().createFreshLevel(name,
                    new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.NORMAL, true, rules, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(1L, false, false),
                    registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
                            .getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    new TitleScreen());
            return null;
        });
        waitFor(m -> m.level != null && m.player != null && m.screen == null, 60 * 20);
    }

    /** Fabric'teki gibi önce bağlantı, sonra dünya kapanır; başlık ekranına dönülür. */
    public void leaveWorld() {
        computeOnClient(m -> {
            if (m.level != null) m.level.disconnect();
            m.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")), false);
            return null;
        });
        waitFor(m -> m.level == null && m.getSingleplayerServer() == null, 60 * 20);
        computeOnClient(m -> {
            m.setScreen(new TitleScreen());
            return null;
        });
    }

    public int waitForChunksRender() {
        return waitFor(m -> m.level != null && m.levelRenderer.hasRenderedAllSections(), 60 * 20);
    }

    // ---- ekran ----

    public Path screenshot(String name, boolean counterPrefix) {
        waitFrames(2);
        NativeImage image = computeOnClient(m -> Screenshot.takeScreenshot(m.getMainRenderTarget()));
        String file = counterPrefix ? String.format("%04d_%s", ++counter, name) : name;
        try (image) {
            Files.createDirectories(screenshots);
            Path out = screenshots.resolve(file + ".png");
            image.writeToFile(out);
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Sanal pencere: alanlar istenen boyuta yazılır, oyun yeniden boyutlandırılır (GUI ölçeği, çizim hedefi). */
    public void resize(int width, int height) {
        computeOnClient(m -> {
            Window w = m.getWindow();
            setInt(w, "width", width);
            setInt(w, "height", height);
            setInt(w, "framebufferWidth", width);
            setInt(w, "framebufferHeight", height);
            m.resizeDisplay();
            return null;
        });
        waitFrames(2);
    }

    /** Açık ekranda yazısı verilen çeviri anahtarını içeren düğmeye gerçek fare girdisiyle tıklar. */
    public void clickScreenButton(String key) {
        double[] pos = computeOnClient(m -> {
            AbstractWidget w = findWidget(m.screen, key);
            if (w == null) throw new AssertionError("düğme bulunamadı: " + key + " (" + m.screen + ")");
            Window win = m.getWindow();
            double sx = (double) win.getScreenWidth() / win.getGuiScaledWidth();
            double sy = (double) win.getScreenHeight() / win.getGuiScaledHeight();
            return new double[] {(w.getX() + w.getWidth() / 2.0) * sx, (w.getY() + w.getHeight() / 2.0) * sy};
        });
        cursor(pos[0], pos[1]);
        mouse(InputConstants.MOUSE_BUTTON_LEFT, true);
        mouse(InputConstants.MOUSE_BUTTON_LEFT, false);
    }

    private static AbstractWidget findWidget(GuiEventListener parent, String key) {
        if (!(parent instanceof ContainerEventHandler container)) return null;
        for (GuiEventListener child : container.children()) {
            if (child instanceof AbstractWidget w && w.visible && w.active && mentions(w.getMessage(), key)) return w;
            AbstractWidget inner = findWidget(child, key);
            if (inner != null) return inner;
        }
        return null;
    }

    private static boolean mentions(Component c, String key) {
        if (c.getContents() instanceof TranslatableContents t) {
            if (t.getKey().equals(key)) return true;
            for (Object arg : t.getArgs()) {
                if (arg instanceof Component inner && mentions(inner, key)) return true;
            }
        }
        for (Component sibling : c.getSiblings()) {
            if (mentions(sibling, key)) return true;
        }
        return false;
    }

    // ---- girdi (oyunun kendi işleyicilerine) ----

    public void key(int key, boolean press) {
        if (press) HELD_KEYS.add(key);
        int mods = modifiers();
        if (!press) HELD_KEYS.remove(key);
        computeOnClient(m -> {
            m.keyboardHandler.keyPress(m.getWindow().getWindow(), key, 0, press ? InputConstants.PRESS : InputConstants.RELEASE, mods);
            return null;
        });
    }

    public void mouse(int button, boolean press) {
        int mods = modifiers();
        computeOnClient(m -> {
            invoke(m.mouseHandler, "onPress", new Class<?>[] {long.class, int.class, int.class, int.class},
                    m.getWindow().getWindow(), button, press ? InputConstants.PRESS : InputConstants.RELEASE, mods);
            return null;
        });
    }

    public void cursor(double x, double y) {
        computeOnClient(m -> {
            invoke(m.mouseHandler, "onMove", new Class<?>[] {long.class, double.class, double.class},
                    m.getWindow().getWindow(), x, y);
            return null;
        });
    }

    /** Basılı tutulan değiştirici tuşlar (GLFW değiştirici bitleri: Shift 1, Ctrl 2, Alt 4, Super 8). */
    private static int modifiers() {
        int mods = 0;
        if (HELD_KEYS.contains(InputConstants.KEY_LSHIFT) || HELD_KEYS.contains(InputConstants.KEY_RSHIFT)) mods |= 1;
        if (HELD_KEYS.contains(InputConstants.KEY_LCONTROL) || HELD_KEYS.contains(InputConstants.KEY_RCONTROL)) mods |= 2;
        if (HELD_KEYS.contains(InputConstants.KEY_LALT) || HELD_KEYS.contains(InputConstants.KEY_RALT)) mods |= 4;
        if (HELD_KEYS.contains(InputConstants.KEY_LWIN) || HELD_KEYS.contains(InputConstants.KEY_RWIN)) mods |= 8;
        return mods;
    }

    // ---- yansıtma (geliştirme ortamında Mojang adları) ----

    private static void setInt(Object target, String name, int value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.setInt(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(name, e);
        }
    }

    private static void invoke(Object target, String name, Class<?>[] types, Object... args) {
        try {
            Method m = target.getClass().getDeclaredMethod(name, types);
            m.setAccessible(true);
            m.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(name, e);
        }
    }
}
