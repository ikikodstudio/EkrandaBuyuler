package com.ikikodstudio.ekrandabuyuler.core;

import java.util.Set;

/**
 * Eşyanın ipucu gizleme bilgisi (oyunun "tooltip_display" bileşeni, Minecraft'tan bağımsız hali).
 * Eşya büyülerini ipucunda gizliyorsa bizim liste de o büyüleri göstermez; tüm ipucu gizliyse hiçbirini.
 *
 * @param hideTooltip       tüm ipucu gizli
 * @param hiddenComponents  ipucunda gizlenen bileşenlerin kimlikleri ("minecraft:enchantments" gibi)
 */
public record TooltipVisibility(boolean hideTooltip, Set<String> hiddenComponents) {
    public static final String ENCHANTMENTS = "minecraft:enchantments";
    public static final String STORED_ENCHANTMENTS = "minecraft:stored_enchantments";
    public static final TooltipVisibility DEFAULT = new TooltipVisibility(false, Set.of());

    public TooltipVisibility {
        hiddenComponents = Set.copyOf(hiddenComponents);
    }

    /** Vanilya TooltipDisplay.shows ile aynı kural. */
    public boolean shows(String componentId) {
        return !hideTooltip && !hiddenComponents.contains(componentId);
    }

    public boolean showsEnchantments() {
        return shows(ENCHANTMENTS);
    }

    public boolean showsStoredEnchantments() {
        return shows(STORED_ENCHANTMENTS);
    }
}
