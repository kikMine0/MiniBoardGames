/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.event.inventory.InventoryClickEvent
 */
package xyz.rodeldev.miniboardgames.menus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.menulib.InventoryMenu;
import xyz.rodeldev.miniboardgames.menus.MenuPlayers;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class BetMenu
extends InventoryMenu {
    public MBGGame game;
    List<UUID> playersToInvite = new ArrayList<UUID>();
    public int rounds = 1;
    public int betting;
    public InventoryMenu reference;
    private Map<Integer, Integer> sliderBind = new HashMap<Integer, Integer>();

    public BetMenu(int n) {
        this.betting = Math.max(0, n);
        this.fixBetting();
    }

    @Override
    public String getTitle() {
        return ConfigurationManager.getConfigNode("mbg.bet.menu", String.class);
    }

    @Override
    public void onSelectItem(InventoryClickEvent inventoryClickEvent) {
        int n = inventoryClickEvent.getSlot();
        if (n == 38) {
            if (this.reference instanceof MenuPlayers) {
                ((MenuPlayers)this.reference).betting = this.betting == 0 ? -1 : this.betting;
            }
            this.reference.initialize(this.ownerPlayer);
            return;
        }
        if (this.sliderBind.containsKey(n)) {
            this.betting = Math.max(0, this.betting + this.sliderBind.get(n));
            this.fixBetting();
            this.updateBet();
        }
    }

    public void fixBetting() {
        int n = ConfigurationManager.getConfigNode("mbg.bet.maximum", Integer.class);
        if (n != -1) {
            this.betting = Math.min(this.betting, n);
        }
    }

    @Override
    public void setupItems() {
        for (int i = 0; i < this.getGUISize(); ++i) {
            this.inventory.setItem(i, this.getBlankIcon());
        }
        this.updateBet();
        String[] stringArray = new String[]{"c", "b", "a"};
        for (int i = 0; i < stringArray.length; ++i) {
            Material material;
            switch (i) {
                case 0: {
                    material = Material.GOLD_BLOCK;
                    break;
                }
                case 1: {
                    material = Material.GOLD_INGOT;
                    break;
                }
                default: {
                    material = Material.GOLD_NUGGET;
                }
            }
            this.drawSlider(23 + i, ConfigurationManager.getConfigNode("mbg.bet.slider." + stringArray[i], Integer.class), material);
        }
        this.inventory.setItem(38, Helper.createItem(Material.APPLE, 0, 1, ConfigurationManager.getConfigNode("mbg.bet.save", String.class)));
    }

    public void drawSlider(int n, int n2, Material material) {
        this.inventory.setItem(n, Helper.createItem(material, 0, 1, Helper.format(ConfigurationManager.getConfigNode("mbg.bet.slider.name", String.class), "{bet}:+" + n2)));
        this.sliderBind.put(n, n2);
        this.inventory.setItem(n + 9, Helper.createItem(material, 0, 1, Helper.format(ConfigurationManager.getConfigNode("mbg.bet.slider.name", String.class), "{bet}:" + -n2)));
        this.sliderBind.put(n + 9, -n2);
    }

    public void updateBet() {
        this.inventory.setItem(20, Helper.createItem(Material.GOLD_NUGGET, 0, Helper.clamp(this.betting, 1, 64), Helper.format(ConfigurationManager.getConfigNode("mbg.bet.current", String.class), "{bet}:" + this.betting)));
    }
}

