package com.freelancer.gemplugin.manager;

import com.freelancer.gemplugin.GemPlugin;
import com.freelancer.gemplugin.gems.GemType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Random;

public class GemManager {
    private final GemPlugin plugin;
    private final NamespacedKey gemTypeKey;
    private final NamespacedKey upgradedKey;
    private final Random random = new Random();

    public GemManager(GemPlugin plugin) {
        this.plugin = plugin;
        this.gemTypeKey = new NamespacedKey(plugin, "gem_type");
        this.upgradedKey = new NamespacedKey(plugin, "gem_upgraded");
    }

    public void giveRandomGem(Player player) {
        GemType type = GemType.values()[random.nextInt(GemType.values().length)];
        playRevealAnimation(player, type);
    }

    private void playRevealAnimation(Player player, GemType finalType) {
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 40) { // ~2 seconds
                    this.cancel();
                    ItemStack gem = finalType.createItem(false);
                    applyMetadata(gem, finalType, false);
                    player.getInventory().addItem(gem);
                    player.showTitle(net.kyori.adventure.title.Title.title(
                        Component.text("GEM REVEALED", NamedTextColor.GOLD).decoration(net.kyori.adventure.text.format.TextDecoration.BOLD, true),
                        Component.text("You received: ", NamedTextColor.GRAY).append(Component.text(finalType.getName(), finalType.getColor()))
                    ));
                    player.getWorld().playSound(player.getLocation(), org.bukkit.Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
                    player.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 100, 1, 1, 1, 0.2);
                    return;
                }

                // Spinning effect
                GemType displayType = GemType.values()[ticks % GemType.values().length];
                player.sendActionBar(Component.text("Rolling for Gem: ", NamedTextColor.GRAY)
                    .append(Component.text(displayType.getName(), displayType.getColor()).decoration(net.kyori.adventure.text.format.TextDecoration.BOLD, true)));
                
                player.getWorld().playSound(player.getLocation(), org.bukkit.Sound.BLOCK_NOTE_BLOCK_HAT, 0.5f, 1.5f);
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 2);
    }

    public void applyMetadata(ItemStack item, GemType type, boolean upgraded) {
        var meta = item.getItemMeta();
        if (meta == null) return;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(gemTypeKey, PersistentDataType.STRING, type.name());
        pdc.set(upgradedKey, PersistentDataType.BOOLEAN, upgraded);
        item.setItemMeta(meta);
    }

    public GemType getGemType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String name = item.getItemMeta().getPersistentDataContainer().get(gemTypeKey, PersistentDataType.STRING);
        return name == null ? null : GemType.valueOf(name);
    }

    public boolean isUpgraded(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Boolean upgraded = item.getItemMeta().getPersistentDataContainer().get(upgradedKey, PersistentDataType.BOOLEAN);
        return upgraded != null && upgraded;
    }

    public ItemStack getPlayerGem(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (getGemType(item) != null) return item;
        }
        return null;
    }
}
