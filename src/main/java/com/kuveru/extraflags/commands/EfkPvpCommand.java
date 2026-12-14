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
        if (!sender.hasPermission("extraflagskuveru.pvp")) {
            sender.sendMessage("§cNo tienes permiso.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§d§lKUVERU PVP");
            sender.sendMessage("§7/efkpvp give <jugador> <material> [cantidad]");
            sender.sendMessage("§7/efkpvp preview <jugador>");
            sender.sendMessage("§7/efkpvp info <jugador>");
            sender.sendMessage("§7/efkpvp clear <jugador>");
            sender.sendMessage("§7/efkpvp devolver <jugador>");
            return true;
        }

        try {
            switch (args[0].toLowerCase()) {

                case "give" -> {
                    if (args.length < 3 || args.length > 4) {
                        sender.sendMessage("§cUso: /efkpvp give <jugador> <material> [cantidad]");
                        return true;
                    }

                    Player target = Bukkit.getPlayerExact(args[1]);

                    if (target == null) {
                        sender.sendMessage("§cEl jugador debe estar conectado.");
                        return true;
                    }

                    Material material = Material.matchMaterial(args[2]);

                    if (material == null || !material.isItem()) {
                        sender.sendMessage("§cMaterial inválido.");
                        return true;
                    }

                    int amount = args.length == 4
                            ? Integer.parseInt(args[3])
                            : 1;

                    if (amount < 1 || amount > material.getMaxStackSize() * 64) {
                        sender.sendMessage("§cCantidad inválida.");
                        return true;
                    }

                    players.savePlayer(target.getUniqueId(), target.getName());

                    ItemStack item = new ItemStack(material, amount);

                    rewards.addReward(
                            target.getUniqueId(),
                            null,
                            null,
                            "MANUAL",
                            item
                    );

                    sender.sendMessage("§aRecompensa guardada para " + target.getName() + ".");
                    target.sendMessage("§aTienes una nueva recompensa de Kuveru.");
                    return true;
                }

                case "preview" -> {
                    if (args.length != 2) {
                        sender.sendMessage("§cUso: /efkpvp preview <jugador>");
                        return true;
                    }

                    UUID uuid = findPlayer(args[1]);

                    if (uuid == null) {
                        sender.sendMessage("§cJugador desconocido.");
                        return true;
                    }

                    List<RewardRecord> list = rewards.getPending(uuid);

                    sender.sendMessage("§d§lRECOMPENSAS DE " + args[1].toUpperCase());
                    sender.sendMessage("§7Recompensas pendientes: §f" + list.size());

                    for (RewardRecord reward : list) {
                        ItemStack item = reward.item();
                        sender.sendMessage("§8- §f" + item.getAmount() + "x "
                                + item.getType().name()
                                + " §7[" + reward.category() + "]");
                    }

                    return true;
                }

                case "info" -> {
                    if (args.length != 2) {
                        sender.sendMessage("§cUso: /efkpvp info <jugador>");
                        return true;
                    }

                    UUID uuid = findPlayer(args[1]);

                    if (uuid == null) {
                        sender.sendMessage("§cJugador desconocido.");
                        return true;
                    }

                    sender.sendMessage("§d§lINFORMACIÓN PVP");
                    sender.sendMessage("§7Jugador: §f" + args[1]);
                    sender.sendMessage("§7Recompensas pendientes: §a"
                            + rewards.countPending(uuid));
                    return true;
                }

                case "clear" -> {
                    if (args.length != 2) {
                        sender.sendMessage("§cUso: /efkpvp clear <jugador>");
                        return true;
                    }

                    UUID uuid = findPlayer(args[1]);

                    if (uuid == null) {
                        sender.sendMessage("§cJugador desconocido.");
                        return true;
                    }

                    int removed = rewards.clearPending(uuid);

                    sender.sendMessage("§aSe eliminaron " + removed
                            + " recompensas pendientes.");
                    return true;
                }

                case "devolver" -> {
                    if (args.length != 2) {
                        sender.sendMessage("§cUso: /efkpvp devolver <jugador>");
                        return true;
                    }

                    UUID uuid = findPlayer(args[1]);

                    if (uuid == null) {
                        sender.sendMessage("§cJugador desconocido.");
                        return true;
                    }

                    int transferred = rewards.transferToDefeated(uuid);

                    sender.sendMessage("§aSe transfirieron " + transferred
                            + " recompensas al jugador derrotado.");
                    return true;
                }

                default -> {
                    sender.sendMessage("§cSubcomando desconocido.");
                    return true;
                }
            }
        } catch (NumberFormatException exception) {
            sender.sendMessage("§cLa cantidad debe ser un número.");
        } catch (Exception exception) {
            sender.sendMessage("§cOcurrió un error al procesar la operación.");
            exception.printStackTrace();
        }

        return true;
    }

    private UUID findPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);

        if (online != null) {
            return online.getUniqueId();
        }

        return players.findUUID(name);
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        if (args.length == 1) {
            return List.of("give", "preview", "info", "clear", "devolver")
                    .stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }

        if (args.length == 2) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return java.util.Arrays.stream(Material.values())
                    .filter(Material::isItem)
                    .map(Material::name)
                    .filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase()))
                    .limit(50)
                    .toList();
        }

        return List.of();
    }
}