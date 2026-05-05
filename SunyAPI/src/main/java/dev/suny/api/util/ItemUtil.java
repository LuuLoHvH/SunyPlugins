package dev.suny.api.util;

import dev.suny.api.message.ColorUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Helpers para criação e manipulação de {@link ItemStack}.
 * Compatível 1.8 → latest. Não usa NBT direto pra evitar problemas de NMS entre versões.
 */
public final class ItemUtil {

    private ItemUtil() { }

    /** Cria um item com nome e lore (já com cores traduzidas). */
    public static ItemStack create(Material material, String displayName, String... lore) {
        return create(material, 1, displayName, Arrays.asList(lore));
    }

    public static ItemStack create(Material material, int amount, String displayName, List<String> lore) {
        if (material == null) material = Material.STONE;
        ItemStack item = new ItemStack(material, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (displayName != null) meta.setDisplayName(ColorUtil.translate(displayName));
            if (lore != null && !lore.isEmpty()) {
                List<String> colored = new ArrayList<>(lore.size());
                for (String l : lore) colored.add(ColorUtil.translate(l));
                meta.setLore(colored);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    /** Resolve um {@link Material} pelo nome, com fallback. */
    public static Material material(String name, Material fallback) {
        if (name == null) return fallback;
        try {
            return Material.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    /** True se o item tem qualquer encantamento. */
    public static boolean isEnchanted(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        if (item.getEnchantments() != null && !item.getEnchantments().isEmpty()) return true;
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.hasEnchants();
    }

    public static boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR || item.getAmount() <= 0;
    }
}
