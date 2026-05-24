package com.freelancer.gemplugin.commands;

import com.freelancer.gemplugin.GemPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BindCommand implements CommandExecutor, TabCompleter {
    private final GemPlugin plugin;

    public BindCommand(GemPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (args.length != 2) {
            player.sendMessage(Component.text("-----------------------------------", NamedTextColor.GRAY));
            player.sendMessage(Component.text("Gem Binding Help", NamedTextColor.GOLD).decoration(net.kyori.adventure.text.format.TextDecoration.BOLD, true));
            player.sendMessage(Component.text("Usage: /bind <ability1|ability2> <action>", NamedTextColor.YELLOW));
            player.sendMessage(Component.text("Available Actions:", NamedTextColor.YELLOW));
            player.sendMessage(Component.text(" - LEFT_CLICK, RIGHT_CLICK", NamedTextColor.WHITE));
            player.sendMessage(Component.text(" - SHIFT_LEFT_CLICK, SHIFT_RIGHT_CLICK", NamedTextColor.WHITE));
            player.sendMessage(Component.text(" - SWAP, DROP, SHIFT_SWAP, SHIFT_DROP", NamedTextColor.WHITE));
            player.sendMessage(Component.text("-----------------------------------", NamedTextColor.GRAY));
            return true;
        }

        int ability;
        if (args[0].equalsIgnoreCase("ability1")) ability = 1;
        else if (args[0].equalsIgnoreCase("ability2")) ability = 2;
        else {
            player.sendMessage(Component.text("First argument must be ability1 or ability2", NamedTextColor.RED));
            return true;
        }

        String action = args[1].toUpperCase();
        plugin.getBindingManager().setBind(player, ability, action);
        player.sendMessage(Component.text("Successfully bound ", NamedTextColor.GREEN)
            .append(Component.text("Ability " + ability, NamedTextColor.GOLD))
            .append(Component.text(" to ", NamedTextColor.GREEN))
            .append(Component.text(action, NamedTextColor.AQUA)));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return Stream.of("ability1", "ability2")
                .filter(s -> s.startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
        }
        if (args.length == 2) {
            return Stream.of("LEFT_CLICK", "RIGHT_CLICK", "SHIFT_LEFT_CLICK", "SHIFT_RIGHT_CLICK", "SWAP", "DROP", "SHIFT_SWAP", "SHIFT_DROP")
                .filter(s -> s.startsWith(args[1].toUpperCase()))
                .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
