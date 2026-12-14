package com.kuveru.extraflags.commands;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public final class EfkTabCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        String commandName = command.getName().toLowerCase();

        if (commandName.equals("efk")) {
            if (args.length == 1) {
                return filter(List.of("reload"), args[0]);
            }
        }

        if (commandName.equals("efkpvp")) {
            if (args.length == 1) {
                return filter(
                        List.of("give", "preview", "info", "clear", "devolver"),
                        args[0]
                );
            }

            if (args.length == 2) {
                return filter(
                        Bukkit.getOnlinePlayers().stream()
                                .map(Player::getName)
                                .toList(),
                        args[1]
                );
            }

            if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
                return filter(
                        Arrays.stream(Material.values())
                                .filter(Material::isItem)
                                .map(Material::name)
                                .toList(),
                        args[2]
                );
            }

            if (args.length == 4 && args[0].equalsIgnoreCase("give")) {
                return filter(List.of("1", "16", "32", "64"), args[3]);
            }
        }

        return List.of();
    }

    private List<String> filter(List<String> options, String input) {
        return options.stream()
                .filter(value -> value.toLowerCase()
                        .startsWith(input.toLowerCase()))
                .toList();
    }
}