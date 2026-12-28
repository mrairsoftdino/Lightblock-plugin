package com.itzdino.lightblocks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/** Handles clicks in the global-limit admin GUI (opened via /lightblocklimit). */
public final class LimitGuiListener implements Listener {

    private final LightBlocksPlugin plugin;

    public LimitGuiListener(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    static Inventory buildInventory(LightBlocksPlugin plugin) {
        LimitGuiHolder holder = new LimitGuiHolder();
        Inventory inv = Bukkit.createInventory(holder, 27, Component.text("Light Block Limit"));
        holder.setInventory(inv);

        inv.setItem(11, minusButton());
        inv.setItem(13, limitDisplay(plugin.getGlobalLimit()));
        inv.setItem(15, plusButton());

        return inv;
    }

    private static ItemStack minusButton() {
        ItemStack item = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("-1", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack plusButton() {
        ItemStack item = new ItemStack(Material.GREEN_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("+1", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack limitDisplay(int limit) {
        ItemStack item = new ItemStack(Material.LIGHT, Math.max(1, Math.min(limit, 64)));
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Global Limit: " + limit, NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Max light blocks each player", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("can hold at once.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof LimitGuiHolder)) return;

        event.setCancelled(true);

        if (event.getClickedInventory() == null || event.getClickedInventory().getHolder() == null) return;
        if (!(event.getClickedInventory().getHolder() instanceof LimitGuiHolder)) return;

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!player.hasPermission("lightblocks.admin")) return;

        int slot = event.getSlot();
        int current = plugin.getGlobalLimit();

        if (slot == 11) {
            plugin.setGlobalLimit(current - 1);
        } else if (slot == 15) {
            plugin.setGlobalLimit(current + 1);
        } else {
            return;
        }

        event.getInventory().setItem(13, limitDisplay(plugin.getGlobalLimit()));
    }
}
