package com.freelancer.gemplugin.gems;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public enum GemType {
    STRENGTH("Strength Gem", NamedTextColor.RED, Material.RED_DYE),
    LIGHTNING("Lightning Gem", NamedTextColor.YELLOW, Material.YELLOW_DYE),
    WIND("Wind Gem", NamedTextColor.WHITE, Material.WHITE_DYE),
    ENDER("Ender Gem", NamedTextColor.DARK_PURPLE, Material.PURPLE_DYE);

    private final String name;
    private final NamedTextColor color;
    private final Material material;

    GemType(String name, NamedTextColor color, Material material) {
        this.name = name;
        this.color = color;
        this.material = material;
    }

    public String getName() { return name; }
    public NamedTextColor getColor() { return color; }
    public Material getMaterial() { return material; }

    public ItemStack createItem(boolean upgraded) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("Soulbound Gem", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, true));
            if (upgraded) {
                lore.add(Component.text("Ability 2: ", NamedTextColor.GRAY).append(Component.text("UNLOCKED", NamedTextColor.GREEN)));
            } else {
                lore.add(Component.text("Ability 2: ", NamedTextColor.GRAY).append(Component.text("LOCKED", NamedTextColor.RED)));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
