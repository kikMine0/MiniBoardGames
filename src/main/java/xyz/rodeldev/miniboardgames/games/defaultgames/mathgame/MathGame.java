/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.DyeColor
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.mathgame;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.SplittableRandom;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.mathgame.Operator;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class MathGame
extends InventoryGame {
    int result = -1;
    int realResult = -1;
    int firstNumber = 1;
    int secondNumber = 2;
    int correct;
    int incorrect;
    int rounds = 10;
    Operator operator;
    SplittableRandom rand = new SplittableRandom();

    @Override
    public void onGameStart() {
        this.rounds = this.getConfigNode("rounds", Integer.class);
        this.fillAll(this.getCover());
        this.title();
        this.createOperation();
        this.print();
    }

    public void check() {
        if (this.result != -1 && this.realResult == this.result) {
            this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
            this.playSoundToAll(SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
            this.incrementStat(this.getSinglePlayer(), "correct", 1);
            ++this.correct;
            this.result = -1;
            this.createOperation();
            --this.rounds;
        } else if (this.numLen(this.result) == 2) {
            this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            this.incrementStat(this.getSinglePlayer(), "incorrect", 1);
            ++this.incorrect;
            this.result = -1;
            --this.rounds;
        }
        if (this.rounds <= 0) {
            this.endGame(true, new Player[0]);
            this.sendTitleAll(this.getStringNode("end.title", new String[0]), this.getStringNode("end.subtitle", "{correct}:" + this.correct, "{total}:" + (this.correct + this.incorrect)));
        } else {
            this.title();
        }
    }

    public void title() {
        this.setInventoryTitle(this.getSinglePlayer(), this.getStringNode("title", "{correct}:" + this.correct, "{total}:" + (this.correct + this.incorrect)));
    }

    public void print() {
        this.printOperation(this.firstNumber, this.secondNumber, this.result, this.operator);
        this.printKeyboard();
    }

    public void printOperation(int n, int n2, int n3, Operator operator) {
        int n4 = 10;
        String string = n + operator.operator + n2 + "=" + (n3 == -1 ? "__" : String.format("%02d", n3));
        for (ItemStack itemStack : BannerBuilder.buildString(string, DyeColor.WHITE, DyeColor.BLACK)) {
            this.sendToAllClients(Helper.setItemName(itemStack, "&9" + string), n4);
            ++n4;
        }
    }

    public void printKeyboard() {
        int n = 36;
        for (char c : "1234567890X".toCharArray()) {
            DyeColor dyeColor = DyeColor.BLACK;
            if (c == 'X') {
                dyeColor = DyeColor.RED;
            }
            this.sendToAllClients(Helper.setItemName(BannerBuilder.buildCharacter(String.valueOf(c), DyeColor.WHITE, dyeColor), "&9" + String.valueOf(c)), n);
            ++n;
        }
    }

    public void createOperation() {
        this.operator = Operator.values()[this.rand.nextInt(Operator.values().length)];
        if (this.operator == Operator.PLUS) {
            this.firstNumber = this.rand.nextInt(10);
            this.secondNumber = this.rand.nextInt(10);
            this.realResult = this.firstNumber + this.secondNumber;
        } else if (this.operator == Operator.TAKE) {
            int n = this.rand.nextInt(10);
            int n2 = this.rand.nextInt(10);
            this.firstNumber = Math.max(n, n2);
            this.secondNumber = Math.min(n, n2);
            this.realResult = this.firstNumber - this.secondNumber;
        }
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        int n = inventoryClickEvent.getSlot() - 35;
        if (n > 0 && n <= 11) {
            if (n == 10) {
                n = 0;
            } else if (n == 11) {
                this.result = -1;
                this.print();
                return;
            }
            this.result = this.result == -1 ? n : (this.numLen(this.result) == 1 ? Integer.parseInt(this.result + "" + n) : -1);
            this.check();
        }
        this.print();
    }

    public int numLen(int n) {
        return String.valueOf(n).length();
    }

    @Override
    public String getName() {
        return "MathGame";
    }

    @Override
    public int getMinPlayers() {
        return 1;
    }

    @Override
    public int getMaxPlayers() {
        return 1;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(MaterialFallback.WRITABLE_BOOK.material());
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.BLUE;
    }

    @Override
    public String getShortName() {
        return "math";
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("title", "&9Math: &a{correct}/{total}");
        hashMap.put("rounds", 10);
        hashMap.put("end.title", "&cGameOver");
        hashMap.put("end.subtitle", "&7You complete correct {correct} of {total}");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("correct", "INT(10)");
        linkedHashMap.put("incorrect", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getGameInstructions() {
        return "Solve the math problems!";
    }
}

