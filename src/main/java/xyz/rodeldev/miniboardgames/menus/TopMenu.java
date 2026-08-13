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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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

public class TopMenu
extends InventoryMenu {
    public MBGGame game;
    public String order = "timesplayed";
    private int pages = -99;

    @Override
    public String getTitle() {
        return Helper.format(ConfigurationManager.getConfigNode("mbg.stats.menutop", String.class), "{from}:" + (this.currentPage * 45 + 1), "{to}:" + (this.currentPage * 45 + 45), "{game}:" + this.game.getDisplayName());
    }

    @Override
    public void onSelectItem(InventoryClickEvent inventoryClickEvent) {
    }

    @Override
    public void listenClick(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent.getSlot() >= 0 && inventoryClickEvent.getCurrentItem() != null) {
            TopMenu topMenu;
            if (inventoryClickEvent.getCurrentItem().equals((Object)this.getPageNextIcon())) {
                SoundHelper.UI_BUTTON_CLICK.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
                this.close();
                topMenu = new TopMenu();
                topMenu.game = this.game;
                topMenu.currentPage = this.currentPage + 1;
                topMenu.initialize((Player)inventoryClickEvent.getWhoClicked());
            }
            if (inventoryClickEvent.getCurrentItem().equals((Object)this.getPageBackIcon())) {
                SoundHelper.UI_BUTTON_CLICK.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 0.0f);
                this.close();
                topMenu = new TopMenu();
                topMenu.game = this.game;
                topMenu.currentPage = this.currentPage - 1;
                topMenu.initialize((Player)inventoryClickEvent.getWhoClicked());
            }
            if (!inventoryClickEvent.getCurrentItem().equals((Object)this.getBlankIcon())) {
                this.onSelectItem(inventoryClickEvent);
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public int getPages() {
        if (this.pages != -99) return this.pages;
        try (ResultSet resultSet = MBG.getDataBaseManager().query("SELECT count(*) FROM `" + this.game.getDBName() + "`");){
            if (!resultSet.next()) return this.pages;
            int n = this.pages = resultSet.getInt("count(*)") / 45;
            return n;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        return this.pages;
    }

    @Override
    public List<ItemStack> getItems(int n) {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        try (ResultSet resultSet = MBG.getDataBaseManager().query("SELECT * FROM `" + this.game.getDBName() + "` ORDER BY `" + this.game.getDBName() + "`.`" + this.order + "` DESC LIMIT " + n * 45 + "," + 45);){
            int n2 = n * 45 + 1;
            while (resultSet.next()) {
                String string;
                Player player = Bukkit.getPlayer((UUID)UUID.fromString(resultSet.getString("player")));
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((UUID)UUID.fromString(resultSet.getString("player")));
                String string2 = string = player == null ? offlinePlayer.getName() : player.getDisplayName();
                if (string == null || string.isEmpty()) {
                    string = "?";
                }
                ItemStack itemStack = Helper.setItemName(Helper.headizer(UUID.fromString(resultSet.getString("player")), MaterialFallback.PLAYER_HEAD.createItem(0, Math.min(n2, 64), "")), "&3[&6" + n2 + "&3] &a" + string);
                ArrayList<String> arrayList2 = new ArrayList<String>();
                LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
                linkedHashMap.put("timesPlayed", "INT(10)");
                for (Map.Entry<String, String> entry : this.game.registerDBStats(linkedHashMap).entrySet()) {
                    String string3 = resultSet.getString(entry.getKey());
                    String string4 = "&6";
                    if (this.order.equalsIgnoreCase(entry.getKey())) {
                        string4 = "&4";
                    }
                    arrayList2.add(string4 + ConfigurationManager.getConfigNode("mbg.database.columns." + entry.getKey(), String.class) + ":&a " + (string3 == null ? "0" : (entry.getKey().equals("record") && this.game.isRecordTime() ? (double)Integer.parseInt(string3) / 1000.0 + "s" : string3)));
                }
                arrayList.add(Helper.addItemLore(itemStack, arrayList2.toArray(new String[0])));
                ++n2;
            }
        }
        catch (SQLException sQLException) {
            sQLException.printStackTrace();
        }
        return arrayList;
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

