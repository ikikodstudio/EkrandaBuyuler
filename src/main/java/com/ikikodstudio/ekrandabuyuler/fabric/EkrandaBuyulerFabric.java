package com.ikikodstudio.ekrandabuyuler.fabric;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.GuiCanvas;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Fabric istemci giriş noktası. Yükleyiciye özel kod yalnızca bu pakette bulunur. */
public final class EkrandaBuyulerFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EkrandaBuyuler.init(FabricLoader.getInstance().getConfigDir());

        // Tikin BAŞINDA: vanilya Hud.tick tuşlar işlenmeden önce çalışır; tikin sonunda ilerletmek, kısayol
        // tuşuyla yuva değişince bir tik erken başlatıyordu (TimerSyncTest yakaladı)
        ClientTickEvents.START_CLIENT_TICK.register(EnchantmentHud.INSTANCE::tick);
        registerHud();
    }

    /**
     * Mixin yok: vanilya eşya adı öğesi sarmalanır. Liste yoksa vanilya öğesi olduğu gibi çizilir;
     * varsa ad yukarı kaydırılarak çizilir ve büyüler altına eklenir.
     */
    private static void registerHud() {
        // 26.1–26.3: HudElement.extractRenderState(GuiGraphicsExtractor, DeltaTracker)
        HudElementRegistry.replaceElement(VanillaHudElements.HELD_ITEM_TOOLTIP, vanilla -> (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            EnchantmentHud.INSTANCE.render(new GuiCanvas(graphics, mc.font), mc,
                    () -> vanilla.extractRenderState(graphics, delta));
        });
    }
}
