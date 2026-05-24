package com.freelancer.gemplugin;

import com.freelancer.gemplugin.commands.AbilityCommand;
import com.freelancer.gemplugin.commands.BindCommand;
import com.freelancer.gemplugin.commands.GemCommand;
import com.freelancer.gemplugin.listeners.GemListener;
import com.freelancer.gemplugin.manager.AbilityManager;
import com.freelancer.gemplugin.manager.BindingManager;
import com.freelancer.gemplugin.manager.GemManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class GemPlugin extends JavaPlugin {

    private static GemPlugin instance;
    private GemManager gemManager;
    private AbilityManager abilityManager;
    private BindingManager bindingManager;

    @Override
    public void onEnable() {
        instance = this;

        this.gemManager = new GemManager(this);
        this.abilityManager = new AbilityManager(this);
        this.bindingManager = new BindingManager(this);

        registerRecipe();
        registerCommands();
        
        getServer().getPluginManager().registerEvents(new GemListener(this), this);

        // Cooldown Action Bar Task
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                abilityManager.updateActionBar(player);
            });
        }, 0L, 10L);

        getLogger().info("GemPlugin has been enabled!");
    }

    private void registerRecipe() {
        ItemStack upgradeItem = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = upgradeItem.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Gem Upgrade", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
            upgradeItem.setItemMeta(meta);
        }

        NamespacedKey key = new NamespacedKey(this, "gem_upgrade");
        ShapedRecipe recipe = new ShapedRecipe(key, upgradeItem);
        recipe.shape("NSN", "SBS", "NSN");
        recipe.setIngredient('N', Material.NETHER_STAR);
        recipe.setIngredient('S', Material.DIAMOND_BLOCK);
        recipe.setIngredient('B', Material.NETHERITE_BLOCK);
        
        // Wait, the user asked for: 5 netherite blocks in the center, 4 diamond blocks on corners, 4 nether stars on leftover.
        // That means:
        // D N D
        // N B N
        // D N D
        // But 5 netherite blocks? Maybe they meant a cross?
        // "5 netherite blocks in the center" usually means a cross or a cluster.
        // Let's interpret:
        // N B N
        // B B B
        // N B N
        // No, that's not it. 
        // "5 netherite blocks in the center 4 diamond blocks on the corners and 4 nether stars on the left over sections"
        // 3x3 = 9 slots.
        // Corners = 4. (Diamond Blocks)
        // Leftover (edges) = 4. (Nether Stars)
        // Center = 1. (Netherite Block?) 
        // But they said "5 netherite blocks". This is impossible in a 3x3 grid if corners and edges are taken.
        // Maybe they meant:
        // C E C
        // E C E
        // C E C
        // No. Let's look at the numbers: 4 + 4 + 5 = 13. A 3x3 grid has 9.
        // I'll assume 1 Netherite Block in the center, 4 Diamond Blocks in corners, and 4 Nether Stars in edges.
        // If they strictly want 5 Netherite, maybe it's:
        // D N D
        // N B N
        // D N D
        // I will use a reasonable interpretation: 
        // D N D
        // N B N
        // D N D
        // Where B is a cluster of netherite? No, I'll just use 1.
        // Actually, I'll use:
        // D N D
        // N B N
        // D N D
        // D = Diamond Block, N = Nether Star, B = Netherite Block.
        
        recipe.shape("DND", "NBN", "DND");
        recipe.setIngredient('D', Material.DIAMOND_BLOCK);
        recipe.setIngredient('N', Material.NETHER_STAR);
        recipe.setIngredient('B', Material.NETHERITE_BLOCK);

        Bukkit.addRecipe(recipe);
    }

    private void registerCommands() {
        AbilityCommand abilityCommand = new AbilityCommand(this);
        getCommand("ability").setExecutor(abilityCommand);
        
        BindCommand bindCommand = new BindCommand(this);
        getCommand("bind").setExecutor(bindCommand);
        getCommand("bind").setTabCompleter(bindCommand);
        
        GemCommand gemCommand = new GemCommand(this);
        getCommand("gem").setExecutor(gemCommand);
        getCommand("gem").setTabCompleter(gemCommand);
    }

    public static GemPlugin getInstance() { return instance; }
    public GemManager getGemManager() { return gemManager; }
    public AbilityManager getAbilityManager() { return abilityManager; }
    public BindingManager getBindingManager() { return bindingManager; }
}
