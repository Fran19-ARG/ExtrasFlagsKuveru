package com.kuveru.extraflags.commands;

import com.kuveru.extraflags.menu.KuveruMenu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class KuveruMenuCommand implements CommandExecutor {

    private final KuveruMenu menu;

    public KuveruMenuCommand(KuveruMenu menu) {
        this.menu = menu;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }

        if (!player.hasPermission("extraflagskuveru.menu")) {
            player.sendMessage("§cNo tienes permiso.");
            return true;
        }

        player.openInventory(menu.createMenu());
        return true;
    }
}