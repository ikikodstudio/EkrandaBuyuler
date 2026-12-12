package com.ikikodstudio.ekrandabuyuler.gametest.mixin;

import com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyHarness;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * YALNIZCA 1.21–1.21.3 oyun testi (jar'a girmez): çizilen her kareyi sayar (başlık ekranında da). Görüntü, çizim
 * belleğinde yeni bir kare olduğundan emin olunca alınır (gametest/legacy/LegacyHarness).
 */
@Mixin(GameRenderer.class)
public abstract class LegacyFrameMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void ekrandabuyuler$countFrame(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        LegacyHarness.frameRendered();
    }
}
