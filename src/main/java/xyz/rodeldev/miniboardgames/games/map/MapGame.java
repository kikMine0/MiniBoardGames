/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.gmail.filoghost.holographicdisplays.api.Hologram
 *  com.gmail.filoghost.holographicdisplays.api.HologramsAPI
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapFont
 *  org.bukkit.map.MapFont$CharacterSprite
 *  org.bukkit.map.MapRenderer
 *  org.bukkit.map.MapView
 *  org.bukkit.map.MinecraftFont
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.util.Vector
 */
package xyz.rodeldev.miniboardgames.games.map;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapFont;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.map.MinecraftFont;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.GameInfo;
import xyz.rodeldev.miniboardgames.games.GameType;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.games.map.AssetsControl;
import xyz.rodeldev.miniboardgames.games.map.CustomMapPalette;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.Spectator;
import xyz.rodeldev.miniboardgames.games.map.shaders.Shader;
import xyz.rodeldev.miniboardgames.messages.Titles;
import xyz.rodeldev.miniboardgames.utils.CompatiblityUtils;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MapChatColor;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.Vector2;

public abstract class MapGame
extends MapRenderer
implements GameInfo,
MBGGame {
    private byte drawColor;
    private byte clearColor;
    private boolean dotted = false;
    public MapCanvas canvas;
    public Player player;
    public MapView view;
    protected int tps = 0;
    private int lastTps = 0;
    private long lastTpsUpdate = 0L;
    private HashMap<String, Long> t = new HashMap();
    private HashMap<String, Long> ttemp = new HashMap();
    private HashMap<String, BufferedImage> textCache = new HashMap();
    private List<Block> playPlayform = new ArrayList<Block>();
    public float vInput;
    public float hInput;
    public static final HashMap<String, AssetsControl> assets = new HashMap();
    private boolean ended = false;
    public List<GameObject> gameObject = new ArrayList<GameObject>();
    public List<UUID> spectators = new ArrayList<UUID>();
    public List<Shader> shaders = new ArrayList<Shader>();
    public boolean debug = false;
    public boolean drawCollisionBox = false;
    public boolean drawTimeMessages = false;
    public HashMap<UUID, LinkedHashMap<String, Integer>> currentStats = new HashMap();
    public HashMap<UUID, Hologram> holograms = new HashMap();

    public MapGame() {
        super(true);
    }

    public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
        float f = (float)(playerMoveEvent.getFrom().getZ() - playerMoveEvent.getTo().getZ());
        if (f != 0.0f) {
            this.vInput = f > 0.0f ? 1.0f : -1.0f;
        }
    }

    public void onChatEvent(AsyncPlayerChatEvent asyncPlayerChatEvent) {
    }

    public void onPlayerInteractEvent(PlayerInteractEvent playerInteractEvent) {
    }

    public void initialize(MapView mapView) {
        this.lastTpsUpdate = System.currentTimeMillis();
        if (MBG.getInstance().useHolographicDisplays && ConfigurationManager.getConfigNode("mbg.mapHolograms", Boolean.class).booleanValue()) {
            Location location = this.player.getLocation();
            Hologram hologram = HologramsAPI.createHologram((Plugin)MBG.getInstance(), (Location)new Location(location.getWorld(), location.getX(), location.getY() + 4.0, location.getZ()));
            hologram.appendTextLine(ChatColor.translateAlternateColorCodes((char)'&', (String)Helper.format(ConfigurationManager.getConfigNode("mbg.hologram", String.class), "{game}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0]))));
            this.holograms.put(this.player.getUniqueId(), hologram);
        }
        if (ConfigurationManager.getConfigNode("playPlatform.enabled", Boolean.class).booleanValue()) {
            int n = (int)Math.floor((double)ConfigurationManager.getConfigNode("playPlatform.size", Integer.class).intValue() / 2.0);
            for (int i = 0; i < ConfigurationManager.getConfigNode("playPlatform.size", Integer.class); ++i) {
                for (int j = 0; j < ConfigurationManager.getConfigNode("playPlatform.size", Integer.class); ++j) {
                    this.playPlayform.add(this.player.getLocation().add(new Vector(i - n, 1, j - n)).getBlock());
                    this.playPlayform.add(this.player.getLocation().add(new Vector(i - n, 0, j - n)).getBlock());
                    this.playPlayform.add(this.player.getLocation().add(new Vector(i - n, -1, j - n)).getBlock());
                    this.player.sendBlockChange(this.player.getLocation().add(new Vector(i - n, 1, j - n)), Material.AIR.createBlockData());
                    this.player.sendBlockChange(this.player.getLocation().add(new Vector(i - n, 0, j - n)), Material.AIR.createBlockData());
                    this.player.sendBlockChange(this.player.getLocation().add(new Vector(i - n, -1, j - n)), Material.valueOf((String)ConfigurationManager.getConfigNode("playPlatform.material", String.class)).createBlockData());
                }
            }
        }
        this.onGameStart();
    }

    public abstract void onGameStart();

    public void onAssetRegister() {
    }

    public void render(MapView mapView, MapCanvas mapCanvas, Player player) {
        if (this.ended) {
            return;
        }
        if (this.currentStats.size() == 0) {
            LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
            linkedHashMap.put("timesPlayed", 1);
            this.currentStats.put(player.getUniqueId(), linkedHashMap);
        }
        this.player = player;
        this.canvas = mapCanvas;
        this.view = mapView;
        if (System.currentTimeMillis() - this.lastTpsUpdate >= 1000L) {
            this.updateTps();
        }
        try {
            this.draw(mapCanvas, player);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        if (this.debug) {
            byte by = this.drawColor;
            this.drawColor = MapGame.matchColor(Color.GREEN);
            this.drawText(0, 0, (MapFont)MinecraftFont.Font, "TPS: " + this.lastTps + ", OB: " + this.gameObject.size(), false);
            int n = 1;
            HashMap<String, Map.Entry<Long, Integer>> object = new HashMap<String, Map.Entry<Long, Integer>>();
            for (final Map.Entry<String, Long> entry : this.ttemp.entrySet()) {
                String string = entry.getKey().split("@")[0].replace(".", ",");
                if (!object.containsKey(string)) {
                    object.put(string, new Map.Entry<Long, Integer>(){

                        @Override
                        public Integer setValue(Integer n) {
                            return 1;
                        }

                        @Override
                        public Integer getValue() {
                            return 1;
                        }

                        @Override
                        public Long getKey() {
                            return (Long)entry.getValue();
                        }
                    });
                    continue;
                }
                final int n2 = (Integer)((Map.Entry)object.get(string)).getValue();
                object.put(string, new Map.Entry<Long, Integer>(){

                    @Override
                    public Integer setValue(Integer n) {
                        return 0;
                    }

                    @Override
                    public Integer getValue() {
                        return n2 + 1;
                    }

                    @Override
                    public Long getKey() {
                        return (Long)entry.getValue();
                    }
                });
            }
            for (Map.Entry<String, Map.Entry<Long, Integer>> entry : object.entrySet()) {
                this.drawText(0, MinecraftFont.Font.getHeight() * n, (MapFont)MinecraftFont.Font, entry.getKey().split(",")[entry.getKey().split(",").length - 1] + "x" + ((Map.Entry)((Object)entry.getValue())).getValue() + " " + ((Map.Entry)((Object)entry.getValue())).getKey(), false);
                ++n;
            }
            this.drawColor = by;
        }
        byte by = this.drawColor;
        for (Shader shader : this.shaders) {
            for (int i = 0; i < this.getSize(); ++i) {
                for (int j = 0; j < this.getSize(); ++j) {
                    try {
                        this.drawColor = MapGame.matchColor(shader.main(i, j, CustomMapPalette.getColor(mapCanvas.getPixel(i, j)), this));
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                    this.drawPixel(i, j);
                }
            }
        }
        this.drawColor = by;
        this.updateSpectator();
        ++this.tps;
        this.vInput = 0.0f;
    }

    public static int getFontWidth(String string) {
        if (ConfigurationManager.getConfigNode("mbg.useChineseMapSystem", Boolean.class).booleanValue()) {
            return string.length() * 10;
        }
        return MinecraftFont.Font.getWidth(string);
    }

    public void updateSpectator() {
        int n;
        HashMap<Vector2, Byte> hashMap = new HashMap<Vector2, Byte>();
        if (this.spectators.size() != 0) {
            for (n = 0; n < this.getSize(); ++n) {
                for (int i = 0; i < this.getSize(); ++i) {
                    hashMap.put(new Vector2(n, i), this.canvas.getPixel(n, i));
                }
            }
        }
        for (n = 0; n < this.spectators.size(); ++n) {
            UUID uUID = this.spectators.get(n);
            Player player = Bukkit.getPlayer((UUID)uUID);
            if (player != null) {
                MapView mapView;
                MapRenderer mapRenderer;
                ItemStack heldItem = player.getInventory().getItemInMainHand();
                int mapId = CompatiblityUtils.getMapId(heldItem);
                if (heldItem == null || !MaterialFallback.FILLED_MAP.compare(heldItem) || mapId == -1 || (mapView = Bukkit.getMap(mapId)) == null || mapView.getRenderers().isEmpty() || (mapRenderer = mapView.getRenderers().get(0)) == null || !(mapRenderer instanceof Spectator)) continue;
                for (Map.Entry entry : hashMap.entrySet()) {
                    ((Spectator)mapRenderer).canvas.setPixel(((Vector2)entry.getKey()).getX(), ((Vector2)entry.getKey()).getY(), ((Byte)entry.getValue()).byteValue());
                }
                continue;
            }
            this.spectators.remove(n);
        }
    }

    public void moveScreen(int n, int n2) {
        int n3;
        HashMap<Vector2, Byte> hashMap = new HashMap<Vector2, Byte>();
        for (n3 = 0; n3 < this.getSize(); ++n3) {
            for (int i = 0; i < this.getSize(); ++i) {
                hashMap.put(new Vector2(i, n3), this.canvas.getPixel(i, n3));
            }
        }
        this.clear();
        n3 = this.drawColor;
        for (Map.Entry entry : hashMap.entrySet()) {
            this.drawColor = (Byte)entry.getValue();
            this.drawPixel(((Vector2)entry.getKey()).getX() + n, ((Vector2)entry.getKey()).getY() + n2);
        }
        this.drawColor = (byte)n3;
    }

    public void drawObjects() {
        Object object;
        LinkedList<GameObject> linkedList = new LinkedList<GameObject>();
        for (int i = 0; i < this.gameObject.size(); ++i) {
            linkedList.add(this.gameObject.get(i));
        }
        Collections.sort(linkedList, new Comparator<GameObject>(){

            @Override
            public int compare(GameObject gameObject, GameObject gameObject2) {
                return Integer.compare(gameObject.getLayer(), gameObject2.getLayer());
            }
        });
        this.t.clear();
        for (GameObject gameObject : linkedList) {
            object = this;
            long l = System.currentTimeMillis();
            gameObject.draw((MapGame)object);
            l = System.currentTimeMillis() - l;
            this.t.put(gameObject.getClass().getName() + "@" + gameObject.hashCode(), l);
        }
        if (this.drawTimeMessages) {
            // empty if block
        }
        for (int i = 0; i < this.gameObject.size(); ++i) {
            if (!this.drawCollisionBox) continue;
            byte by = this.drawColor;
            this.setDrawColor(Color.CYAN);
            object = this.gameObject.get(i);
            this.drawRectangle(((GameObject)object).x + ((GameObject)object).getCollisionXOffset(), ((GameObject)object).y + ((GameObject)object).getCollisionYOffset(), ((GameObject)object).x + ((GameObject)object).getWidth(), ((GameObject)object).y + ((GameObject)object).getHeight(), false);
            this.drawColor = by;
        }
    }

    private void updateTps() {
        this.ttemp.clear();
        this.ttemp.putAll(this.t);
        this.lastTpsUpdate = System.currentTimeMillis();
        this.lastTps = this.tps;
        this.tps = 0;
    }

    public abstract void draw(MapCanvas var1, Player var2);

    public GameObject createInstance(int n, int n2, GameObject gameObject) {
        gameObject.x = n;
        gameObject.y = n2;
        gameObject.initialize(this);
        this.gameObject.add(gameObject);
        return gameObject;
    }

    public void clear() {
        byte by = this.drawColor;
        this.drawColor = this.clearColor;
        for (int i = 0; i < this.getSize(); ++i) {
            for (int j = 0; j < this.getSize(); ++j) {
                this.drawPixel(i, j);
            }
        }
        this.drawColor = by;
    }

    public void drawPixel(int n, int n2) {
        if (n <= 128 && n >= 0 && n2 <= 128 && n2 >= 0 && this.canvas.getPixel(n, n2) != this.drawColor) {
            this.canvas.setPixel(n, n2, this.drawColor);
        }
    }

    public void drawRectangle(int n, int n2, int n3, int n4, boolean bl) {
        for (int i = Math.min(n, n3); i < Math.max(n, n3); ++i) {
            for (int j = Math.min(n2, n4); j < Math.max(n2, n4); ++j) {
                if (!bl) {
                    if (i != n && j != n2 && i + 1 != n3 && j + 1 != n4) continue;
                    if (this.dotted || this.drawCollisionBox) {
                        if ((i + j & 1) != 0) continue;
                        this.drawPixel(i, j);
                        continue;
                    }
                    this.drawPixel(i, j);
                    continue;
                }
                this.drawPixel(i, j);
            }
        }
    }

    public void drawRect(int n, int n2, int n3, int n4, boolean bl) {
        this.drawRectangle(n, n2, n + n3, n2 + n4, bl);
    }

    public void drawCircle(int n, int n2, int n3, boolean bl) {
        int n4 = n;
        int n5 = n2;
        for (int i = n4 - n3; i <= n4 + n3; ++i) {
            for (int j = n5 - n3; j <= n5 + n3; ++j) {
                double d = (n4 - i) * (n4 - i) + (n5 - j) * (n5 - j);
                if (!(d < (double)(n3 * n3)) || bl && d < (double)((n3 - 1) * (n3 - 1))) continue;
                this.drawPixel(i, j);
            }
        }
    }

    public void drawPoint(int n, int n2) {
        this.drawPixel(n, n2);
        this.drawPixel(n - 1, n2);
        this.drawPixel(n + 1, n2);
        this.drawPixel(n, n2 - 1);
        this.drawPixel(n, n2 + 1);
    }

    public void drawTextCentered(int n, int n2, MapFont mapFont, String string, boolean bl) {
        this.drawText(n - MapGame.getFontWidth(string) / 2, n2 - mapFont.getHeight() / 2, mapFont, string, bl);
    }

    public void drawText(int n, int n2, MapFont mapFont, String string, boolean bl) {
        byte by = this.drawColor;
        boolean bl2 = false;
        int n3 = n;
        string = MapChatColor.replaceColorCode(string);
        if (ConfigurationManager.getConfigNode("mbg.useChineseMapSystem", Boolean.class).booleanValue()) {
            BufferedImage bufferedImage = this.textCache.get(string);
            if (bufferedImage == null) {
                bufferedImage = new BufferedImage(128, 128, 2);
                Graphics2D graphics2D = bufferedImage.createGraphics();
                graphics2D.drawString(ChatColor.stripColor((String)ChatColor.translateAlternateColorCodes((char)'&', (String)string)), 0, 11);
                graphics2D.dispose();
                this.textCache.put(string, bufferedImage);
            }
            this.drawImage(n, n2, bufferedImage);
        } else {
            if (!mapFont.isValid(string)) {
                throw new IllegalArgumentException("text contains invalid characters");
            }
            if (mapFont.isValid(string)) {
                for (int i = 0; i < string.length(); ++i) {
                    MapFont.CharacterSprite characterSprite;
                    char c = string.charAt(i);
                    if (c == '\n') {
                        n = n3;
                        n2 += mapFont.getHeight() + 1;
                        continue;
                    }
                    if (c == '\u00a7') {
                        if (string.charAt(i + 1) == 'l') {
                            bl2 = true;
                            i += 2;
                        } else if (string.charAt(i + 1) == 'r' || string.charAt(i + 1) == 'm' || string.charAt(i + 1) == 'n' || string.charAt(i + 1) == 'o') {
                            if (string.charAt(i + 1) == 'r') {
                                bl2 = false;
                            }
                            i += 2;
                        } else {
                            int n4 = string.indexOf(59, i);
                            if (n4 >= 0) {
                                try {
                                    bl2 = false;
                                    this.drawColor = Byte.parseByte(string.substring(i + 1, n4));
                                    i = n4;
                                    continue;
                                }
                                catch (NumberFormatException numberFormatException) {
                                    // empty catch block
                                }
                            }
                        }
                    }
                    if ((characterSprite = mapFont.getChar(string.charAt(i))) == null) continue;
                    for (int j = 0; j < mapFont.getHeight(); ++j) {
                        for (int k = 0; k < characterSprite.getWidth(); ++k) {
                            if (!characterSprite.get(j, k)) continue;
                            if (bl || bl2) {
                                this.drawPixel(n + k, n2 + j);
                                try {
                                    this.drawColor = CustomMapPalette.matchColor(CustomMapPalette.getColor(this.drawColor).darker());
                                }
                                catch (Exception exception) {
                                    // empty catch block
                                }
                                this.drawPixel(n + k + 1, n2 + j + 1);
                                try {
                                    this.drawColor = CustomMapPalette.matchColor(CustomMapPalette.getColor(this.drawColor).brighter());
                                }
                                catch (Exception exception) {}
                                continue;
                            }
                            this.drawPixel(n + k, n2 + j);
                        }
                    }
                    n += characterSprite.getWidth() + 1;
                }
            }
        }
        this.drawColor = by;
    }

    public void drawImage(int n, int n2, Image image) {
        this.drawImage(n, n2, this.renderImage(image), image.getWidth(null), image.getHeight(null));
    }

    public byte[] renderImage(Image image) {
        return CustomMapPalette.imageToBytes(image);
    }

    public void drawImage(int n, int n2, byte[] byArray, int n3, int n4) {
        byte by = this.drawColor;
        for (int i = 0; i < n3; ++i) {
            for (int j = 0; j < n4; ++j) {
                this.drawColor = byArray[j * n3 + i];
                if (this.drawColor == 0) continue;
                this.drawPixel(n + i, n2 + j);
            }
        }
        this.drawColor = by;
    }

    public byte[] imageToBytes(Image image, HashMap<Color, Color> hashMap) {
        BufferedImage bufferedImage = new BufferedImage(image.getWidth(null), image.getHeight(null), 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.drawImage(image, 0, 0, null);
        graphics2D.dispose();
        int[] nArray = new int[bufferedImage.getWidth() * bufferedImage.getHeight()];
        bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), nArray, 0, bufferedImage.getWidth());
        byte[] byArray = new byte[bufferedImage.getWidth() * bufferedImage.getHeight()];
        for (int i = 0; i < nArray.length; ++i) {
            Color color = new Color(nArray[i], true);
            if (hashMap != null) {
                for (Map.Entry<Color, Color> entry : hashMap.entrySet()) {
                    if (!color.equals(entry.getKey())) continue;
                    color = entry.getValue();
                }
            }
            byArray[i] = MapGame.matchColor(color);
        }
        return byArray;
    }

    public int getSize() {
        return 128;
    }

    public static byte matchColor(Color color) {
        return CustomMapPalette.matchColor(color);
    }

    public void setDrawColor(byte by) {
        this.drawColor = by;
    }

    public void setDrawColor(Color color) {
        this.setDrawColor(MapGame.matchColor(color));
    }

    public byte getDrawColor() {
        return this.drawColor;
    }

    @Override
    public GameType getType() {
        return GameType.MAP;
    }

    public boolean isDotted() {
        return this.dotted;
    }

    public void setDotted(boolean bl) {
        this.dotted = bl;
    }

    public byte getClearColor() {
        return this.clearColor;
    }

    public void setClearColor(byte by) {
        this.clearColor = by;
    }

    public void setClearColor(Color color) {
        this.clearColor = MapGame.matchColor(color);
    }

    public <E> E getConfigNode(String string, Class<E> clazz) {
        return ConfigurationManager.getGameNode(this.getProgramName(), string, clazz);
    }

    @Override
    public String getStringNode(String string, String ... stringArray) {
        String string2 = this.getConfigNode(string, String.class);
        for (String string3 : stringArray) {
            String[] stringArray2 = string3.split(":");
            string2 = string2.replace(stringArray2[0], stringArray2[1]);
        }
        return string2;
    }

    public String getStringNodeFixed(String string, String ... stringArray) {
        String string2 = this.getConfigNode(string, String.class);
        for (String string3 : stringArray) {
            String[] stringArray2 = string3.split("::");
            string2 = string2.replace(stringArray2[0], stringArray2[1]);
        }
        return ChatColor.translateAlternateColorCodes((char)'&', (String)string2);
    }

    public String getStringNodeWithVanillaColors(String string, String ... stringArray) {
        String string2 = this.getConfigNode(string, String.class);
        for (String string3 : stringArray) {
            String[] stringArray2 = string3.split(":");
            string2 = string2.replace(stringArray2[0], stringArray2[1]);
        }
        return ChatColor.translateAlternateColorCodes((char)'&', (String)string2);
    }

    @Override
    public String getDisplayName() {
        return this.getMinigameNameColor() + this.getStringNode("displayName", new String[0]);
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        return linkedHashMap;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        return hashMap;
    }

    @Override
    public String getGameInstructions() {
        return "none";
    }

    public double getTpsPercentage() {
        return Math.min(this.lastTps, 20) / 20 * 100;
    }

    public int getTps() {
        return this.lastTps;
    }

    public long getLastTPSUpdate() {
        return this.lastTpsUpdate;
    }

    public void sendTitleAll(String string, String string2) {
        new Titles(string, string2).send(this.player);
        for (Player player : this.getSpectators()) {
            new Titles(string, string2).send(player);
        }
        if (!string.isEmpty()) {
            this.sendChatMessageAll(string);
        }
        if (!string2.isEmpty()) {
            this.sendChatMessageAll(string2);
        }
    }

    public void sendChatMessageAll(String string) {
        this.player.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(Helper.format(ConfigurationManager.getConfigNode("mbg.header_special", String.class), "{subheader}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0])) + " " + string)));
        for (Player player : this.getSpectators()) {
            player.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(Helper.format(ConfigurationManager.getConfigNode("mbg.header_special", String.class), "{subheader}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0])) + " " + string)));
        }
    }

    public int getOnlinePlayerStat(UUID uUID, String string) {
        try {
            ResultSet resultSet = MBG.getDataBaseManager().query("SELECT * FROM `" + this.getDBName() + "` WHERE `player` = '" + uUID.toString() + "'");
            if (resultSet.next()) {
                return resultSet.getInt(string);
            }
        }
        catch (Exception exception) {
            MBG.getInstance().getLogger().warning("Error when " + this.getName() + " try to get " + uUID + " pushed stat " + string + " (If is default game, report to rodel77)");
            if (exception instanceof SQLException) {
                MBG.getInstance().getLogger().warning("Error code: " + ((SQLException)exception).getErrorCode());
            }
            exception.printStackTrace();
        }
        return -1;
    }

    public void playSoundAll(SoundHelper soundHelper, float f, float f2) {
        SoundHelper.playSound(this.player, soundHelper, f, f2);
    }

    public void incrementStat(UUID uUID, String string, int n) {
        LinkedHashMap<String, Integer> linkedHashMap = this.currentStats.get(uUID);
        if (linkedHashMap == null) {
            linkedHashMap = new LinkedHashMap();
        }
        if (linkedHashMap.containsKey(string)) {
            linkedHashMap.put(string, linkedHashMap.get(string) + n);
        } else {
            linkedHashMap.put(string, n);
        }
        this.currentStats.put(uUID, linkedHashMap);
    }

    public void pushStatsToDB() {
        for (Map.Entry<UUID, LinkedHashMap<String, Integer>> entry : this.currentStats.entrySet()) {
            LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
            linkedHashMap.put("player", entry.getKey().toString());
            for (Map.Entry<String, Integer> entry2 : entry.getValue().entrySet()) {
                linkedHashMap.put(entry2.getKey(), entry2.getValue());
            }
            MBG.getDataBaseManager().putValues(this.getDBName(), linkedHashMap, true);
        }
    }

    public void setRecord(UUID uUID, Object object) {
        LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
        linkedHashMap.put("record", object);
        MBG.getDataBaseManager().updateValues(this.getDBName(), uUID, linkedHashMap);
        String string = ConfigurationManager.getOptionalGameNode(this.getProgramName(), "recordCommand", String.class);
        if (string != null) {
            Helper.executeCommandLine(string.replaceAll("\\{player\\}", this.player.getName()), (CommandSender)Bukkit.getConsoleSender());
        }
    }

    public HashMap<String, Integer> getPlayerStats(UUID uUID) {
        return this.currentStats.get(uUID);
    }

    public void sendChatBroadcast(String string) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(Helper.format(ConfigurationManager.getConfigNode("mbg.header_special", String.class), "{subheader}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0])) + " " + string)));
        }
    }

    public void endGame(boolean bl, Player ... playerArray) {
        if (this.ended) {
            return;
        }
        this.ended = true;
        for (Block block : this.playPlayform) {
            block.getState().update();
        }
        ItemStack heldMap = this.player.getInventory().getItemInMainHand();
        if (heldMap != null && CompatiblityUtils.getMapId(heldMap) == this.view.getId()) {
            this.player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        }
        if (MBG.getInstance().getConfig().contains("minigames." + this.getName().toLowerCase() + ".finalCommand")) {
            for (Player player : playerArray) {
                if (player == null) continue;
                Helper.executeCommandLine(this.getStringNode("finalCommand", "{player}:" + player.getName()), (CommandSender)Bukkit.getConsoleSender());
            }
        }
        this.deleteHolograms();
        MBG.getInstance().mapGames.remove(this);
        if (bl) {
            Helper.useGameMetrics(this.getProgramName());
            this.pushStatsToDB();
        }
    }

    public void deleteHolograms() {
        for (Map.Entry<UUID, Hologram> entry : this.holograms.entrySet()) {
            entry.getValue().delete();
        }
    }

    public Player[] getSpectators() {
        ArrayList<Player> arrayList = new ArrayList<Player>();
        for (int i = 0; i < this.spectators.size(); ++i) {
            Player player = Bukkit.getPlayer((UUID)this.spectators.get(i));
            if (player == null) continue;
            arrayList.add(player);
        }
        return arrayList.toArray(new Player[0]);
    }

    public AssetsControl getAssetControl() {
        if (assets.containsKey(this.getName().toLowerCase())) {
            return assets.get(this.getName().toLowerCase());
        }
        return null;
    }

    public BufferedImage getAsset(int n) {
        if (assets.containsKey(this.getName().toLowerCase())) {
            return assets.get(this.getName().toLowerCase()).getAssets().get(n);
        }
        return null;
    }

    public int addAsset(File file) {
        try {
            return this.addAsset(ImageIO.read(file));
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
            return -1;
        }
    }

    public int addAsset(BufferedImage bufferedImage) {
        int n;
        AssetsControl assetsControl = this.getAssetControl();
        if (assetsControl == null) {
            assets.put(this.getName().toLowerCase(), new AssetsControl());
        } else if (assetsControl.getAssets().contains(bufferedImage)) {
            for (n = 0; n < assetsControl.getAssets().size(); ++n) {
                if (!assetsControl.getAssets().get(n).equals(bufferedImage)) continue;
                return n;
            }
        }
        assetsControl = this.getAssetControl();
        n = assetsControl.addAsset(this, bufferedImage);
        assets.put(this.getName().toLowerCase(), assetsControl);
        return n;
    }

    public <T> T getGameObjectAs(int n, Class<T> clazz) {
        return (T)this.gameObject.get(n);
    }
}

