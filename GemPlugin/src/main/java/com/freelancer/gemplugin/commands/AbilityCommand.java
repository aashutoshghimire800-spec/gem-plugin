package com.freelancer.gemplugin.commands;

import com.freelancer.gemplugin.GemPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AbilityCommand implements CommandExecutor {
    private final GemPlugin plugin;

    public AbilityCommand(GemPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (args.length == 2 && args[1].equalsIgnoreCase("use")) {
            try {
                int abilityNum = Integer.parseInt(args[0]);
                plugin.getAbilityManager().useAbility(player, abilityNum);
            } catch (NumberFormatException e) {
                player.sendMessage(Component.text("Usage: /ability <1|2> use", NamedTextColor.RED));
            } catch (Exception e) {
                player.sendMessage(Component.text("An error occurred while using the ability: " + e.getMessage(), NamedTextColor.RED));
                plugin.getLogger().severe("Error in /ability use: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            player.sendMessage(Component.text("Usage: /ability <1|2> use", NamedTextColor.RED));
        }
        return true;
    }
}
