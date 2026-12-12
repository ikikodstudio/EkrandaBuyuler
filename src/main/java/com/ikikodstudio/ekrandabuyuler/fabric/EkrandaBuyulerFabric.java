package com.ikikodstudio.ekrandabuyuler.fabric;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import com.ikikodstudio.ekrandabuyuler.compat.GuiCanvas;
import com.ikikodstudio.ekrandabuyuler.compat.InventoryModPanels;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import com.ikikodstudio.ekrandabuyuler.input.ModKeys;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
// 26.1: KeyMappingHelper (önceden KeyBindingHelper)
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Fabric istemci giriş noktası. Yükleyiciye özel kod yalnızca bu pakette bulunur. */
public final class EkrandaBuyulerFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EkrandaBuyuler.init(FabricLoader.getInstance().getConfigDir());
        // Ekranda Envanter yüklüyse liste onun gerçekten çizilen panel alanlarından kaçar
        if (FabricLoader.getInstance().isModLoaded("ekrandaenvanter")) {
            EnchantmentHud.INSTANCE.setOtherPanels(InventoryModPanels.ekrandaEnvanter());
        }

        // Tikin BAŞINDA: vanilya Hud.tick tuşlar işlenmeden önce çalışır; tikin sonunda ilerletmek, kısayol
        // tuşuyla yuva değişince bir tik erken başlatıyordu (TimerSyncTest yakaladı)
        ClientTickEvents.START_CLIENT_TICK.register(EnchantmentHud.INSTANCE::tick);
        registerHud();

        //? if >=26.1 {
        KeyMappingHelper.registerKeyMapping(ModKeys.create());
        //?} else {
        /*KeyBindingHelper.registerKeyBinding(ModKeys.create());
        *///?}
        ClientTickEvents.END_CLIENT_TICK.register(ModKeys::tick);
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
