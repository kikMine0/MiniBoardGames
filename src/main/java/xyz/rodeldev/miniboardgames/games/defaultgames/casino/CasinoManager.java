/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.casino;

import java.util.HashMap;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;

public class CasinoManager {
    private InventoryGame game;

    public CasinoManager(InventoryGame inventoryGame) {
        this.game = inventoryGame;
    }

    public double incrementJackpot() {
        ConfigurationManager.setGameNode(this.game.getProgramName(), "jackpot", this.getJackpot() + (double)this.game.getConfigNode("cost", Integer.class).intValue());
        return 0.0;
    }

    public double getJackpot() {
        return this.game.getConfigNode("jackpot", Double.class);
    }

    public ItemStack getJackpotItem() {
        int n = (int)Math.round(this.getJackpot());
        return this.game.createItem(Material.GOLD_NUGGET, 0, n, this.game.getStringNode("jackpotmsg", "{amount}:" + n));
    }

    public HashMap<String, Object> getConfigNodes() {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        hashMap.put("jackpot", 0.0);
        hashMap.put("jackpotmsg", "&4JackPot: &6{amount}");
        return hashMap;
    }
}

