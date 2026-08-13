/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 */
package xyz.rodeldev.miniboardgames.menulib;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import xyz.rodeldev.miniboardgames.menulib.InventoryMenu;

public class InventoryMenuManager
implements Listener {
    public static List<InventoryMenu> menus = new ArrayList<InventoryMenu>();

    @EventHandler
    public void InventoryClickEvent(InventoryClickEvent inventoryClickEvent) {
        for (int i = 0; i < menus.size(); ++i) {
            InventoryMenu inventoryMenu = menus.get(i);
            if (!inventoryClickEvent.getInventory().equals(inventoryMenu.inventory)) continue;
            inventoryMenu.listenClick(inventoryClickEvent);
            inventoryClickEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void InventoryCloseEvent(InventoryCloseEvent inventoryCloseEvent) {
        for (int i = 0; i < menus.size(); ++i) {
            InventoryMenu inventoryMenu = menus.get(i);
            if (!inventoryCloseEvent.getInventory().equals(inventoryMenu.inventory)) continue;
            menus.remove(i);
        }
    }
}

