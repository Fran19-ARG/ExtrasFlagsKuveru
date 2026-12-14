package com.kuveru.extraflags.inventory;

import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class InventoryManager {

    private final Map<UUID, Deque<InventorySnapshot>> history =
            new ConcurrentHashMap<>();

    private final int historyLimit;

    public InventoryManager(int historyLimit) {
        this.historyLimit = Math.max(1, historyLimit);
    }

    /**
     * Guarda una copia del inventario actual.
     */
    public InventorySnapshot saveInventory(Player player) {
        InventorySnapshot snapshot = new InventorySnapshot(player);

        Deque<InventorySnapshot> snapshots =
                history.computeIfAbsent(
                        player.getUniqueId(),
                        ignored -> new ArrayDeque<>()
                );

        synchronized (snapshots) {
            snapshots.addFirst(snapshot);

            while (snapshots.size() > historyLimit) {
                snapshots.removeLast();
            }
        }

        return snapshot;
    }

    /**
     * Devuelve el historial de un jugador.
     * El registro más reciente aparece primero.
     */
    public List<InventorySnapshot> getHistory(UUID playerId) {
        Deque<InventorySnapshot> snapshots = history.get(playerId);

        if (snapshots == null) {
            return List.of();
        }

        synchronized (snapshots) {
            return new ArrayList<>(snapshots);
        }
    }

    /**
     * Obtiene el último inventario guardado.
     */
    public InventorySnapshot getLatest(UUID playerId) {
        Deque<InventorySnapshot> snapshots = history.get(playerId);

        if (snapshots == null) {
            return null;
        }

        synchronized (snapshots) {
            return snapshots.peekFirst();
        }
    }

    /**
     * Restaura el último inventario guardado.
     */
    public boolean restoreLatest(Player player) {
        InventorySnapshot snapshot = getLatest(player.getUniqueId());

        if (snapshot == null) {
            return false;
        }

        return restore(player, snapshot, false);
    }

    /**
     * Restaura un registro concreto.
     */
    public boolean restore(
            Player player,
            InventorySnapshot snapshot,
            boolean restoreLocation
    ) {
        if (snapshot == null ||
                !snapshot.getPlayerId().equals(player.getUniqueId())) {
            return false;
        }

        PlayerInventory inventory = player.getInventory();

        inventory.clear();
        inventory.setStorageContents(snapshot.getContents());
        inventory.setArmorContents(snapshot.getArmor());
        inventory.setItemInOffHand(snapshot.getOffhand());

        player.setLevel(snapshot.getLevel());
        player.setExp(snapshot.getExperience());
        player.setFoodLevel(snapshot.getFood());
        player.setSaturation(snapshot.getSaturation());

        double maximumHealth = player.getAttribute(Attribute.MAX_HEALTH)
                .getValue();

        double restoredHealth = Math.max(
                0.5,
                Math.min(snapshot.getHealth(), maximumHealth)
        );

        player.setHealth(restoredHealth);

        if (restoreLocation) {
            Location location = snapshot.getLocation();

            if (location != null && location.getWorld() != null) {
                player.teleport(location);
            }
        }

        return true;
    }

    /**
     * Elimina todo el historial de un jugador.
     */
    public void clearHistory(UUID playerId) {
        history.remove(playerId);
    }

    /**
     * Devuelve la cantidad de registros disponibles.
     */
    public int getHistorySize(UUID playerId) {
        Deque<InventorySnapshot> snapshots = history.get(playerId);

        if (snapshots == null) {
            return 0;
        }

        synchronized (snapshots) {
            return snapshots.size();
        }
    }
}