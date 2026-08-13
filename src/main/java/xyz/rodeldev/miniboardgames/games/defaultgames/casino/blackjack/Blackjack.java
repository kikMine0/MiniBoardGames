/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.milkbowl.vault.economy.EconomyResponse
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.scheduler.BukkitRunnable
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.casino.blackjack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.api.PokerCard;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.casino.blackjack.BlackJackDeck;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Blackjack
extends InventoryGame {
    private BlackJackDeck dealer;
    private List<BlackJackDeck> hands = new ArrayList<BlackJackDeck>();
    private boolean selecting = false;
    private boolean selectingBet = true;
    private Map<Integer, Double> betMap = new HashMap<Integer, Double>();
    private double initialBet = 0.0;
    private double spent = 0.0;
    private int currentHand = 0;
    private boolean dealerTurn;

    @Override
    public void onGameStart() {
        this.dealer = new BlackJackDeck();
        this.display();
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        int n = inventoryClickEvent.getSlot();
        Player player = this.getPlayerSingle();
        if (this.selectingBet) {
            if (this.betMap.containsKey(n)) {
                this.initialBet = this.betMap.get(n);
                this.selectingBet = false;
                if (MBG.econ == null) {
                    this.sendChatMessageAll("&cPlease install vault to enable this game!");
                    this.endGame(false, false, new Player[0]);
                    return;
                }
                if (!MBG.econ.has((OfflinePlayer)player, this.initialBet)) {
                    this.sendChatMessageAll(ConfigurationManager.getConfigNode("mbg.cost.nomoney", String.class));
                    this.endGame(false, false, new Player[0]);
                    return;
                }
                if (!this.withdrawMoney(this.initialBet)) {
                    return;
                }
                this.log(player.getName() + " started a new game betting " + this.initialBet);
                this.currentHand = 0;
                this.hands.clear();
                this.hands.add(new BlackJackDeck().setBet(this.initialBet));
                this.display();
                this.start();
                this.playSoundToAll(SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
                this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
            } else {
                this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        } else if (this.selecting) {
            if (n >= 45) {
                Material material = inventoryClickEvent.getCurrentItem().getType();
                boolean bl = true;
                if (material == MaterialFallback.OAK_STAIRS.material()) {
                    this.playSoundToAll(SoundHelper.BLOCK_PISTON_CONTRACT, 1.0f, 1.0f);
                    this.incrementStat(this.getSinglePlayer(), "stands", 1);
                    this.stand();
                } else {
                    switch (material) {
                        case IRON_SWORD: {
                            this.playSoundToAll(SoundHelper.BLOCK_PISTON_EXTEND, 1.0f, 1.0f);
                            this.incrementStat(this.getSinglePlayer(), "hits", 1);
                            this.delayedHit(false);
                            break;
                        }
                        case GLOWSTONE_DUST: {
                            this.playSoundToAll(SoundHelper.ENTITY_ARROW_HIT, 1.0f, 1.5f);
                            this.incrementStat(this.getSinglePlayer(), "doubleDowns", 1);
                            bl = this.delayedHit(true);
                            break;
                        }
                        case SHEARS: {
                            this.playSoundToAll(SoundHelper.BLOCK_DISPENSER_DISPENSE, 1.0f, 1.0f);
                            this.incrementStat(this.getSinglePlayer(), "splits", 1);
                            bl = this.delayedSplit();
                            break;
                        }
                        default: {
                            bl = false;
                            this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                        }
                    }
                }
                if (bl) {
                    this.selecting = false;
                    this.display();
                }
            } else {
                this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        }
    }

    @Override
    public String getGameInstructions() {
        return "Don't go over 21 or lower than the dealer's hand";
    }

    private boolean delayedSplit() {
        if (!this.withdrawMoney(this.initialBet)) {
            return false;
        }
        this.log(this.getPlayerSingle().getName() + " split and increment the bet by " + this.initialBet);
        final BlackJackDeck blackJackDeck = new BlackJackDeck();
        blackJackDeck.setBet(this.initialBet);
        blackJackDeck.push(this.hands.get(this.currentHand).pop());
        this.hands.add(blackJackDeck);
        this.display();
        this.interval(new BukkitRunnable(){
            BlackJackDeck hand;
            int step;
            {
                this.hand = (BlackJackDeck)Blackjack.this.hands.get(Blackjack.this.currentHand);
                this.step = 0;
            }

            public void run() {
                if (this.step == 0) {
                    blackJackDeck.draw();
                    Blackjack.this.playSoundToAll(SoundHelper.ENTITY_SHEEP_SHEAR, 1.0f, 1.0f);
                    if (blackJackDeck.eval() == 21) {
                        blackJackDeck.locked = true;
                    }
                } else if (this.step == 1) {
                    this.hand.draw();
                    Blackjack.this.playSoundToAll(SoundHelper.ENTITY_SHEEP_SHEAR, 1.0f, 1.0f);
                } else {
                    if (this.hand.eval() == 21) {
                        Blackjack.this.stand();
                    } else {
                        Blackjack.this.selecting = true;
                        Blackjack.this.showOptions(true, Blackjack.this.checkSplit(this.hand.getCards().get(0), this.hand.getCards().get(1)));
                    }
                    this.cancel();
                    return;
                }
                Blackjack.this.updatePlayerCards();
                ++this.step;
            }
        }, 10L, 15L);
        return true;
    }

    private void playDealer() {
        this.interval(new BukkitRunnable(){

            public void run() {
                int n = Blackjack.this.dealer.eval();
                if (n < 17) {
                    Blackjack.this.dealer.draw();
                    if (n > 21) {
                        ((Blackjack)Blackjack.this).dealer.busted = true;
                    }
                    Blackjack.this.updateDealer();
                    Blackjack.this.playSoundToAll(SoundHelper.ENTITY_SHEEP_SHEAR, 1.0f, 1.0f);
                } else {
                    Blackjack.this.waitTime(() -> Blackjack.this.stop(), 15L);
                    this.cancel();
                }
            }
        }, 20L, 15L);
    }

    private boolean delayedHit(boolean bl) {
        if (bl) {
            BlackJackDeck blackJackDeck = this.hands.get(this.currentHand);
            if (!this.withdrawMoney(this.initialBet)) {
                return false;
            }
            this.log(this.getPlayerSingle().getName() + " doubled the bet to " + this.initialBet * 2.0);
            blackJackDeck.incrementBet(this.initialBet);
        }
        this.waitTime(() -> {
            this.hands.get(this.currentHand).draw();
            this.updatePlayerCards();
            this.playSoundToAll(SoundHelper.ENTITY_SHEEP_SHEAR, 1.0f, 1.0f);
            this.delayedCheck(bl);
        }, 10L);
        return true;
    }

    private void delayedCheck(boolean bl) {
        this.waitTime(() -> {
            int n = this.hands.get(this.currentHand).eval();
            if (this.hands.size() == 1) {
                if (n > 21) {
                    this.hands.get((int)this.currentHand).busted = true;
                    this.updatePlayerCards();
                    this.stop();
                } else if (bl) {
                    this.stand();
                } else {
                    this.selecting = true;
                    this.showOptions(false, false);
                    this.playSoundToAll(SoundHelper.ENTITY_PLAYER_LEVELUP, 1.0f, 0.5f);
                }
            } else if (n > 21) {
                this.hands.get((int)this.currentHand).busted = true;
                this.playSoundToAll(SoundHelper.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
                this.stand();
            } else if (bl) {
                this.stand();
            } else {
                this.selecting = true;
                this.showOptions(false, false);
                this.playSoundToAll(SoundHelper.ENTITY_PLAYER_LEVELUP, 1.0f, 0.5f);
            }
        }, 10L);
    }

    private void stand() {
        this.hands.get((int)this.currentHand).locked = true;
        if (this.hands.size() == 1) {
            this.dealerTurn = true;
            this.updatePlayerCards();
            this.playDealer();
            return;
        }
        this.waitTime(() -> {
            for (int i = 0; i < this.hands.size(); ++i) {
                if (i == this.currentHand || this.hands.get((int)i).locked) continue;
                this.selecting = true;
                this.currentHand = i;
                List<PokerCard> list = this.hands.get(this.currentHand).getCards();
                this.showOptions(true, this.checkSplit(list.get(0), list.get(1)));
                this.updatePlayerCards();
                return;
            }
            this.dealerTurn = true;
            this.updatePlayerCards();
            this.playDealer();
        }, 10L);
    }

    private boolean withdrawMoney(double d) {
        if (!MBG.econ.has((OfflinePlayer)this.getPlayerSingle(), this.initialBet)) {
            this.sendChatMessageAll(ConfigurationManager.getConfigNode("mbg.cost.nomoney", String.class));
            this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return false;
        }
        EconomyResponse economyResponse = MBG.econ.withdrawPlayer((OfflinePlayer)this.getPlayerSingle(), d);
        if (!economyResponse.transactionSuccess()) {
            this.sendChatMessageAll("&cAn error occurred validating your transaction: &6" + economyResponse.errorMessage);
            this.endGame(false, false, new Player[0]);
            return false;
        }
        this.spent += d;
        return true;
    }

    public void start() {
        this.interval(new BukkitRunnable(){
            int step = 0;

            public void run() {
                if (this.step == 0) {
                    Blackjack.this.dealer.draw();
                    Blackjack.this.updateDealer();
                }
                if (this.step < 3) {
                    if (this.step != 0) {
                        ((BlackJackDeck)Blackjack.this.hands.get(0)).draw();
                        Blackjack.this.updatePlayerCards();
                    }
                    Blackjack.this.playSoundToAll(SoundHelper.ENTITY_SHEEP_SHEAR, 1.0f, 1.0f);
                } else {
                    if (((BlackJackDeck)Blackjack.this.hands.get(0)).eval() == 21) {
                        Blackjack.this.stop();
                    } else {
                        Blackjack.this.selecting = true;
                        List<PokerCard> list = ((BlackJackDeck)Blackjack.this.hands.get(0)).getCards();
                        Blackjack.this.showOptions(true, Blackjack.this.checkSplit(list.get(0), list.get(1)));
                        Blackjack.this.playSoundToAll(SoundHelper.ENTITY_PLAYER_LEVELUP, 1.0f, 0.5f);
                    }
                    this.cancel();
                }
                ++this.step;
            }
        }, 20L, 15L);
    }

    public void stop() {
        ArrayList<String> arrayList = new ArrayList<String>();
        double d = this.calculateWinning(arrayList);
        for (String string : arrayList) {
            this.sendChatMessageAll(string);
        }
        this.sendChatMessageAll(this.getStringNode("messages.spent", "{amount}:" + this.spent));
        this.sendChatMessageAll(this.getStringNode("messages.money", "{amount}:" + d));
        EconomyResponse economyResponse = MBG.econ.depositPlayer((OfflinePlayer)this.getPlayerSingle(), d);
        if (!economyResponse.transactionSuccess()) {
            this.log("Error while completing transaction of " + d + " to " + this.getPlayerSingle().getName() + ": " + economyResponse.errorMessage);
            this.sendChatMessageAll("Error while completing your transaction of " + d + ": " + economyResponse.errorMessage);
        }
        this.log(this.getPlayerSingle().getName() + " finished the game spent " + this.spent + "$ and won " + d + "$");
        this.endGame(true, this.getPlayerSingle());
    }

    private double calculateWinning(List<String> list) {
        double d = 0.0;
        list.add(this.getStringNode("messages.summary.title", new String[0]));
        list.add(this.getStringNode("messages.dealer", "{cards}:" + this.dealer.getCards().stream().map(pokerCard -> (pokerCard.getSuit() == PokerCard.Suit.HEARTS || pokerCard.getSuit() == PokerCard.Suit.DIAMONDS ? "&c" : "&7") + pokerCard.getRank().icon + " " + pokerCard.getSuit().icon).collect(Collectors.joining(", "))));
        for (int i = 0; i < this.hands.size(); ++i) {
            String string;
            BlackJackDeck blackJackDeck = this.hands.get(i);
            int n = blackJackDeck.eval();
            int n2 = this.dealer.eval();
            double d2 = 0.0;
            if (!blackJackDeck.busted) {
                d2 = blackJackDeck.bet;
                if (blackJackDeck.getCards().size() == 2 && n == 21 && this.dealer.eval() != 21) {
                    d2 *= this.getConfigNode("multiplier.blackjack", Double.class).doubleValue();
                    string = this.getStringNode("messages.blackjack", new String[0]);
                    this.incrementStat(this.getSinglePlayer(), "blackjacks", 1);
                } else if (n > n2 || n2 > 21) {
                    d2 *= this.getConfigNode("multiplier.win", Double.class).doubleValue();
                    string = this.getStringNode("messages.won", new String[0]);
                    this.incrementStat(this.getSinglePlayer(), "won", 1);
                } else if (n == n2 && (n2 != 21 || this.dealer.getCards().size() != 2)) {
                    string = this.getStringNode("messages.tie", new String[0]);
                    this.incrementStat(this.getSinglePlayer(), "ties", 1);
                } else {
                    d2 = 0.0;
                    string = this.getStringNode("messages.lost", new String[0]);
                }
            } else {
                string = this.getStringNode("messages.bust", new String[0]);
                this.incrementStat(this.getSinglePlayer(), "busts", 1);
            }
            String string2 = "(" + n + ") " + blackJackDeck.getCards().stream().map(pokerCard -> (pokerCard.getSuit() == PokerCard.Suit.HEARTS || pokerCard.getSuit() == PokerCard.Suit.DIAMONDS ? "&c" : "&7") + pokerCard.getRank().icon + " " + pokerCard.getSuit().icon).collect(Collectors.joining(", "));
            list.add(this.getStringNode("messages.summary.entry", "{hand}:" + (i + 1), "{amount}:" + d2, "{action}:" + string, "{cards}:" + string2));
            d += d2;
        }
        return d;
    }

    private void display() {
        this.clear();
        if (this.selectingBet) {
            this.displayBets();
        } else {
            this.updatePlayerCards();
            this.updateDealer();
        }
    }

    private void clear() {
        this.fillAll(this.getCover());
        this.sendToAllClients(MaterialFallback.SKELETON_SKULL.createItem(0, 1, this.getStringNode("dealer", new String[0])), 4);
    }

    private void displayBets() {
        List<Double> list = (List<Double>) (List<?>) this.getConfigList("bets");
        while (list.size() > 3) {
            list.remove(list.size() - 1);
        }
        this.showBets(list);
    }

    private void updatePlayerCards() {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (int i = 0; i < this.hands.size(); ++i) {
            arrayList.add(this.visualDeck(this.hands.get(i), i == this.currentHand, true));
        }
        this.displayInline(arrayList, 27);
    }

    private void updateDealer() {
        ItemStack itemStack = this.visualDeck(this.dealer, false, false);
        this.sendToAllClients(itemStack, 13);
    }

    private void showBets(List<Double> list) {
        this.betMap.clear();
        if (list.size() == 1) {
            this.betMap.put(31, list.get(0));
        }
        if (list.size() == 2) {
            this.betMap.put(30, list.get(0));
            this.betMap.put(32, list.get(1));
        }
        if (list.size() == 3) {
            this.betMap.put(29, list.get(0));
            this.betMap.put(31, list.get(1));
            this.betMap.put(33, list.get(2));
        }
        for (Map.Entry<Integer, Double> entry : this.betMap.entrySet()) {
            this.sendToAllClients(this.createItem(Material.GOLD_NUGGET, 0, 1, this.getStringNode("betLore", "{amount}:" + entry.getValue())), entry.getKey());
        }
    }

    private void showOptions(boolean bl, boolean bl2) {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        arrayList.add(this.createItem(Material.IRON_SWORD, 0, 1, this.getStringNode("options.hit", new String[0])));
        arrayList.add(MaterialFallback.OAK_STAIRS.createItem(0, 1, this.getStringNode("options.stand", new String[0])));
        if (bl) {
            arrayList.add(this.createItem(Material.GLOWSTONE_DUST, 0, 1, this.getStringNode("options.double", new String[0])));
        }
        if (bl2) {
            arrayList.add(this.createItem(Material.SHEARS, 0, 1, this.getStringNode("options.split", new String[0])));
        }
        this.displayInline(arrayList, 45);
    }

    private void displayInline(List<ItemStack> list, int n) {
        switch (list.size()) {
            case 1: {
                this.sendToAllClients(list.get(0), n + 4);
                break;
            }
            case 2: {
                this.sendToAllClients(list.get(0), n + 3);
                this.sendToAllClients(list.get(1), n + 5);
                break;
            }
            case 3: {
                this.sendToAllClients(list.get(0), n + 2);
                this.sendToAllClients(list.get(1), n + 4);
                this.sendToAllClients(list.get(2), n + 6);
                break;
            }
            case 4: {
                this.sendToAllClients(list.get(0), n + 1);
                this.sendToAllClients(list.get(1), n + 3);
                this.sendToAllClients(list.get(2), n + 5);
                this.sendToAllClients(list.get(3), n + 7);
                break;
            }
        }
    }

    private ItemStack visualDeck(BlackJackDeck blackJackDeck, boolean bl, boolean bl2) {
        int n = blackJackDeck.eval();
        ItemStack itemStack = this.createItem(blackJackDeck.busted ? MaterialFallback.MAP.material() : Material.PAPER, 0, n, "&6" + n);
        for (PokerCard pokerCard : blackJackDeck.getCards()) {
            String string = pokerCard.getSuit() == PokerCard.Suit.HEARTS || pokerCard.getSuit() == PokerCard.Suit.DIAMONDS ? "&c" : "&7";
            string = string + pokerCard.getRank().icon + " " + pokerCard.getSuit().icon;
            Helper.addLore(itemStack, string);
        }
        if (bl2) {
            Helper.addLore(itemStack, this.getStringNode("messages.bet", "{amount}:" + blackJackDeck.bet));
        }
        if (bl && !this.dealerTurn) {
            Helper.glowItem(true, itemStack);
        }
        return itemStack;
    }

    private void log(String string) {
        if (this.getConfigNode("logs", Boolean.class).booleanValue()) {
            MBG.getInstance().getLogger().info("[Blackjack] " + string);
        }
    }

    private boolean checkSplit(PokerCard pokerCard, PokerCard pokerCard2) {
        return this.hands.size() < 4 && (pokerCard.getRank().face && pokerCard2.getRank().face || pokerCard.getRank().icon.equalsIgnoreCase(pokerCard2.getRank().icon));
    }

    @Override
    public String getName() {
        return "Blackjack";
    }

    @Override
    public String getShortName() {
        return "bj";
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.IRON_SWORD);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.LIGHT_PURPLE;
    }

    @Override
    public int getMaxPlayers() {
        return 1;
    }

    @Override
    public int getMinPlayers() {
        return 1;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("won", "int(10)");
        linkedHashMap.put("hits", "int(10)");
        linkedHashMap.put("stands", "int(10)");
        linkedHashMap.put("doubleDowns", "int(10)");
        linkedHashMap.put("spits", "int(10)");
        linkedHashMap.put("busts", "int(10)");
        linkedHashMap.put("blackjacks", "int(10)");
        linkedHashMap.put("ties", "int(10)");
        return linkedHashMap;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("dealer", "&6Dealer");
        hashMap.put("logs", true);
        hashMap.put("bets", new double[]{200.0, 500.0, 1000.0});
        hashMap.put("betLore", "&7Click here to bet &6{amount}$");
        hashMap.put("multiplier.blackjack", 2.5);
        hashMap.put("multiplier.win", 2.0);
        hashMap.put("messages.spent", "&7You spent: &6{amount}$");
        hashMap.put("messages.money", "&7You won: &6{amount}$");
        hashMap.put("messages.bet", "&7Bet: &6{amount}$");
        hashMap.put("messages.summary.entry", "&7Hand {hand} ({action}&7):&6 {amount}$ &7[{cards}&7]");
        hashMap.put("messages.summary.title", "&6--||-- &aSummary &6--||--");
        hashMap.put("messages.dealer", "&7Dealer Card: &7[{cards}&7]");
        hashMap.put("messages.bust", "&4Bust");
        hashMap.put("messages.tie", "&6Tie");
        hashMap.put("messages.blackjack", "&dBlackjack");
        hashMap.put("messages.won", "&aWon");
        hashMap.put("messages.lost", "&cLost");
        hashMap.put("options.hit", "&7Hit");
        hashMap.put("options.stand", "&aStand");
        hashMap.put("options.double", "&6Double");
        hashMap.put("options.split", "&5Split");
        return hashMap;
    }
}

