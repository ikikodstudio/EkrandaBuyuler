package com.ikikodstudio.ekrandabuyuler.fabric;

import com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Fabric istemci giriş noktası. Yükleyiciye özel kod yalnızca bu pakette bulunur. */
public final class EkrandaBuyulerFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EkrandaBuyuler.init(FabricLoader.getInstance().getConfigDir());
    }
}
