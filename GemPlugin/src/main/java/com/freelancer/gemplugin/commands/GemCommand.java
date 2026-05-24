package com.freelancer.gemplugin.commands;

import com.freelancer.gemplugin.GemPlugin;
import com.freelancer.gemplugin.gems.GemType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GemCommand implements CommandExecutor, TabCompleter {
    private final GemPlugin plugin;

    public GemCommand(GemPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;
        if (!player.hasPermission("gemplugin.admin")) {
            player.sendMessage(Component.text("You do not have permission to use this command!", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(Component.text("-----------------------------------", NamedTextColor.GRAY));
            player.sendMessage(Component.text("Gem Admin Commands", NamedTextColor.GOLD).decoration(net.kyori.adventure.text.format.TextDecoration.BOLD, true));
            player.sendMessage(Component.text("/gem give <type>", NamedTextColor.YELLOW).append(Component.text(" - Give a specific gem", NamedTextColor.GRAY)));
            player.sendMessage(Component.text("/gem upgrade_item", NamedTextColor.YELLOW).append(Component.text(" - Give a Gem Upgrade item", NamedTextColor.GRAY)));
            player.sendMessage(Component.text("/gem cooldown clear <player> <1|2|all>", NamedTextColor.YELLOW).append(Component.text(" - Clear cooldowns", NamedTextColor.GRAY)));
            player.sendMessage(Component.text("-----------------------------------", NamedTextColor.GRAY));
            return true;
        }

        if (args[0].equalsIgnoreCase("cooldown") && args.length >= 4) {
            if (args[1].equalsIgnoreCase("clear")) {
                Player target = org.bukkit.Bukkit.getPlayer(args[2]);
                if (target == null) {
                    player.sendMessage(Component.text("Player not found!", NamedTextColor.RED));
                    return true;
                }
                String type = args[3].toLowerCase();
                if (type.equals("all")) {
                    plugin.getAbilityManager().clearCooldown(target, 0);
                } else {
                    try {
                        int num = Integer.parseInt(type);
                        plugin.getAbilityManager().clearCooldown(target, num);
                    } catch (NumberFormatException e) {
                        player.sendMessage(Component.text("Invalid ability number! Use 1, 2, or all", NamedTextColor.RED));
                        return true;
                    }
                }
                player.sendMessage(Component.text("Cleared cooldowns for " + target.getName(), NamedTextColor.GREEN));
                return true;
            }
        }

        if (args[0].equalsIgnoreCase("give")) {
            if (args.length < 2) {
                player.sendMessage(Component.text("Usage: /gem give <STRENGTH|LIGHTNING|WIND|ENDER>", NamedTextColor.RED));
                return true;
            }
            try {
                GemType type = GemType.valueOf(args[1].toUpperCase());
                ItemStack item = type.createItem(false);
                plugin.getGemManager().applyMetadata(item, type, false);
                player.getInventory().addItem(item);
                player.sendMessage(Component.text("Gave you a ", NamedTextColor.GREEN).append(Component.text(type.getName(), type.getColor())));
            } catch (IllegalArgumentException e) {
                player.sendMessage(Component.text("Invalid Gem Type! Available: STRENGTH, LIGHTNING, WIND, ENDER", NamedTextColor.RED));
            }
        } else if (args[0].equalsIgnoreCase("upgrade_item")) {
            ItemStack upgradeItem = new ItemStack(Material.NETHER_STAR);
            ItemMeta meta = upgradeItem.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text("Gem Upgrade", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
                upgradeItem.setItemMeta(meta);
            }
            player.getInventory().addItem(upgradeItem);
            player.sendMessage(Component.text("Gave you a ", NamedTextColor.GREEN).append(Component.text("Gem Upgrade", NamedTextColor.GOLD)).append(Component.text(" item!", NamedTextColor.GREEN)));
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return Arrays.asList("give", "upgrade_item", "cooldown").stream()
                .filter(s -> s.startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("give")) {
                return Arrays.stream(GemType.values())
                    .map(Enum::name)
                    .filter(s -> s.startsWith(args[1].toUpperCase()))
                    .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("cooldown")) {
                return Arrays.asList("clear").stream()
                    .filter(s -> s.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
            }
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("cooldown") && args[1].equalsIgnoreCase("clear")) {
            return null; // Player suggestions
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("cooldown") && args[1].equalsIgnoreCase("clear")) {
            return Arrays.asList("1", "2", "all").stream()
                .filter(s -> s.startsWith(args[3].toLowerCase()))
                .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
