package com.ikikodstudio.ekrandabuyuler.gametest.mixin;

import com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyHarness;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * YALNIZCA 1.21–1.21.3 oyun testi (jar'a girmez): testin "basılı tuttuğu" tuşlar oyunun tuş durumu sorgusunda da
 * basılı görünsün (Fabric'in 1.21.4+ oyun testi aynısını yapar). Ör. Ctrl/Cmd basılıyken B (anlatıcı kısayolu).
 */
@Mixin(InputConstants.class)
public abstract class LegacyKeyStateMixin {
    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
    private static void ekrandabuyuler$heldKeys(long window, int key, CallbackInfoReturnable<Boolean> cir) {
        if (LegacyHarness.HELD_KEYS.contains(key)) cir.setReturnValue(true);
    }
}
