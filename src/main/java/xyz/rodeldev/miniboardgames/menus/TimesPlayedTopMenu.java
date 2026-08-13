/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.menus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.menulib.InventoryMenu;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class TimesPlayedTopMenu
extends InventoryMenu {
    @Override
    public String getTitle() {
        return Helper.format(ConfigurationManager.getConfigNode("mbg.stats.menutop", String.class), "{from}:" + ((this.currentPage == 0 ? this.currentPage * 44 : this.currentPage * 44 + this.currentPage) + 1), "{to}:" + ((this.currentPage == 0 ? (this.currentPage + 1) * 44 : (this.currentPage + 1) * 44 + 1) + 1), "{game}:" + ConfigurationManager.getConfigNode("mbg.database.columns.timesPlayed", String.class));
    }

    @Override
    public void initialize(Player player) {
        try {
            LinkedHashMap<UUID, Integer> linkedHashMap = new LinkedHashMap<UUID, Integer>();
            LinkedHashMap linkedHashMap2 = new LinkedHashMap();
            for (Map.Entry<String, MBGGame> entry : MBG.getInstance().getAllGamesHM().entrySet()) {
                ResultSet resultSet = MBG.getDataBaseManager().query("SELECT * FROM `" + entry.getValue().getDBName() + "` ORDER BY `timesPlayed` DESC");
                while (resultSet.next()) {
                    UUID uUID = UUID.fromString(resultSet.getString("player"));
                    int n = resultSet.getInt("timesPlayed");
                    if (linkedHashMap.containsKey(uUID)) {
                        linkedHashMap.put(uUID, (Integer)linkedHashMap.get(uUID) + n);
                    } else {
                        linkedHashMap.put(uUID, n);
                    }
                    if (linkedHashMap2.containsKey(uUID)) {
                        HashMap hashMap = (HashMap)linkedHashMap2.get(uUID);
                        hashMap.put(entry.getKey(), n);
                        linkedHashMap2.put(uUID, hashMap);
                        continue;
                    }
                    HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
                    hashMap.put(entry.getKey(), n);
                    linkedHashMap2.put(uUID, hashMap);
                }
            }
            Object[] objectArray = linkedHashMap.entrySet().toArray();
            Arrays.sort(objectArray, new Comparator(){

                public int compare(Object object, Object object2) {
                    return ((Integer)((Map.Entry)object2).getValue()).compareTo((Integer)((Map.Entry)object).getValue());
                }
            });
            int n = 0;
            for (Object object : objectArray) {
                String string;
                ++n;
                Map.Entry entry = (Map.Entry)object;
                Player player2 = Bukkit.getPlayer((UUID)((UUID)entry.getKey()));
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((UUID)((UUID)entry.getKey()));
                String string2 = string = player2 == null ? offlinePlayer.getName() : player2.getDisplayName();
                if (string == null || string.isEmpty()) {
                    string = "?";
                }
                ItemStack itemStack = Helper.headizer((UUID)entry.getKey(), MaterialFallback.PLAYER_HEAD.createItem(0, 1, "&3[&6" + n + "&3] &a" + string));
                Helper.addLore(itemStack, "&6" + ConfigurationManager.getConfigNode("mbg.database.columns.timesPlayed", String.class) + ": &a" + entry.getValue());
                for (Map.Entry entry2 : ((Map<?, ?>)((HashMap)linkedHashMap2.get(entry.getKey()))).entrySet()) {
                    Helper.addLore(itemStack, "&6" + MBG.getInstance().getAllGamesHM().get(entry2.getKey()).getDisplayName() + ": &a" + entry2.getValue());
                }
                this.items.add(itemStack);
            }
        }
        catch (SQLException sQLException) {
            sQLException.printStackTrace();
        }
        super.initialize(player);
    }

    @Override
    public void listenClick(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent.getSlot() >= 0 && inventoryClickEvent.getCurrentItem() != null) {
            TimesPlayedTopMenu timesPlayedTopMenu;
            if (inventoryClickEvent.getCurrentItem().equals((Object)this.getPageNextIcon())) {
                SoundHelper.UI_BUTTON_CLICK.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
                this.close();
                timesPlayedTopMenu = new TimesPlayedTopMenu();
                timesPlayedTopMenu.currentPage = this.currentPage + 1;
                timesPlayedTopMenu.initialize((Player)inventoryClickEvent.getWhoClicked());
            }
            if (inventoryClickEvent.getCurrentItem().equals((Object)this.getPageBackIcon())) {
                SoundHelper.UI_BUTTON_CLICK.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 0.0f);
                this.close();
                timesPlayedTopMenu = new TimesPlayedTopMenu();
                timesPlayedTopMenu.currentPage = this.currentPage - 1;
                timesPlayedTopMenu.initialize((Player)inventoryClickEvent.getWhoClicked());
            }
            if (!inventoryClickEvent.getCurrentItem().equals((Object)this.getBlankIcon())) {
                this.onSelectItem(inventoryClickEvent);
            }
        }
    }

    @Override
    public void onSelectItem(InventoryClickEvent inventoryClickEvent) {
    }

    @Override
    public ItemStack getPageBackIcon() {
        return Helper.setItemName(super.getPageBackIcon(), Helper.format(ConfigurationManager.getConfigNode("mbg.invite.goto", String.class), "{to}:" + this.currentPage));
    }

    @Override
    public ItemStack getPageNextIcon() {
        return Helper.setItemName(super.getPageBackIcon(), Helper.format(ConfigurationManager.getConfigNode("mbg.invite.goto", String.class), "{to}:" + (this.currentPage + 2)));
    }

    @Override
    public ItemStack getCurrentPageIcon() {
        return Helper.setItemName(super.getPageBackIcon(), Helper.format(ConfigurationManager.getConfigNode("mbg.invite.page", String.class), "{current}:" + (this.currentPage + 1), "{total}:" + (this.getPages() + 1)));
    }
}

