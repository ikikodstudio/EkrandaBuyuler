//? if <1.21.6 {
/*package com.ikikodstudio.ekrandabuyuler.compat.mixin;

import com.ikikodstudio.ekrandabuyuler.compat.GuiCanvas;
import com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/^*
 * Yalnızca 1.21–1.21.5 (bu dosya diğer sürümlerde tümüyle yorum satırıdır; mixin listesinde de yalnızca bu
 * sürümlerde bulunur). Neden: Fabric'te eşya adı HUD parçası 1.21.6'da geldi (HELD_ITEM_TOOLTIP); öncesinde
 * 1.21.6+'daki replaceElement sarmalayıcısının aynısı, vanilya çağrısının sarılmasıyla yapılır. Vanilya ad çizimi
 * olduğu gibi çağrılır (liste yoksa görüntü vanilyayla aynı).
 ^/
@Mixin(Gui.class)
public abstract class SelectedItemNameMixin {
    @WrapOperation(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;)V"))
    private void ekrandabuyuler$wrapSelectedItemName(Gui gui, GuiGraphics graphics, Operation<Void> original) {
        Minecraft mc = Minecraft.getInstance();
        EnchantmentHud.INSTANCE.render(new GuiCanvas(graphics, mc.font), mc, () -> original.call(gui, graphics));
    }
}
*///?}
