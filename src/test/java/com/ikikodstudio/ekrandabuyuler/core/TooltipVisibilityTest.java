package com.ikikodstudio.ekrandabuyuler.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class TooltipVisibilityTest {
    @Test
    void varsayilandaHepsiGorunur() {
        assertTrue(TooltipVisibility.DEFAULT.showsEnchantments());
        assertTrue(TooltipVisibility.DEFAULT.showsStoredEnchantments());
    }

    @Test
    void buyulerGizliyseGosterilmez() {
        TooltipVisibility v = new TooltipVisibility(false, Set.of(TooltipVisibility.ENCHANTMENTS));
        assertFalse(v.showsEnchantments());
        assertTrue(v.showsStoredEnchantments());
    }

    @Test
    void kitabinSakladigiBuyulerGizliyseGosterilmez() {
        TooltipVisibility v = new TooltipVisibility(false, Set.of(TooltipVisibility.STORED_ENCHANTMENTS));
        assertTrue(v.showsEnchantments());
        assertFalse(v.showsStoredEnchantments());
    }

    @Test
    void tumIpucuGizliyseHicbiriGosterilmez() {
        TooltipVisibility v = new TooltipVisibility(true, Set.of());
        assertFalse(v.showsEnchantments());
        assertFalse(v.showsStoredEnchantments());
    }

    @Test
    void baskaBilesenGizliOlmasiEtkilemez() {
        TooltipVisibility v = new TooltipVisibility(false, Set.of("minecraft:attribute_modifiers", "minecraft:unbreakable"));
        assertTrue(v.showsEnchantments());
    }
}
