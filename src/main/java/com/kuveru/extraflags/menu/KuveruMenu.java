package com.kuveru.extraflags.menu;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class KuveruMenu {

    private final JavaPlugin plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public KuveruMenu(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public Inventory createMenu() {
        MenuHolder holder = new MenuHolder();

        Inventory inventory = Bukkit.createInventory(
                holder,
                27,
                miniMessage.deserialize(
                        "<gradient:#AC2AC8:#D200FF><bold>KUVERU NETWORK</bold></gradient>"
                )
        );

        holder.setInventory(inventory);

        ItemStack filler = createItem(
                Material.PURPLE_STAINED_GLASS_PANE,
                "<dark_purple> ",
                List.of()
        );

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, filler);
        }

        inventory.setItem(10, createItem(
                Material.PURPLE_SHULKER_BOX,
                "<gradient:#AC2AC8:#D200FF><bold>RECOMPENSAS</bold></gradient>",
                List.of(
                        "<gray>Consultá tus recompensas.",
                        "",
                        "<yellow>Click para abrir."
                )
        ));

        inventory.setItem(12, createItem(
                Material.BOOK,
                "<gradient:#55C8FF:#A9E5FF><bold>HISTORIAL</bold></gradient>",
                List.of(
                        "<gray>Consultá tu historial",
                        "<gray>de inventarios.",
                        "",
                        "<yellow>Click para consultar."
                )
        ));

        inventory.setItem(14, createItem(
                Material.SHIELD,
                "<gradient:#AAAAAA:#FFFFFF><bold>PROTECCIÓN</bold></gradient>",
                List.of(
                        "<gray>Información sobre las",
                        "<gray>shulkers protegidas.",
                        "",
                        "<yellow>Click para consultar."
                )
        ));

        inventory.setItem(16, createItem(
                Material.BARRIER,
                "<red><bold>CERRAR</bold></red>",
                List.of(
                        "<gray>Cerrar este menú."
                )
        ));

        return inventory;
    }

    private ItemStack createItem(
            Material material,
            String name,
            List<String> lore
    ) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(miniMessage.deserialize(name));

        meta.lore(lore.stream()
                .map(miniMessage::deserialize)
                .toList());

        item.setItemMeta(meta);
        return item;
    }

    public static final class MenuHolder implements InventoryHolder {

        private Inventory inventory;

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}