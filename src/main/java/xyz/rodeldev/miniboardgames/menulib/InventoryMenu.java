/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.menulib;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.menulib.InventoryMenuManager;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public abstract class InventoryMenu {
    public List<ItemStack> items = new ArrayList<ItemStack>();
    public int currentPage = 0;
    public Inventory inventory;
    public UUID owner;
    public Player ownerPlayer;

    public abstract String getTitle();

    public abstract void onSelectItem(InventoryClickEvent var1);

    public void close() {
        Bukkit.getPlayer((UUID)this.owner).closeInventory();
        InventoryMenuManager.menus.remove(this);
    }

    public void listenClick(InventoryClickEvent inventoryClickEvent) {
        inventoryClickEvent.setCancelled(true);
        if (inventoryClickEvent.getSlot() >= 0 && inventoryClickEvent.getCurrentItem() != null) {
            if (inventoryClickEvent.getCurrentItem().equals((Object)this.getPageNextIcon())) {
                SoundHelper.UI_BUTTON_CLICK.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
                ++this.currentPage;
                this.inventory.clear();
                this.setupItems();
            }
            if (inventoryClickEvent.getCurrentItem().equals((Object)this.getPageBackIcon())) {
                SoundHelper.UI_BUTTON_CLICK.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 0.0f);
                --this.currentPage;
                this.inventory.clear();
                this.setupItems();
            }
            if (inventoryClickEvent.getClickedInventory().equals(this.inventory) && inventoryClickEvent.getCurrentItem() != null && inventoryClickEvent.getCurrentItem().getType() != Material.AIR && !inventoryClickEvent.getCurrentItem().equals((Object)this.getBlankIcon()) && !inventoryClickEvent.getCurrentItem().equals((Object)this.getCurrentPageIcon())) {
                this.onSelectItem(inventoryClickEvent);
            }
        }
    }

    public void initialize(Player player) {
        this.inventory = Bukkit.createInventory(null, (int)this.getGUISize(), (String)ChatColor.translateAlternateColorCodes((char)'&', (String)this.getTitle()));
        this.owner = player.getUniqueId();
        this.ownerPlayer = player;
        this.setupItems();
        player.openInventory(this.inventory);
        InventoryMenuManager.menus.add(this);
    }

    public ItemStack getPageBackIcon() {
        return Helper.createItem(Material.ARROW, 1, 0, Helper.format(ConfigurationManager.getMessageNode("menu.page.back", String.class), "{current}:" + this.currentPage));
    }

    public ItemStack getPageNextIcon() {
        return Helper.createItem(Material.ARROW, 0, 1, Helper.format(ConfigurationManager.getMessageNode("menu.page.next", String.class), "{current}:" + (this.currentPage + 2)));
    }

    public ItemStack getCurrentPageIcon() {
        return Helper.createItem(Material.EMERALD, 0, 1, Helper.format(ConfigurationManager.getMessageNode("menu.page.current", String.class), "{current}:" + (this.currentPage + 1)));
    }

    public ItemStack getBlankIcon() {
        return MaterialFallback.BLACK_STAINED_GLASS_PANE.createItem(0, 1, "&0");
    }

    public void setupItems() {
        int n;
        if (this.inventory.getSize() >= 54) {
            if (this.currentPage != 0) {
                this.inventory.setItem(45, this.getPageBackIcon());
            }
            if (this.currentPage != this.getPages()) {
                this.inventory.setItem(53, this.getPageNextIcon());
            }
            this.inventory.setItem(49, this.getCurrentPageIcon());
        }
        List<ItemStack> list = this.getItems(this.currentPage);
        for (n = 0; n <= 44; ++n) {
            if (this.inventory.getSize() <= n) continue;
            if (list.size() > n) {
                this.inventory.setItem(n, list.get(n));
                continue;
            }
            this.inventory.setItem(n, this.getBlankIcon());
        }
        if (this.getPages() == 0) {
            for (n = 45; n <= 53; ++n) {
                if (this.inventory.getSize() <= n) continue;
                this.inventory.setItem(n, this.getBlankIcon());
            }
        }
    }

    public int getGUISize() {
        return 54;
    }

    public int getItemsPerPage() {
        return 45;
    }

    public int getPages() {
        return this.items.size() / 45;
    }

    public List<ItemStack> getItems(int n) {
        LinkedList<ItemStack> linkedList = new LinkedList<ItemStack>();
        for (int i = n == 0 ? n * 44 : n * 44 + n; i <= (n == 0 ? (n + 1) * 44 : (n + 1) * 44 + 1); ++i) {
            if (this.items.size() <= i) continue;
            linkedList.add(this.items.get(i));
        }
        return linkedList;
    }
}

