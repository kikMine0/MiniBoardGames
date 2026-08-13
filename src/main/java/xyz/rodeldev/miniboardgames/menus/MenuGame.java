/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.md_5.bungee.api.ChatColor
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.menus;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.menulib.InventoryMenu;
import xyz.rodeldev.miniboardgames.menus.GameRequest;
import xyz.rodeldev.miniboardgames.menus.MenuPlayers;
import xyz.rodeldev.miniboardgames.menus.PayMenu;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class MenuGame
extends InventoryMenu {
    public int rounds = 1;
    public int betting = -1;

    @Override
    public int getGUISize() {
        return ConfigurationManager.getConfigNode("mbg.gamesMenuSize", Integer.class);
    }

    @Override
    public void onSelectItem(InventoryClickEvent inventoryClickEvent) {
        ItemStack itemStack = inventoryClickEvent.getCurrentItem();
        try {
            String string = ChatColor.stripColor((String)itemStack.getItemMeta().getDisplayName());
            final MBGGame mBGGame = Helper.findGameFromDisplay(string);
            double d = ConfigurationManager.getGameNode(mBGGame.getProgramName(), "cost", Double.class);
            if (!Helper.checkGamePermission((Player)inventoryClickEvent.getWhoClicked(), mBGGame)) {
                this.close();
                return;
            }
            if (mBGGame != null) {
                Consumer<Integer> consumer = new Consumer<Integer>(){

                    @Override
                    public void accept(Integer n) {
                        if (n == 1) {
                            if (mBGGame.isSingle()) {
                                MenuGame.this.close();
                                MBG.initializeGame(mBGGame.getProgramName(), Arrays.asList(Bukkit.getPlayer((UUID)MenuGame.this.owner)), MenuGame.this.owner, -1, MenuGame.this.rounds);
                            } else {
                                int n2 = ConfigurationManager.getConfigNode("mbg.bet.maximum", Integer.class);
                                if (n2 != -1) {
                                    MenuGame.this.betting = Math.min(MenuGame.this.betting, n2);
                                }
                                MenuPlayers menuPlayers = new MenuPlayers(mBGGame);
                                menuPlayers.rounds = MenuGame.this.rounds;
                                menuPlayers.betting = MenuGame.this.betting;
                                menuPlayers.initialize(MenuGame.this.ownerPlayer);
                            }
                        }
                    }
                };
                if (d != 0.0) {
                    PayMenu payMenu = new PayMenu(d, this.rounds);
                    payMenu.waitResponse(consumer);
                    payMenu.initialize(this.ownerPlayer);
                } else {
                    consumer.accept(1);
                }
            }
        }
        catch (Exception exception) {
            MBG.getInstance().getLogger().warning("Error while searching game on GUI '" + itemStack.getItemMeta().getDisplayName() + "'");
            exception.printStackTrace();
        }
    }

    public static GameRequest hasRequest(UUID uUID) {
        List list = GameRequest.requests.stream().filter(gameRequest -> gameRequest.players.containsKey(uUID) || gameRequest.sender.equals(uUID)).collect(Collectors.toList());
        return list.isEmpty() ? null : (GameRequest)list.get(0);
    }

    @Override
    public void initialize(Player player) {
        for (Map.Entry<String, MBGGame> entry : MBG.getInstance().getAllGamesHM().entrySet()) {
            MBGGame mBGGame = entry.getValue();
            ItemStack itemStack = ConfigurationManager.getGameNode(mBGGame.getProgramName(), "selectIcon", ItemStack.class).clone();
            String string = ConfigurationManager.getGameNode(mBGGame.getProgramName(), "instructions", String.class);
            double d = ConfigurationManager.getGameNode(mBGGame.getProgramName(), "cost", Double.class);
            Helper.setItemName(itemStack, mBGGame.getMinigameNameColor() + mBGGame.getDisplayName());
            Helper.addItemLore(itemStack, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.players", String.class), "{players}:" + Helper.getPlayerFromGame(mBGGame)));
            if (mBGGame.canBePlayedWithAI()) {
                Helper.addItemLore(itemStack, ConfigurationManager.getConfigNode("mbg.invite.ai", String.class));
            }
            if (d != 0.0) {
                Helper.addItemLore(itemStack, Helper.format(ConfigurationManager.getConfigNode("mbg.costlore", String.class), "{cost}:" + d));
            }
            if (string != null) {
                String[] stringArray = string.split("#");
                int n = stringArray.length;
                int n2 = 0;
                while (n2 < n) {
                    String string2 = stringArray[n2];
                    Helper.addItemLore(itemStack, "&a" + string2);
                    ++n2;
                }
            } else {
                Helper.addLore(itemStack, ConfigurationManager.getConfigNode("mbg.noinstructions", String.class));
            }
            this.items.add(itemStack);
        }
        super.initialize(player);
    }

    @Override
    public String getTitle() {
        return String.valueOf(ConfigurationManager.getConfigNode("mbg.invite.select", String.class)) + " (" + this.items.size() + ")";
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

