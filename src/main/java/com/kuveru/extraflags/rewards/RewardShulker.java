
package com.kuveru.extraflags.rewards;

import org.bukkit.Material;
import org.bukkit.block.ShulkerBox;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;

import java.util.ArrayList;
import java.util.List;

public final class RewardShulker {

    private RewardShulker() {}

    public static List<ItemStack> create(ItemStack[] contents) {

        List<ItemStack> result = new ArrayList<>();

        if (contents == null || contents.length == 0) {
            return result;
        }

        List<ItemStack> current = new ArrayList<>();

        for (ItemStack item : contents) {

            if (item == null || item.getType().isAir()) {
                continue;
            }

            current.add(item.clone());

            if (current.size() == 27) {
                result.add(createShulker(current));
                current.clear();
            }
        }

        if (!current.isEmpty()) {
            result.add(createShulker(current));
        }

        return result;
    }

    private static ItemStack createShulker(List<ItemStack> contents) {

        ItemStack shulker = new ItemStack(Material.PURPLE_SHULKER_BOX);

        BlockStateMeta meta =
                (BlockStateMeta) shulker.getItemMeta();

        ShulkerBox box = (ShulkerBox) meta.getBlockState();
        Inventory inventory = box.getInventory();

        for (int i = 0; i < contents.size()
                && i < inventory.getSize(); i++) {

            inventory.setItem(i, contents.get(i).clone());
        }

        meta.setBlockState(box);
        shulker.setItemMeta(meta);

        return shulker;
    }
}
