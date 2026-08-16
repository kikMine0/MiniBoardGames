/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Color
 *  org.bukkit.DyeColor
 *  org.bukkit.FireworkEffect
 *  org.bukkit.FireworkEffect$Type
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.command.CommandSender
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Firework
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.BannerMeta
 *  org.bukkit.inventory.meta.FireworkMeta
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.inventory.meta.SkullMeta
 *  org.bukkit.map.MapRenderer
 *  org.bukkit.map.MapView
 *  org.bukkit.plugin.Plugin
 *  org.json.simple.JSONArray
 *  org.json.simple.JSONObject
 *  org.json.simple.parser.JSONParser
 */
package xyz.rodeldev.miniboardgames.utils;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.plugin.Plugin;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.api.PokerDeck;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class Helper {
    public static final PokerDeck publicDeck = new PokerDeck().fill();
    public static final SplittableRandom random = new SplittableRandom();
    // JsonParser is used statically via JsonParser.parseString()
    private static int mc_release = -1;

    public static double map(double d, double d2, double d3, double d4, double d5) {
        return (d - d2) / (d3 - d2) * (d5 - d4) + d4;
    }

    public static float map(float f, float f2, float f3, float f4, float f5) {
        return (f - f2) / (f3 - f2) * (f5 - f4) + f4;
    }

    public static int getMCRelease() {
        if (mc_release == -1) {
            String[] stringArray = Bukkit.getBukkitVersion().split("\\.");
            String string = "";
            for (char c : stringArray[1].toCharArray()) {
                if (!Character.isDigit(c)) break;
                string = string + c;
            }
            mc_release = Integer.parseInt(string);
        }
        return mc_release;
    }

    public static int sign(double d) {
        if (d == 0.0) {
            return 0;
        }
        return d > 0.0 ? 1 : -1;
    }

    public static Material getMaterialFallback2(String ... stringArray) {
        for (String string : stringArray) {
            Material material = Material.getMaterial((String)string);
            if (material == null) continue;
            return material;
        }
        return Material.AIR;
    }

    public static DyeColor getSilverDye() {
        return DyeColor.LIGHT_GRAY;
    }

    public static ItemStack headizer(String string, ItemStack itemStack) {
        SkullMeta skullMeta = (SkullMeta)itemStack.getItemMeta();
        skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(string));
        itemStack.setItemMeta((ItemMeta)skullMeta);
        return itemStack;
    }

    public static ItemStack headizer(UUID uUID, ItemStack itemStack) {
        return Helper.headizer(Bukkit.getOfflinePlayer((UUID)uUID).getName(), itemStack);
    }

    public static String unheadizer(ItemStack itemStack) {
        if (itemStack.getType().equals((Object)MaterialFallback.PLAYER_HEAD.material())) {
            SkullMeta skullMeta = (SkullMeta)itemStack.getItemMeta();
            return skullMeta.getOwningPlayer() != null ? skullMeta.getOwningPlayer().getName() : null;
        }
        return null;
    }

    public static ItemStack glowItem(boolean bl, ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (bl) {
            itemMeta.addEnchant(Enchantment.UNBREAKING, 1, false);
        } else {
            itemMeta.removeEnchant(Enchantment.UNBREAKING);
        }
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public static List<String> colorizeString(List<String> list) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string : list) {
            String[] stringArray;
            for (String string2 : stringArray = string.split("\n")) {
                arrayList.add(ChatColor.translateAlternateColorCodes((char)'&', (String)string2));
            }
        }
        return arrayList;
    }

    public static ItemStack setItemName(ItemStack itemStack, String string) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes((char)'&', (String)string));
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public static ItemStack setItemLore(ItemStack itemStack, String ... stringArray) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setLore(Helper.colorizeString(Arrays.asList(stringArray)));
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public static ItemStack addItemLore(ItemStack itemStack, String ... stringArray) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        ArrayList<String> arrayList = new ArrayList<String>(itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<String>());
        arrayList.addAll(Helper.colorizeString(Arrays.asList(stringArray)));
        itemMeta.setLore(arrayList);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public static void commandExecutor(String string, String string2) {
        String[] stringArray;
        for (String string3 : stringArray = string.split(";")) {
            Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)string3.replace("{player}", string2));
        }
    }

    public static String getChatColorFromDye(DyeColor dyeColor) {
        if (dyeColor.toString().equals("SILVER") || dyeColor.toString().equals("LIGHT_GRAY")) {
            return "7";
        }
        switch (dyeColor) {
            case WHITE: {
                return "f";
            }
            case ORANGE: {
                return "6";
            }
            case MAGENTA: {
                return "5";
            }
            case LIGHT_BLUE: {
                return "9";
            }
            case YELLOW: {
                return "e";
            }
            case LIME: {
                return "a";
            }
            case PINK: {
                return "d";
            }
            case GRAY: {
                return "8";
            }
            case CYAN: {
                return "3";
            }
            case PURPLE: {
                return "5";
            }
            case BLUE: {
                return "1";
            }
            case BROWN: {
                return "6";
            }
            case GREEN: {
                return "2";
            }
            case RED: {
                return "c";
            }
            case BLACK: {
                return "0";
            }
        }
        return "f";
    }

    public static String upperCaser(String string) {
        return string.substring(0, 1).toUpperCase() + string.substring(1).toLowerCase();
    }

    public static String getDebugBanner(ItemStack itemStack) {
        if (itemStack.getType().name().contains("BANNER")) {
            BannerMeta bannerMeta = (BannerMeta)itemStack.getItemMeta();
            String baseColor = itemStack.getType().name().replace("_BANNER", "").replace("_WALL", "");
            String string = "BannerBuilder.build(DyeColor." + baseColor;
            for (org.bukkit.block.banner.Pattern pattern : bannerMeta.getPatterns()) {
                string = string + ", new Pattern(DyeColor." + pattern.getColor() + ", PatternType." + pattern.getPattern() + ")";
            }
            string = string.replace("null", "WHITE");
            string = string + ");";
            StringSelection stringSelection = new StringSelection(string);
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(stringSelection, stringSelection);
            return string;
        }
        return ConfigurationManager.getMessageNode("debug.banner.invalid", String.class);
    }

    public static String arrayStringer(List<?> list) {
        if (!list.isEmpty()) {
            String string = "";
            for (Object obj : list) {
                string = string + obj.toString() + ", ";
            }
            return string.substring(0, string.length() - 2);
        }
        return "";
    }

    public static ItemStack createItem(Material material, int n, int n2, String string) {
        ItemStack itemStack = new ItemStack(material, Math.max(1, n2));
        if (material != Material.AIR) {
            ItemMeta itemMeta = itemStack.getItemMeta();
            if (!string.equals("")) {
                itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes((char)'&', (String)string));
            }
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    public static List<String> smartTabCompleter(List<String> list, String string) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string2 : list) {
            if (!string2.toLowerCase().startsWith(string.toLowerCase())) continue;
            arrayList.add(string2);
        }
        return arrayList;
    }

    public static String getPlayerFromGame(MBGGame mBGGame) {
        return mBGGame.getMaxPlayers() == mBGGame.getMinPlayers() ? String.valueOf(mBGGame.getMinPlayers()) : mBGGame.getMinPlayers() + "-" + mBGGame.getMaxPlayers();
    }

    public static void spawnFirework(final Location location, int n) {
        for (int i = 0; i < n; ++i) {
            Bukkit.getServer().getScheduler().runTaskLater((Plugin)MBG.getInstance(), new Runnable(){

                @Override
                public void run() {
                    Helper.spawnFirework(location);
                }
            }, (long)(5 * i));
        }
    }

    public static Firework spawnFirework(Location location) {
        if (ConfigurationManager.getConfigNode("mbg.fireworks", Boolean.class).booleanValue()) {
            Firework firework = (Firework)location.getWorld().spawnEntity(location, EntityType.FIREWORK_ROCKET);
            FireworkMeta fireworkMeta = firework.getFireworkMeta();
            Random random = new Random();
            int n = random.nextInt(5) + 1;
            FireworkEffect.Type type = FireworkEffect.Type.BALL;
            if (n == 1) {
                type = FireworkEffect.Type.BALL;
            }
            if (n == 2) {
                type = FireworkEffect.Type.BALL_LARGE;
            }
            if (n == 3) {
                type = FireworkEffect.Type.BURST;
            }
            if (n == 4) {
                type = FireworkEffect.Type.CREEPER;
            }
            if (n == 5) {
                type = FireworkEffect.Type.STAR;
            }
            int n2 = random.nextInt(256);
            int n3 = random.nextInt(256);
            int n4 = random.nextInt(256);
            Color color = Color.fromRGB((int)n2, (int)n4, (int)n3);
            n2 = random.nextInt(256);
            n3 = random.nextInt(256);
            n4 = random.nextInt(256);
            Color color2 = Color.fromRGB((int)n2, (int)n4, (int)n3);
            FireworkEffect fireworkEffect = FireworkEffect.builder().flicker(random.nextBoolean()).withColor(color).withFade(color2).with(type).trail(random.nextBoolean()).build();
            fireworkMeta.addEffect(fireworkEffect);
            fireworkMeta.setPower(0);
            firework.setFireworkMeta(fireworkMeta);
            return firework;
        }
        return null;
    }

    public static boolean isNumeric(String string) {
        if (string.contains("-")) {
            return false;
        }
        for (char c : string.toCharArray()) {
            if (Character.isDigit(c)) continue;
            return false;
        }
        return true;
    }

    public static void executeCommandLine(String string, CommandSender commandSender) {
        if (!string.isEmpty()) {
            String[] stringArray;
            for (String string2 : stringArray = string.split(";")) {
                Bukkit.dispatchCommand((CommandSender)commandSender, (String)string2);
            }
        }
    }

    public static String stringBetterer(String string) {
        String string2 = "";
        for (char c : string.toCharArray()) {
            string2 = Character.isUpperCase(c) ? string2 + " " + c : string2 + c;
        }
        if (string2.startsWith(" ")) {
            return string2.substring(1);
        }
        return string2;
    }

    public static String enumStringer(String string) {
        String string2 = "";
        for (String string3 : string.split("_")) {
            string2 = string2 + string3.charAt(0) + string3.substring(1, string3.length()).toLowerCase() + " ";
        }
        return string2.substring(0, string2.length() - 1);
    }

    public static MBGGame findGameFromDisplay(String string) {
        for (Map.Entry<String, MBGGame> entry : MBG.getInstance().getAllGamesHM().entrySet()) {
            String string2 = ConfigurationManager.getGameNode(entry.getValue().getProgramName(), "displayName", String.class);
            String string3 = ChatColor.stripColor((String)ChatColor.translateAlternateColorCodes((char)'&', (String)string2));
            if (!string3.equalsIgnoreCase(string)) continue;
            return entry.getValue();
        }
        return null;
    }

    public static MBGGame getGameFromProgramName(String string) {
        List list = MBG.getInstance().getAllGamesHM().values().stream().filter(mBGGame -> mBGGame.getProgramName().equalsIgnoreCase(string)).collect(Collectors.toList());
        return list.isEmpty() ? null : (MBGGame)list.get(0);
    }

    public static String getCacheName(UUID uUID) {
        try {
            JSONParser jSONParser = new JSONParser();
            Object object = jSONParser.parse((Reader)new FileReader(new File("").getAbsolutePath() + File.separator + "usercache.json"));
            JSONArray jSONArray = (JSONArray)object;
            for (Object obj : jSONArray) {
                JSONObject jSONObject = (JSONObject) obj;
                if (!jSONObject.get((Object)"uuid").equals(uUID.toString())) continue;
                return jSONObject.get((Object)"name").toString();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        return "";
    }

    public static <E, T> Map.Entry<T, E> containsIgnoreCase(HashMap<T, E> hashMap, boolean bl, String string) {
        for (Map.Entry<T, E> entry : hashMap.entrySet()) {
            if (!(bl ? entry.getValue().toString().equalsIgnoreCase(string) : entry.getKey().toString().equalsIgnoreCase(string))) continue;
            return entry;
        }
        return null;
    }

    public static ItemStack addLore(ItemStack itemStack, String ... stringArray) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        ArrayList<String> arrayList = new ArrayList<String>();
        if (itemStack.hasItemMeta() && itemStack.getItemMeta().hasLore()) {
            arrayList.addAll(itemMeta.getLore());
        }
        for (String string : stringArray) {
            arrayList.add(ChatColor.translateAlternateColorCodes((char)'&', (String)string));
        }
        itemMeta.setLore(arrayList);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public static int getMonth() {
        return Calendar.getInstance().get(2);
    }

    public static <K, V> Map.Entry<K, V> entryBuilder(final K k, final V v) {
        return new Map.Entry<K, V>(){
            K k;
            V v;
            {
                this.k = k;
                this.v = v;
            }

            @Override
            public K getKey() {
                return this.k;
            }

            @Override
            public V getValue() {
                return this.v;
            }

            @Override
            public V setValue(V v2) {
                this.v = v2;
                return null;
            }
        };
    }

    public static ItemStack zeroOrOne(Inventory inventory, int n, ItemStack itemStack) {
        inventory.setItem(n, itemStack);
        if (inventory.getItem(n) == null || inventory.getItem(n).getType() == Material.AIR) {
            ItemStack itemStack2 = itemStack;
            itemStack2.setAmount(itemStack2.getAmount() + 1);
            inventory.setItem(n, itemStack2);
        }
        return inventory.getItem(n);
    }

    public static ItemStack createMap(Player player, MapRenderer ... mapRendererArray) {
        MapView mapView = Bukkit.createMap((World)player.getWorld());
        for (MapRenderer mapRenderer : mapView.getRenderers()) {
            mapView.removeRenderer(mapRenderer);
        }
        for (MapRenderer mapRenderer : mapRendererArray) {
            mapView.addRenderer(mapRenderer);
        }
        ItemStack mapItem = new ItemStack(Material.FILLED_MAP, 1);
        MapMeta mapMeta = (MapMeta) mapItem.getItemMeta();
        mapMeta.setMapView(mapView);
        mapItem.setItemMeta(mapMeta);
        return mapItem;
    }

    public static int booleanInteger(boolean bl) {
        return bl ? 1 : 0;
    }

    public static int randomRange(int n, int n2) {
        return (int)(Math.floor(Math.random() * (double)(n2 - n + 1)) + (double)n);
    }

    public static String smalizer(String string, int n) {
        if (n < string.length()) {
            return string.substring(0, n - 3) + "...";
        }
        return string;
    }

    public static String unlargeString(String string, int n) {
        if (string.length() > n) {
            string = string.substring(0, n - 5) + "...";
        }
        return string;
    }

    public static <T> T containsUnique(List<T> list) {
        HashSet<T> hashSet = new HashSet<T>();
        for (T t : list) {
            if (hashSet.add(t)) continue;
            return t;
        }
        return null;
    }

    public static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    public static float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }

    public static int movingClamp(int n, int n2, int n3) {
        if (n > n3) {
            return n2;
        }
        if (n < n2) {
            return n3;
        }
        return n;
    }

    public static String format(String string, String ... stringArray) {
        String string2 = string;
        for (String string3 : stringArray) {
            String[] stringArray2 = string3.split(":");
            string2 = string2.replace(stringArray2[0], stringArray2[1]);
        }
        return string2;
    }

    public static String doubleFormat(String string, String ... stringArray) {
        String string2 = string;
        for (String string3 : stringArray) {
            String[] stringArray2 = string3.split("::");
            string2 = string2.replace(stringArray2[0], stringArray2[1]);
        }
        return string2;
    }

    public static void useGameMetrics(String string) {
        // Global Stats API removed
    }

    public static float lerp(float f, float f2, float f3) {
        return f + (f2 - f) * f3;
    }

    public static Location getFixedLocation(Location location, Player player) {
        return new Location(location.getWorld(), location.getX(), location.getY(), location.getZ(), player.getLocation().getYaw(), player.getLocation().getPitch());
    }

    public static boolean checkGamePermission(Player player, MBGGame mBGGame) {
        if (ConfigurationManager.getConfigNode("mbg.advancedpermission", Boolean.class).booleanValue() && !player.hasPermission("mbg.game." + mBGGame.getProgramName())) {
            Messenger.sendMessage((CommandSender)player, ConfigurationManager.getConfigNode("mbg.nopermission_game", String.class));
            return false;
        }
        return true;
    }
}

