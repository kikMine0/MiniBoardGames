/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 */
package xyz.rodeldev.miniboardgames.menus;

import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.menulib.InventoryMenu;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class PayMenu
extends InventoryMenu {
    private double cost;
    private Consumer<Integer> callback;

    public PayMenu(double d, int n) {
        this.cost = d * (double)n;
    }

    @Override
    public String getTitle() {
        return ConfigurationManager.getConfigNode("mbg.cost.confirm", String.class);
    }

    public void waitResponse(Consumer<Integer> consumer) {
        this.callback = consumer;
    }

    @Override
    public void onSelectItem(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent.getSlot() == 30) {
            Player player = Bukkit.getPlayer((UUID)this.owner);
            if (MBG.econ.has((OfflinePlayer)player, this.cost)) {
                this.callback.accept(1);
                MBG.econ.withdrawPlayer((OfflinePlayer)player, this.cost);
            } else {
                Messenger.sendMessage((CommandSender)player, ConfigurationManager.getConfigNode("mbg.cost.nomoney", String.class));
                this.callback.accept(0);
                this.close();
            }
        }
        if (inventoryClickEvent.getSlot() == 32) {
            this.callback.accept(0);
            this.close();
        }
    }

    @Override
    public void setupItems() {
        for (int i = 0; i < this.getGUISize(); ++i) {
            this.inventory.setItem(i, this.getBlankIcon());
        }
        this.inventory.setItem(13, Helper.createItem(Material.GOLD_NUGGET, 0, 1, Helper.format(ConfigurationManager.getConfigNode("mbg.cost.title", String.class), "{cost}:" + this.cost)));
        this.inventory.setItem(30, MaterialFallback.LIME_STAINED_GLASS_PANE.createItem(0, 1, ConfigurationManager.getConfigNode("mbg.generic.yes", String.class)));
        this.inventory.setItem(32, MaterialFallback.RED_STAINED_GLASS_PANE.createItem(0, 1, ConfigurationManager.getConfigNode("mbg.generic.no", String.class)));
    }
}

