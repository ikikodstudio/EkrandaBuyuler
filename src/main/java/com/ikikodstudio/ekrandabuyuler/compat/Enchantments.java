package com.ikikodstudio.ekrandabuyuler.compat;

import com.ikikodstudio.ekrandabuyuler.core.TooltipVisibility;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
// 1.21.5: tooltip_display bileşeni (öncesinde hide_tooltip bileşeni + büyü bileşeninin show_in_tooltip alanı)
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** Eşyadaki büyüleri oyunun kendi ipucu kurallarıyla okur (sıra, ad, seviye, gizleme). */
public final class Enchantments {
    private Enchantments() {}

    /**
     * Tek büyü. {@code name}: oyunun kendi çevirisi, renksiz ("Keskinlik V"; tek seviyeli büyüde seviye yok).
     */
    public record Entry(Component name, boolean curse, int level, int maxLevel) {}

    /** Eşyanın büyüleri, sonra (büyülü kitapta) saklanan büyüler. İpucunda gizlenen bileşenler atlanır. */
    public static List<Entry> read(ItemStack stack, HolderLookup.Provider registries) {
        List<Entry> out = new ArrayList<>();
        if (stack.isEmpty()) return out;
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        TooltipVisibility visibility = visibility(stack, enchantments, stored);
        if (visibility.showsEnchantments()) addAll(out, enchantments, registries);
        if (visibility.showsStoredEnchantments()) addAll(out, stored, registries);
        return out;
    }

    /** Eşyanın ipucu gizleme bilgisi → Minecraft'tan bağımsız kural (core/TooltipVisibility). */
    private static TooltipVisibility visibility(ItemStack stack, ItemEnchantments enchantments, ItemEnchantments stored) {
        //? if >=1.21.5 {
        return visibility(stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT));
        //?} else {
        /*// 1.21.5 öncesi: hide_tooltip tüm ipucunu gizler; büyü bileşenleri show_in_tooltip alanını kendisi taşır
        // (alan paket içi; equals onu da karşılaştırdığı için withTooltip(true) ile eşitlik = gösteriliyor).
        // hide_additional_tooltip saklanan büyüleri gizlemez (vanilya kitap ipucu ItemEnchantments'tan gelir).
        Set<String> hidden = new HashSet<>();
        if (!enchantments.equals(enchantments.withTooltip(true))) hidden.add(TooltipVisibility.ENCHANTMENTS);
        if (!stored.equals(stored.withTooltip(true))) hidden.add(TooltipVisibility.STORED_ENCHANTMENTS);
        return new TooltipVisibility(stack.has(DataComponents.HIDE_TOOLTIP), hidden);
        *///?}
    }

    //? if >=1.21.5 {
    /** Oyunun TooltipDisplay bileşeni → Minecraft'tan bağımsız kural (core/TooltipVisibility). */
    public static TooltipVisibility visibility(TooltipDisplay display) {
        Set<String> hidden = new HashSet<>();
        for (DataComponentType<?> type : display.hiddenComponents()) {
            Identifier id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
            if (id != null) hidden.add(id.toString());
        }
        return new TooltipVisibility(display.hideTooltip(), hidden);
    }
    //?}

    /**
     * Vanilya ItemEnchantments.addToTooltip sırası: önce "minecraft:tooltip_order" etiketindeki sırayla,
     * sonra etikette olmayanlar.
     */
    private static void addAll(List<Entry> out, ItemEnchantments enchantments, HolderLookup.Provider registries) {
        if (enchantments.isEmpty()) return;
        HolderSet<Enchantment> order = tooltipOrder(registries);
        for (Holder<Enchantment> holder : order) {
            int level = enchantments.getLevel(holder);
            if (level > 0) out.add(entry(holder, level));
        }
        for (var e : enchantments.entrySet()) {
            if (!order.contains(e.getKey())) out.add(entry(e.getKey(), e.getIntValue()));
        }
    }

    private static HolderSet<Enchantment> tooltipOrder(HolderLookup.Provider registries) {
        if (registries == null) return HolderSet.empty();
        Optional<HolderSet.Named<Enchantment>> tag = registries.lookup(Registries.ENCHANTMENT)
                .flatMap(r -> r.get(EnchantmentTags.TOOLTIP_ORDER));
        return tag.<HolderSet<Enchantment>>map(t -> t).orElse(HolderSet.empty());
    }

    /** Vanilya Enchantment.getFullname ile aynı metin, ama renksiz (rengi biz veririz). */
    private static Entry entry(Holder<Enchantment> holder, int level) {
        Enchantment e = holder.value();
        MutableComponent name = e.description().copy();
        if (level != 1 || e.getMaxLevel() != 1) {
            name.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + level));
        }
        return new Entry(name, holder.is(EnchantmentTags.CURSE), level, e.getMaxLevel());
    }
}
