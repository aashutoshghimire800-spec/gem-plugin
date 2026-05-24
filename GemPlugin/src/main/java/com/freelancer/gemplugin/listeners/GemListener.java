package com.freelancer.gemplugin.listeners;

import com.freelancer.gemplugin.GemPlugin;
import com.freelancer.gemplugin.gems.GemType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Iterator;

public class GemListener implements Listener {
    private final GemPlugin plugin;

    public GemListener(GemPlugin plugin) {
        this.plugin = plugin;
        
        // Passive Task
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                applyPassives(player);
            }
        }, 0L, 20L);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (plugin.getAbilityManager().isDomainBlock(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockExplode(org.bukkit.event.block.BlockExplodeEvent event) {
        event.blockList().removeIf(block -> plugin.getAbilityManager().isDomainBlock(block.getLocation()));
    }

    @EventHandler
    public void onEntityExplode(org.bukkit.event.entity.EntityExplodeEvent event) {
        event.blockList().removeIf(block -> plugin.getAbilityManager().isDomainBlock(block.getLocation()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (plugin.getGemManager().getPlayerGem(player) == null) {
            plugin.getGemManager().giveRandomGem(player);
            player.sendMessage(Component.text("You have been rewarded with a soulbound gem!", NamedTextColor.GOLD));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (plugin.getGemManager().getGemType(event.getItemDrop().getItemStack()) != null) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Component.text("You cannot drop your soulbound gem!", NamedTextColor.RED));
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Iterator<ItemStack> it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemStack item = it.next();
            if (plugin.getGemManager().getGemType(item) != null) {
                it.remove();
                event.getItemsToKeep().add(item);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        Player player = event.getPlayer();
        GemType gemType = plugin.getGemManager().getGemType(item);
        
        // Handle Gem Upgrade
        Component displayName = item.getItemMeta().displayName();
        if (displayName != null) {
            String plainName = PlainTextComponentSerializer.plainText().serialize(displayName);
            if (item.getType() == Material.NETHER_STAR && plainName.equals("Gem Upgrade")) {
                ItemStack gem = plugin.getGemManager().getPlayerGem(player);
                if (gem != null && !plugin.getGemManager().isUpgraded(gem)) {
                    GemType type = plugin.getGemManager().getGemType(gem);
                    item.setAmount(item.getAmount() - 1);
                    plugin.getGemManager().applyMetadata(gem, type, true);
                    
                    // Update item display
                    ItemStack newGem = type.createItem(true);
                    plugin.getGemManager().applyMetadata(newGem, type, true);
                    gem.setItemMeta(newGem.getItemMeta());

                    player.sendMessage(Component.text("Your gem has been upgraded!", NamedTextColor.GREEN));
                    player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation(), 50, 1, 1, 1, 0.1);
                    event.setCancelled(true);
                    return;
                }
            }
        }

        // Handle Ability Binds (Left/Right Click)
        if (gemType != null) {
            String prefix = player.isSneaking() ? "SHIFT_" : "";
            if (event.getAction().name().contains("RIGHT_CLICK")) {
                plugin.getBindingManager().triggerBind(player, prefix + "RIGHT_CLICK");
            } else if (event.getAction().name().contains("LEFT_CLICK")) {
                plugin.getBindingManager().triggerBind(player, prefix + "LEFT_CLICK");
            }
        }
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        String action = player.isSneaking() ? "SHIFT_SWAP" : "SWAP";
        plugin.getBindingManager().triggerBind(player, action);
    }

    @EventHandler
    public void onDropTrigger(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        String action = player.isSneaking() ? "SHIFT_DROP" : "DROP";
        plugin.getBindingManager().triggerBind(player, action);
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        if (event.getItem().getType() == Material.MILK_BUCKET) {
            Player player = event.getPlayer();
            if (player.hasPotionEffect(PotionEffectType.NAUSEA)) {
                player.sendMessage(Component.text("You drank milk, but the domain's power lingers...", NamedTextColor.DARK_PURPLE));
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 2400, 1));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 2400, 1));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 2400, 1));
                }, 1L);
            }
        }
    }

    private void applyPassives(Player player) {
        ItemStack gem = plugin.getGemManager().getPlayerGem(player);
        if (gem == null) return;
        GemType type = plugin.getGemManager().getGemType(gem);

        switch (type) {
            case STRENGTH -> player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 1));
            case WIND -> player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1));
            case ENDER -> player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 0));
            case LIGHTNING -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 40, 0));
                player.getWorld().spawnParticle(Particle.DUST, player.getLocation().add(0, 1, 0), 5, 0.3, 0.5, 0.3, new Particle.DustOptions(Color.YELLOW, 1));
            }
        }
    }
}
