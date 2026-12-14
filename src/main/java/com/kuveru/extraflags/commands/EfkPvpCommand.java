
package com.kuveru.extraflags.commands;

import com.kuveru.extraflags.database.PlayerRepository;
import com.kuveru.extraflags.database.RewardRepository;
import com.kuveru.extraflags.database.RewardRepository.RewardRecord;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class EfkPvpCommand implements CommandExecutor, TabCompleter {

    private final RewardRepository rewards;
    private final PlayerRepository players;

    public EfkPvpCommand(
            RewardRepository rewards,
            PlayerRepository players
    ) {
        this.rewards = rewards;
        this.players = players;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        try {
            switch (args[0].toLowerCase()) {

                case "give" -> give(sender, args);

                case "preview" -> preview(sender, args);

                case "info" -> info(sender, args);

                case "clear" -> clear(sender, args);

                case "devolver" -> devolver(sender, args);

                default -> sendHelp(sender);
            }

        } catch (SQLException | IOException exception) {
            sender.sendMessage("§cError al acceder a la base de datos.");
            exception.printStackTrace();
        }

        return true;
    }

    private void give(CommandSender sender, String[] args)
            throws SQLException, IOException {

        if (!sender.hasPermission("extraflagskuveru.pvp.give")) {
            sender.sendMessage("§cNo tenés permiso.");
            return;
        }

        if (args.length < 3) {
            sender.sendMessage("§cUso: /efkpvp give <jugador> <material> [cantidad]");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            sender.sendMessage("§cEse jugador no está conectado.");
            return;
        }

        Material material = Material.matchMaterial(args[2]);

        if (material == null || !material.isItem()) {
            sender.sendMessage("§cMaterial inválido.");
            return;
        }

        int amount = 1;

        if (args.length >= 4) {
            try {
                amount = Integer.parseInt(args[3]);
            } catch (NumberFormatException exception) {
                sender.sendMessage("§cLa cantidad debe ser un número.");
                return;
            }
        }

        if (amount < 1 || amount > 1728) {
            sender.sendMessage("§cLa cantidad debe estar entre 1 y 1728.");
            return;
        }

        players.savePlayer(
                target.getUniqueId(),
                target.getName()
        );

        int remaining = amount;

        while (remaining > 0) {
            int stackAmount = Math.min(
                    remaining,
                    material.getMaxStackSize()
            );

            ItemStack item = new ItemStack(material, stackAmount);

            rewards.addReward(
                    target.getUniqueId(),
                    "MANUAL",
                    item
            );

            remaining -= stackAmount;
        }

        sender.sendMessage(
                "§aSe guardaron §f" + amount
                        + " §aobjetos para §f" + target.getName() + "§a."
        );

        target.sendMessage(
                "§aRecibiste nuevas recompensas pendientes."
        );
    }

    private void preview(CommandSender sender, String[] args)
            throws SQLException, IOException {

        if (!sender.hasPermission("extraflagskuveru.pvp.preview")) {
            sender.sendMessage("§cNo tenés permiso.");
            return;
        }

        if (args.length < 2) {
            sender.sendMessage("§cUso: /efkpvp preview <jugador>");
            return;
        }

        UUID uuid = findPlayer(args[1]);

        if (uuid == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return;
        }

        List<RewardRecord> pending = rewards.getPending(uuid);

        sender.sendMessage("§8§m-------------------------");
        sender.sendMessage("§d§lRECOMPENSAS PENDIENTES");

        if (pending.isEmpty()) {
            sender.sendMessage("§7No hay recompensas.");
        } else {
            for (RewardRecord reward : pending) {
                ItemStack item = reward.item();

                if (item != null) {
                    sender.sendMessage(
                            "§d• §f" + item.getAmount()
                                    + "x " + item.getType().name()
                                    + " §8(" + reward.category() + ")"
                    );
                }
            }
        }

        sender.sendMessage("§8§m-------------------------");
    }

    private void info(CommandSender sender, String[] args)
            throws SQLException {

        if (!sender.hasPermission("extraflagskuveru.pvp.info")) {
            sender.sendMessage("§cNo tenés permiso.");
            return;
        }

        if (args.length < 2) {
            sender.sendMessage("§cUso: /efkpvp info <jugador>");
            return;
        }

        UUID uuid = findPlayer(args[1]);

        if (uuid == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return;
        }

        int amount = rewards.countPending(uuid);

        sender.sendMessage("§8§m-------------------------");
        sender.sendMessage("§d§lINFORMACIÓN PvP");
        sender.sendMessage("§7Recompensas pendientes: §f" + amount);
        sender.sendMessage("§8§m-------------------------");
    }

    private void clear(CommandSender sender, String[] args)
            throws SQLException {

        if (!sender.hasPermission("extraflagskuveru.pvp.clear")) {
            sender.sendMessage("§cNo tenés permiso.");
            return;
        }

        if (args.length < 2) {
            sender.sendMessage("§cUso: /efkpvp clear <jugador>");
            return;
        }

        UUID uuid = findPlayer(args[1]);

        if (uuid == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return;
        }

        int removed = rewards.clearPending(uuid);

        sender.sendMessage(
                "§aSe eliminaron §f" + removed
                        + " §arecompensas pendientes."
        );
    }

    private void devolver(CommandSender sender, String[] args)
            throws SQLException {

        if (!sender.hasPermission("extraflagskuveru.pvp.devolver")) {
            sender.sendMessage("§cNo tenés permiso.");
            return;
        }

        if (args.length < 2) {
            sender.sendMessage("§cUso: /efkpvp devolver <jugador>");
            return;
        }

        UUID uuid = findPlayer(args[1]);

        if (uuid == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return;
        }

        sender.sendMessage(
                "§eLa devolución real de inventarios todavía no está implementada."
        );
    }

    private UUID findPlayer(String name) throws SQLException {

        Player online = Bukkit.getPlayerExact(name);

        if (online != null) {
            return online.getUniqueId();
        }

        return players.findUUID(name);
    }

    private void sendHelp(CommandSender sender) {

        sender.sendMessage("§8§m-------------------------");
        sender.sendMessage("§d§lEXTRA FLAGS KUVERU");
        sender.sendMessage("§d/efkpvp give §f<jugador> <material> [cantidad]");
        sender.sendMessage("§d/efkpvp preview §f<jugador>");
        sender.sendMessage("§d/efkpvp info §f<jugador>");
        sender.sendMessage("§d/efkpvp clear §f<jugador>");
        sender.sendMessage("§d/efkpvp devolver §f<jugador>");
        sender.sendMessage("§8§m-------------------------");
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(List.of(
                    "give",
                    "preview",
                    "info",
                    "clear",
                    "devolver"
            ));
        }

        else if (args.length == 2) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        }

        else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            for (Material material : Material.values()) {
                if (material.isItem()) {
                    completions.add(material.name().toLowerCase());
                }
            }
        }

        else if (args.length == 4 && args[0].equalsIgnoreCase("give")) {
            completions.addAll(List.of("1", "16", "32", "64"));
        }

        String input = args[args.length - 1].toLowerCase();

        return completions.stream()
                .filter(value -> value.toLowerCase().startsWith(input))
                .sorted()
                .limit(100)
                .toList();
    }
}
