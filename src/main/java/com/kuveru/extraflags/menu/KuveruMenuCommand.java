package com.kuveru.extraflags.menu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class KuveruMenuCommand implements CommandExecutor {

    private final KuveruMenu menu;

    public KuveruMenuCommand(KuveruMenu menu) {
        this.menu = menu;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solamente puede utilizarse dentro del juego.");
            return true;
        }

        player.openInventory(menu.createMenu());

        return true;
    }
}