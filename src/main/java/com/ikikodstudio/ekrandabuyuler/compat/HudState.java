package com.ikikodstudio.ekrandabuyuler.compat;

import com.ikikodstudio.ekrandabuyuler.compat.mixin.OverlayMessageAccessor;
import com.ikikodstudio.ekrandabuyuler.core.ActionBar;
import com.ikikodstudio.ekrandabuyuler.core.BlockFit;
import com.ikikodstudio.ekrandabuyuler.core.CrosshairClearance.IndicatorMode;
import com.ikikodstudio.ekrandabuyuler.core.StatusBars;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
//? if >=1.21.11 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
// 1.21.11: saldırı menzili bileşeni (öncesinde yok; gösterge yalnızca hedefe bakar)
//? if >=1.21.11 {
import net.minecraft.world.item.component.AttackRange;
//?}

/**
 * HUD'daki vanilya öğelerinin o anki durumu (26.2 Hud kodunun aynası): durum çubukları ve saldırı göstergesi.
 * Hesap core/StatusBars ve core/CrosshairClearance'ta; burada yalnızca oyundan okunur.
 */
public final class HudState {
    private HudState() {}

    /** Kısayol çubuğu üstündeki çubuklar (Hud.extractPlayerHealth / getVehicleMaxHearts). */
    public static StatusBars statusBars(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) return StatusBars.NONE;
        boolean playerBars = mc.gameMode != null && mc.gameMode.canHurtPlayer();
        int vehicleHearts = 0;
        if (player.getVehicle() instanceof LivingEntity vehicle && vehicle.showVehicleHealth()) {
            vehicleHearts = Math.min((int) (vehicle.getMaxHealth() + 0.5f) / 2, 30);
        }
        boolean air = player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply();
        return new StatusBars(playerBars, (float) player.getAttributeValue(Attributes.MAX_HEALTH), player.getHealth(),
                player.getAbsorptionAmount(), player.getArmorValue(), air, vehicleHearts);
    }

    /**
     * Eylem çubuğu yazısı görünüyorsa kapladığı alan (core/ActionBar), yoksa null. Vanilya yazıyı süre > 0 iken çizer
     * (son 20 tikte solarak).
     */
    public static BlockFit.Box actionBar(Minecraft mc, int guiWidth, int guiHeight) {
        // 26.2: Gui → Hud
        //? if >=26.2 {
        Object owner = mc.gui.hud;
        //?} else {
        /*Object owner = mc.gui;
        *///?}
        OverlayMessageAccessor overlay = (OverlayMessageAccessor) owner;
        Component message = overlay.ekrandabuyuler$overlayMessage();
        if (message == null || overlay.ekrandabuyuler$overlayMessageTime() <= 0) return null;
        return ActionBar.box(guiWidth, guiHeight, mc.font.width(message));
    }

    public static IndicatorMode indicatorMode(Minecraft mc) {
        AttackIndicatorStatus status = mc.options.attackIndicator().get();
        return switch (status) {
            case CROSSHAIR -> IndicatorMode.CROSSHAIR;
            case HOTBAR -> IndicatorMode.HOTBAR;
            case OFF -> IndicatorMode.OFF;
        };
    }

    /** Nişangâhın altındaki büyük (16×16) saldırı göstergesi çiziliyor mu (Hud.extractCrosshair koşulu). */
    public static boolean fullAttackIndicator(Minecraft mc) {
        LocalPlayer player = mc.player;
        Entity target = mc.crosshairPickEntity;
        if (player == null || !(target instanceof LivingEntity) || player.getAttackStrengthScale(0) < 1) return false;
        if (player.getCurrentItemAttackStrengthDelay() <= 5 || !target.isAlive()) return false;
        //? if >=1.21.11 {
        AttackRange range = player.getActiveItem().get(DataComponents.ATTACK_RANGE);
        return range == null || mc.hitResult != null && range.isInRange(player, mc.hitResult.getLocation());
        //?} else {
        /*return true;
        *///?}
    }
}
