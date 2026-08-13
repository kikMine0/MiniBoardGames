/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.battleship;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.battleship.CaptainData;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.Vector2;

public class BattleshipGame
extends InventoryGame {
    private GameState state = GameState.PLACING_SHIPS;
    private HashMap<UUID, CaptainData> captainData = new HashMap();
    private List<UUID> playerIndex = new ArrayList<UUID>();
    private UUID turn;
    private boolean locked = false;
    private static final int NULL = 0;
    private static final int SHIP = 1;
    private static final int RED = 2;
    private static final int WHITE = 3;
    private static final int[] SIZES = new int[]{2, 3, 4, 5};
    private static int SIZE = -1;
    private static ItemStack water;
    private ItemStack sign;
    private ItemStack atttackSign;
    private ItemStack gotoBoard;
    private ItemStack gotoAttack;

    @Override
    public void onGameStart() {
        if (water == null) {
            water = MaterialFallback.LIGHT_BLUE_STAINED_GLASS_PANE.createItem(0, 1, "&r");
        }
        this.sign = this.createItem(Material.OAK_SIGN, 0, 1, this.getStringNode("selector.help.title", new String[0]));
        Helper.addLore(this.sign, (String[])this.getConfigList("selector.help.lore").stream().map(object -> object.toString()).toArray(String[]::new));
        this.atttackSign = this.createItem(Material.OAK_SIGN, 0, 1, this.getStringNode("attack.help.title", new String[0]));
        Helper.addLore(this.atttackSign, (String[])this.getConfigList("attack.help.lore").stream().map(object -> object.toString()).toArray(String[]::new));
        this.gotoBoard = this.createItem(Material.COMPASS, 0, 1, this.getStringNode("navigation.board", new String[0]));
        this.gotoAttack = this.createItem(Material.DIAMOND_SWORD, 0, 1, this.getStringNode("navigation.attack", new String[0]));
        if (SIZE == -1) {
            SIZE = 0;
            for (int i = 0; i < SIZES.length; ++i) {
                SIZE += SIZES[i];
            }
        }
        this.playerIndex.addAll(this.players.keySet());
        this.setInventoryTitleAll(this.getStringNode("placing_ships", new String[0]));
        for (UUID uUID : this.players.keySet()) {
            this.captainData.put(uUID, new CaptainData());
        }
        for (UUID uUID : this.players.keySet()) {
            this.updateSideMenu(uUID);
            this.updateBoard(uUID);
        }
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        ClickType clickType = inventoryClickEvent.getClick();
        Vector2 vector2 = this.getSlot(inventoryClickEvent.getSlot()).swap();
        UUID uUID = this.other(this.turn);
        UUID uUID2 = inventoryClickEvent.getWhoClicked().getUniqueId();
        CaptainData captainData = this.captainData.get(uUID);
        CaptainData captainData2 = this.captainData.get(uUID2);
        if (this.state == GameState.PLACING_SHIPS) {
            if (vector2.getY() == 8 && vector2.getX() < SIZES.length) {
                if (!captainData2.isInUse(vector2.getX())) {
                    captainData2.setSelected(vector2.getX());
                } else {
                    this.playSound(uUID2, SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    this.sendChatMessage(uUID2, this.getStringNode("selector.loreused", new String[0]));
                }
            } else if (captainData2.hasSelectedShip()) {
                int n = this.setShip(vector2.getX(), vector2.getY(), SIZES[captainData2.getSelectedShip()], clickType.isLeftClick() ? 0 : 1, captainData2.board);
                if (n == 0) {
                    this.updateBoard(uUID2);
                    this.playSound(uUID2, SoundHelper.ENTITY_GENERIC_SPLASH, 1.0f, 1.0f);
                    captainData2.setInUse(captainData2.getSelectedShip());
                    captainData2.setSelected(-1);
                    this.updateSideMenu(uUID2);
                    this.updateSideMenu(this.other(uUID2));
                    this.checkStartGame();
                } else {
                    this.playSound(uUID2, SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    this.sendChatMessage(uUID2, this.getStringNode(n == 1 ? "place.outofbound" : "place.overship", new String[0]));
                }
            } else {
                this.playSound(uUID2, SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                this.sendChatMessage(uUID2, this.getStringNode("selector.noselected", new String[0]));
            }
        } else if (vector2.getY() == 8) {
            if (inventoryClickEvent.getSlot() == 53) {
                captainData2.currentBoard = captainData2.currentBoard == CaptainData.Board.ATTACK_BOARD ? CaptainData.Board.SELF_BOARD : CaptainData.Board.ATTACK_BOARD;
                this.update(uUID2);
            }
        } else if (captainData2.currentBoard == CaptainData.Board.ATTACK_BOARD && this.turn == uUID2 && !this.locked) {
            if (captainData2.attack_board[vector2.getX()][vector2.getY()] == 0) {
                this.playSoundToAll(SoundHelper.ENTITY_CREEPER_PRIMED, 1.0f, 1.0f);
                this.incrementStat(uUID2, "bombsLaunched", 1);
                this.locked = true;
                this.waitTime(() -> {
                    int n = captainData.board[vector2.getX()][vector2.getY()];
                    if (n == 1) {
                        captainData2.attack_board[vector2.getX()][vector2.getY()] = 2;
                        captainData.board[vector2.getX()][vector2.getY()] = 2;
                        this.playSoundToAll(SoundHelper.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
                        this.incrementStat(uUID2, "bombsLandedInShips", 1);
                    } else if (n == 0) {
                        captainData2.attack_board[vector2.getX()][vector2.getY()] = 3;
                        captainData.board[vector2.getX()][vector2.getY()] = 3;
                        this.playSoundToAll(SoundHelper.ENTITY_GENERIC_SPLASH, 1.0f, 1.0f);
                        this.incrementStat(uUID2, "bombsLandedInWater", 1);
                    }
                    this.updateBoard(uUID2);
                    this.updateBoard(this.other(uUID2));
                    if (!this.winCheck()) {
                        this.waitTime(() -> {
                            this.turn = this.other(this.turn);
                            this.updateNextTurn();
                            this.locked = false;
                        }, 20L);
                    }
                }, 20L);
            } else {
                this.playSound(uUID2, SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        }
    }

    public boolean winCheck() {
        for (Map.Entry<UUID, CaptainData> entry : this.captainData.entrySet()) {
            int[][] nArray = this.captainData.get((Object)this.other((UUID)entry.getKey())).board;
            boolean bl = true;
            block1: for (int i = 0; i < nArray.length; ++i) {
                for (int j = 0; j < nArray[i].length; ++j) {
                    if (nArray[i][j] != 1) continue;
                    bl = false;
                    break block1;
                }
            }
            if (!bl) continue;
            this.win(entry.getKey());
            return true;
        }
        return false;
    }

    public void win(UUID uUID) {
        Player player = this.getBPlayer(uUID);
        this.incrementStat(uUID, "wins", 1);
        this.incrementStat(this.other(uUID), "lose", 1);
        this.sendTitleAll(this.getStringNode("win.title", "{player}:" + player.getName()), this.getStringNode("win.subtitle", new String[0]));
        this.endGame(true, player);
    }

    public void checkStartGame() {
        for (CaptainData captainData : this.captainData.values()) {
            if (captainData.placed() == SIZES.length) continue;
            return;
        }
        this.playSoundToAll(SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
        this.turn = this.playerIndex.get(Helper.random.nextInt(this.playerIndex.size()));
        this.state = GameState.INGAME;
        this.updateNextTurn();
    }

    public void updateNextTurn() {
        this.captainData.get((Object)this.turn).currentBoard = CaptainData.Board.ATTACK_BOARD;
        this.captainData.get((Object)this.other((UUID)this.turn)).currentBoard = CaptainData.Board.SELF_BOARD;
        this.update(this.turn);
        this.update(this.other(this.turn));
        this.playSound(this.turn, SoundHelper.BLOCK_NOTE_PLING, 1.0f, 2.0f);
        this.playSound(this.other(this.turn), SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
    }

    public int setShip(int n, int n2, int n3, int n4, int[][] nArray) {
        int n5 = this.checkShip(n, n2, n3, n4, nArray);
        if (n5 != 0) {
            return n5;
        }
        for (int i = 0; i < n3; ++i) {
            int n6 = n - (n4 == 0 ? i : 0);
            int n7 = n2 + (n4 == 1 ? i : 0);
            if (n6 < 0 || n7 > 7) {
                return 1;
            }
            nArray[n6][n7] = 1;
        }
        return n5;
    }

    public int checkShip(int n, int n2, int n3, int n4, int[][] nArray) {
        for (int i = 0; i < n3; ++i) {
            int n5 = n - (n4 == 0 ? i : 0);
            int n6 = n2 + (n4 == 1 ? i : 0);
            if (n5 < 0 || n6 > 7) {
                return 1;
            }
            if (nArray[n5][n6] != 1) continue;
            return 2;
        }
        return 0;
    }

    public void update(UUID uUID) {
        if (this.state == GameState.INGAME) {
            CaptainData captainData = this.captainData.get(uUID);
            Player player = this.getBPlayer(this.turn);
            this.setInventoryTitle(uUID, this.getStringNode(captainData.currentBoard != CaptainData.Board.SELF_BOARD ? "board.attack" : "board.self", "{turn}:" + (this.turn.equals(uUID) ? this.getStringNode("your_turn", new String[0]) : this.getStringNode("turn", "{player}:" + player.getName()))));
        }
        this.updateBoard(uUID);
        this.updateSideMenu(uUID);
    }

    public void updateBoard(UUID uUID) {
        CaptainData captainData = this.captainData.get(uUID);
        int[][] nArray = captainData.getCurrentBoard();
        for (int i = 0; i < nArray.length; ++i) {
            for (int j = 0; j < nArray[i].length; ++j) {
                int n = nArray[i][j];
                ItemStack itemStack = n == 0 ? water : (n == 1 ? new ItemStack(MaterialFallback.OAK_BOAT.material()) : (n == 3 ? MaterialFallback.WHITE_STAINED_GLASS_PANE.createItem(0, 1, "&r") : MaterialFallback.RED_STAINED_GLASS_PANE.createItem(0, 1, "&r")));
                this.sendItem(uUID, itemStack, this.getSlot(j, i));
            }
        }
    }

    public void updateSideMenu(UUID uUID) {
        CaptainData captainData = this.captainData.get(uUID);
        if (this.state == GameState.PLACING_SHIPS) {
            int n = 0;
            this.sendItem(uUID, this.sign, 44);
            Player player = this.getBPlayer(this.other(uUID));
            CaptainData captainData2 = this.captainData.get(player.getUniqueId());
            this.sendItem(uUID, Helper.addItemLore(Helper.headizer(player.getUniqueId(), MaterialFallback.PLAYER_HEAD.createItem(0, 1, player.getDisplayName())), this.getStringNode("selector.other", "{player}:" + player.getName(), "{placed}:" + captainData2.placed(), "{max}:" + SIZES.length)), 53);
            for (int i = 8; i <= 53; i += 9) {
                if (n == 4) {
                    return;
                }
                ItemStack itemStack = MaterialFallback.OAK_BOAT.createItem(0, SIZES[n], this.getStringNode("selector.title", "{size}:" + SIZES[n]));
                if (captainData.isInUse(n)) {
                    itemStack = Helper.addItemLore(itemStack, this.getStringNode("selector.loreused", new String[0]));
                } else {
                    itemStack = Helper.addItemLore(itemStack, this.getStringNode("selector.loreunused", new String[0]));
                    itemStack = Helper.glowItem(true, itemStack);
                }
                this.sendItem(uUID, itemStack, i);
                ++n;
            }
        } else {
            for (int i = 8; i <= 53; i += 9) {
                this.sendItem(uUID, this.getCover(), i);
            }
            if (captainData.currentBoard == CaptainData.Board.ATTACK_BOARD) {
                this.sendItem(uUID, this.atttackSign, 26);
                this.sendItem(uUID, this.gotoBoard, 53);
            } else {
                this.sendItem(uUID, this.gotoAttack, 53);
            }
        }
    }

    public UUID other(UUID uUID) {
        return this.playerIndex.get(this.playerIndex.indexOf(uUID) == 0 ? 1 : 0);
    }

    @Override
    public String getName() {
        return "BattleShip";
    }

    @Override
    public int getMaxPlayers() {
        return 2;
    }

    @Override
    public int getMinPlayers() {
        return 2;
    }

    @Override
    public String getShortName() {
        return "shipswar";
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(MaterialFallback.OAK_BOAT.material());
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.BLUE;
    }

    @Override
    public String getGameInstructions() {
        return "Sink your friend's ship";
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("placing_ships", "&cPlace your ships");
        hashMap.put("selector.title", "&aSize {size}");
        hashMap.put("selector.loreunused", "&6Click to select");
        hashMap.put("selector.loreused", "&7This ship is already used");
        hashMap.put("selector.noselected", "&cYou don't have any ship selected");
        hashMap.put("selector.help.title", "&6How to place your ships:");
        hashMap.put("selector.help.lore", new String[]{"&aSelect a ship to place", "&aLeft Click: Place the ship vertically", "&aRight Click: Place the ship horizontally"});
        hashMap.put("selector.other", "&6{player}&7 placed &6{placed}&7 of &6{max}&7 ships");
        hashMap.put("place.outofbound", "&cIn this place the ship will leave from the board!");
        hashMap.put("place.overship", "&cYou cannot place ships over others!");
        hashMap.put("board.attack", "&cAttack (&6{turn}&c)");
        hashMap.put("board.self", "&aYou Board (&6{turn}&a)");
        hashMap.put("turn", "{player} &7turn");
        hashMap.put("your_turn", "&6Your turn");
        hashMap.put("attack.help.title", "&6How to attack:");
        hashMap.put("attack.help.lore", new String[]{"&aClick in any slot", "&aThe bombs will be launched", "&aIf you impact a ship the slot will turn &cred", "&aIf you don't impact ships the slot will turn &fwhite"});
        hashMap.put("navigation.attack", "&cGo to attack menu");
        hashMap.put("navigation.board", "&aGo to your board");
        hashMap.put("win.title", "&6{player}&a win the war!");
        hashMap.put("win.subtitle", "&4Ahoy captain!");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("bombsLaunched", "INT(10)");
        linkedHashMap.put("bombsLandedInWater", "INT(10)");
        linkedHashMap.put("bombsLandedInShips", "INT(10)");
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        return linkedHashMap;
    }

    static enum GameState {
        PLACING_SHIPS,
        INGAME;

    }
}

