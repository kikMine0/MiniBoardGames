/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.primitives.Ints
 *  org.bukkit.ChatColor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapFont
 *  org.bukkit.map.MinecraftFont
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas;

import com.google.common.primitives.Ints;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import javax.imageio.ImageIO;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapFont;
import org.bukkit.map.MinecraftFont;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.Chimeney;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.Gif;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.Santa;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.Snow;
import xyz.rodeldev.miniboardgames.games.map.prefabs.PixelFX;
import xyz.rodeldev.miniboardgames.games.map.prefabs.StaticText;
import xyz.rodeldev.miniboardgames.utils.CronoManager;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.Messenger;
import xyz.rodeldev.miniboardgames.utils.TimerAPI;

public class ThisIsXmas
extends MapGame {
    public static List<BufferedImage> assets = new ArrayList<BufferedImage>();
    protected long lastGif = 0L;
    protected int points = 0;
    protected int objetives = 0;
    protected int heal = 3;
    protected long start;
    protected long die = 0L;
    protected StaticText ps;
    protected StaticText timerPs;
    protected boolean reverse = false;
    protected TimerAPI timer = new TimerAPI(180000L);
    protected Location sl = null;

    @Override
    public void onGameStart() {
        this.setClearColor(ThisIsXmas.matchColor(Color.BLUE.darker().darker()));
        if (ConfigurationManager.getConfigNode("mbg.debugmode", Boolean.class).booleanValue()) {
            this.drawCollisionBox = true;
            this.debug = true;
        }
        this.sl = this.player.getLocation();
        this.timer.start();
        this.start = System.currentTimeMillis();
        this.createInstance(10, 10, new Santa());
        this.ps = new StaticText("", (MapFont)MinecraftFont.Font);
        this.createInstance(3, 16, this.ps);
        this.timerPs = new StaticText("", (MapFont)MinecraftFont.Font);
        this.createInstance(3, 25, this.timerPs);
        this.ps.setLayer(4);
        this.timerPs.setLayer(4);
    }

    public static void setupAssets() {
        if (assets.isEmpty()) {
            try {
                String string = "assets/tix/";
                assets.add(ImageIO.read(MBG.getInstance().getResource(string + "santa.png")));
                assets.add(ImageIO.read(MBG.getInstance().getResource(string + "gif1.png")));
                assets.add(ImageIO.read(MBG.getInstance().getResource(string + "hearth.png")));
                assets.add(ImageIO.read(MBG.getInstance().getResource(string + "chimeny.png")));
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
    }

    @Override
    public void draw(MapCanvas mapCanvas, Player player) {
        int n;
        this.clear();
        this.setDrawColor(Color.RED);
        this.createInstance(new SplittableRandom().nextInt(this.getSize()), 0, new Snow());
        for (n = 0; n < this.heal; ++n) {
            this.drawImage(3 + n * 11, 3, assets.get(2));
        }
        if (Math.round(Math.random() * 10.0) == 0L) {
            n = 0;
            for (int i = 0; i < this.gameObject.size(); ++i) {
                if (!(this.gameObject.get(i) instanceof Chimeney)) continue;
                n = 1;
            }
            if (n == 0) {
                ++this.objetives;
                Chimeney chimeney = new Chimeney();
                this.createInstance(Math.min(Math.max(Ints.checkedCast((long)Math.round(Math.random() * (double)this.getSize())), chimeney.getWidth()), this.getSize() - chimeney.getWidth()), this.getSize(), chimeney);
            }
        }
        this.ps.setText(this.getStringNode("points", "{points}:" + this.points));
        long l = this.timer.getRemaing() / 1000L;
        String string = "&a";
        if (l < 30L) {
            string = "&e";
        }
        if (l < 10L) {
            string = "&c";
        }
        string = string + "&l";
        if (!this.timer.isFinished()) {
            CronoManager cronoManager = new CronoManager(l * 1000L);
            String object = String.valueOf(cronoManager.getMinutes()).length() == 1 ? "0" + String.valueOf(cronoManager.getMinutes()) : String.valueOf(cronoManager.getMinutes());
            String string2 = String.valueOf(cronoManager.getSeconds()).length() == 1 ? "0" + String.valueOf(cronoManager.getSeconds()) : String.valueOf(cronoManager.getSeconds());
            this.timerPs.setText(string + object + ":" + string2);
        } else if (this.die == 0L) {
            this.die = System.currentTimeMillis();
            PixelFX.destroyImage(((GameObject)this.gameObject.get((int)0)).x, ((GameObject)this.gameObject.get((int)0)).y, assets.get(0), this);
        }
        this.drawObjects();
        if (this.heal <= 0 && this.die == 0L) {
            this.die = System.currentTimeMillis();
            PixelFX.destroyImage(((GameObject)this.gameObject.get((int)0)).x, ((GameObject)this.gameObject.get((int)0)).y, assets.get(0), this);
        }
        if (this.die != 0L && System.currentTimeMillis() - this.die > 3000L) {
            this.incrementStat(player.getUniqueId(), "points", this.points);
            for (Map.Entry entry : ((Map<?, ?>)((LinkedHashMap)this.currentStats.get(player.getUniqueId()))).entrySet()) {
                if (((String)entry.getKey()).equals("timesPlayed")) continue;
                Messenger.sendMessage((CommandSender)player, ConfigurationManager.getConfigNode("mbg.database.columns." + (String)entry.getKey(), String.class) + ": " + entry.getValue());
            }
            if (this.getConfigNode("broadcast", Boolean.class).booleanValue() && this.points != 0) {
                this.sendChatBroadcast(this.getStringNode("broadcastMsg", "{player}:" + player.getDisplayName(), "{points}:" + this.points));
            }
            this.endGame(true, new Player[0]);
        }
    }

    @Override
    public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
        if (playerMoveEvent.getFrom().getBlockY() + 1 == playerMoveEvent.getTo().getBlockY() && this.die == 0L && System.currentTimeMillis() - this.lastGif > 1000L) {
            this.createInstance(((GameObject)this.gameObject.get((int)0)).x + ((GameObject)this.gameObject.get(0)).getWidth() / 2, ((GameObject)this.gameObject.get((int)0)).y, new Gif());
            this.lastGif = System.currentTimeMillis();
        }
        if (Math.round(playerMoveEvent.getFrom().getYaw()) != Math.round(playerMoveEvent.getTo().getYaw()) && this.die == 0L) {
            if (playerMoveEvent.getFrom().getYaw() > playerMoveEvent.getTo().getYaw()) {
                ((GameObject)this.gameObject.get((int)0)).x -= 2;
                this.reverse = false;
            } else {
                ((GameObject)this.gameObject.get((int)0)).x += 2;
                this.reverse = true;
            }
        }
        if (this.sl != null) {
            Location playerLoc = playerMoveEvent.getPlayer().getLocation();
            Location locked = new Location(this.sl.getWorld(), this.sl.getX(), playerLoc.getY(), this.sl.getZ(), playerLoc.getYaw(), playerLoc.getPitch());
            playerMoveEvent.getPlayer().teleport(locked);
        }
    }

    @Override
    public String getName() {
        return "ThisIsXmas";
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
        return new ItemStack(MaterialFallback.SNOWBALL.material());
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.WHITE;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("points", "&e&lPoints: &a&l{points}");
        hashMap.put("gainPoints", "+{points} points!");
        hashMap.put("broadcast", true);
        hashMap.put("broadcastMsg", "&c{player}&6 win &c{points} points&6 in &fThis Is Xmas");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("points", "INT(10)");
        linkedHashMap.put("thrownGifs", "INT(10)");
        linkedHashMap.put("thrownBonusGifs", "INT(10)");
        linkedHashMap.put("kidsWithGifs", "INT(10)");
        linkedHashMap.put("kidsWithoutGifs", "INT(10)");
        linkedHashMap.put("failedGifs", "INT(10)");
        return linkedHashMap;
    }

    public void destoyHearth() {
        int n = 3 + (this.heal - 1) * 11;
        int n2 = 3;
        --this.heal;
        PixelFX.destroyImage(n, n2, assets.get(2), this);
    }

    @Override
    public String getGameInstructions() {
        return "Move with santa with your head#Throw gifs jumping#And try to give gifs to all chimneys";
    }

    @Override
    public String getShortName() {
        return "thisisxm";
    }
}

