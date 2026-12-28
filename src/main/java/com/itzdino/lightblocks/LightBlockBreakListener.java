package com.itzdino.lightblocks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

/**
 * When a light block is broken:
 *  - with the admin recovery tool: cancels the normal (silk-touch-only) drop rule and
 *    gives the breaker a fresh light block item instead, crediting the slot back to whoever placed it.
 *  - any other way: left to vanilla rules (light blocks only drop with Silk Touch), but we still
 *    free up the original placer's slot since the block is gone either way.
 */
public final class LightBlockBreakListener implements Listener {

    private final LightBlocksPlugin plugin;

    public LightBlockBreakListener(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.LIGHT) return;

        Location loc = event.getBlock().getLocation();
        String key = LightBlockPlaceListener.locationKey(loc);
        UUID owner = plugin.removePlacedBlock(key);

        Player player = event.getPlayer();
        boolean usingTool = isRecoveryTool(player.getInventory().getItemInMainHand());

        if (usingTool) {
            // Recovery tool: always drop a usable light block item ourselves, skip vanilla drop rules.
            event.setDropItems(false);

            ItemStack recovered = new ItemStack(Material.LIGHT, 1);
            ItemMeta meta = recovered.getItemMeta();
            meta.displayName(Component.text("Light Block", NamedTextColor.YELLOW));
            meta.getPersistentDataContainer().set(
                    LightBlockKeys.lightBlockMarker(plugin), PersistentDataType.BYTE, (byte) 1);
            if (owner != null) {
                meta.getPersistentDataContainer().set(
                        LightBlockKeys.ownerUuid(plugin), PersistentDataType.STRING, owner.toString());
            }
            recovered.setItemMeta(meta);

            loc.getWorld().dropItemNaturally(loc, recovered);
            player.sendMessage(Component.text("Light block recovered.", NamedTextColor.AQUA));
        }

        if (owner != null) {
            plugin.decrementCount(owner);
        }
    }

    private boolean isRecoveryTool(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer()
                .has(LightBlockKeys.toolMarker(plugin), PersistentDataType.BYTE);
    }
}
