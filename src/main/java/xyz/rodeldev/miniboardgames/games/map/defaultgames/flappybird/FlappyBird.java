/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapCanvas
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SplittableRandom;
import javax.imageio.ImageIO;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapCanvas;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.map.AssetsControl;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird.Bird;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird.Floor;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird.Number;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird.Tube;
import xyz.rodeldev.miniboardgames.utils.CompatiblityUtils;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.ImageUtils;
import xyz.rodeldev.miniboardgames.utils.Messenger;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class FlappyBird
extends MapGame {
    long timer = 0L;
    public int points = 0;
    public boolean started = false;
    SplittableRandom random = new SplittableRandom();
    Number number = new Number();
    Bird bird = new Bird();
    Location sl = null;

    @Override
    public void onAssetRegister() {
        try {
            BufferedImage bufferedImage = ImageIO.read(MBG.getInstance().getResource("assets/flappybird/atlas.png"));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 0, 0, 144, 256));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 84, 323, 26, 160));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 56, 323, 26, 160));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 2, 490, 19, 14));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 30, 490, 19, 14));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 58, 490, 19, 14));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 495, 59, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 135, 454, 10, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 291, 159, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 305, 159, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 319, 159, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 333, 159, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 291, 183, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 305, 183, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 319, 183, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 333, 183, 14, 20));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 291, 90, 59, 51));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 292, 0, 168, 10));
            this.addAsset(AssetsControl.cutAtlas(bufferedImage, 292, 10, 168, 18));
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    @Override
    public void onGameStart() {
        this.setClearColor(Color.WHITE);
        this.createInstance(this.getSize() / 2 - this.getAsset(3).getWidth() / 2, this.getSize() / 2 - this.getAsset(3).getHeight() / 2, this.bird);
        this.createInstance(0, 0, this.number);
        this.createInstance(0, 100, new Floor());
        this.sl = this.player.getLocation();
    }

    @Override
    public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
        if (playerMoveEvent.getPlayer() != null && playerMoveEvent.getPlayer().getInventory().getItemInMainHand() != null && CompatiblityUtils.getMapId(playerMoveEvent.getPlayer().getInventory().getItemInMainHand()) == this.view.getId() && this.bird.interact && playerMoveEvent.getFrom().getY() < playerMoveEvent.getTo().getY()) {
            if (!this.started) {
                this.started = true;
            }
            this.bird.force = -1.0;
            if (this.bird.animation == Bird.Animation.IDLE) {
                this.incrementStat(this.player.getUniqueId(), "jumps", 1);
                this.playSoundAll(SoundHelper.ENTITY_PLAYER_SPLASH, 1.0f, 1.0f);
                this.bird.updateAnimation();
            }
            playerMoveEvent.getPlayer().teleport(Helper.getFixedLocation(this.sl, playerMoveEvent.getPlayer()));
        }
    }

    @Override
    public void draw(MapCanvas mapCanvas, Player player) {
        this.clear();
        this.drawImage(0, 0, ImageUtils.resize(this.getAsset(0), this.getSize() / 2, this.getSize()));
        this.drawImage(this.getSize() / 2, 0, ImageUtils.resize(this.getAsset(0), this.getSize() / 2, this.getSize()));
        if ((this.timer == 0L || System.currentTimeMillis() - this.timer > 5000L) && this.started) {
            this.timer = System.currentTimeMillis();
            this.generateTube(this.random.nextInt(40) + 30);
        }
        this.drawObjects();
        this.setDrawColor(Color.white);
        this.number.number = String.valueOf(this.points);
        if (!this.started) {
            this.drawImage(this.getSize() / 2 - this.getAsset(16).getWidth() / 2, this.getSize() / 2 - this.getAsset(16).getHeight() / 2, this.getAsset(16));
        }
        this.drawImage(0, 110, this.getAsset(18));
    }

    public void generateTube(int n) {
        this.createInstance(130, n + 20, new Tube(false));
        this.createInstance(130, n - 15 - this.getAsset(2).getHeight(), new Tube(true));
    }

    @Override
    public String getName() {
        return "FlappyBird";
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
        return new ItemStack(Material.EGG);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.GREEN;
    }

    @Override
    public String getGameInstructions() {
        return "Use space to jump#And try to avoid the tubes";
    }

    public void end() {
        this.incrementStat(this.player.getUniqueId(), "points", this.points);
        for (Map.Entry entry : ((Map<?, ?>)((LinkedHashMap)this.currentStats.get(this.player.getUniqueId()))).entrySet()) {
            if (((String)entry.getKey()).equals("timesPlayed")) continue;
            Messenger.sendMessage((CommandSender)this.player, ConfigurationManager.getConfigNode("mbg.database.columns." + (String)entry.getKey(), String.class) + ": " + entry.getValue());
        }
        if (this.getConfigNode("broadcast", Boolean.class).booleanValue() && this.points != 0) {
            this.sendChatBroadcast(this.getStringNode("broadcastMsg", "{player}:" + this.player.getDisplayName(), "{points}:" + this.points));
        }
        this.endGame(true, new Player[0]);
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("points", "&e&lPoints: &a&l{points}");
        hashMap.put("broadcast", true);
        hashMap.put("broadcastMsg", "&c{player}&6 win &c{points} points&6 in &2FlappyBird");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("points", "INT(10)");
        linkedHashMap.put("jumps", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getShortName() {
        return "fpbrid";
    }
}

