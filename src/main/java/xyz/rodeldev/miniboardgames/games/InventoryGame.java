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
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.HumanEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitRunnable
 */
package xyz.rodeldev.miniboardgames.games;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.GameInfo;
import xyz.rodeldev.miniboardgames.games.GameType;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.messages.Titles;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.Vector2;

public abstract class InventoryGame
implements GameInfo,
MBGGame {
    public static final int BIG_GUI = 54;
    public static final int SMALL_GUI = 27;
    public UUID owner;
    public HashMap<UUID, Inventory> players = new HashMap();
    public HashMap<UUID, LinkedHashMap<String, Integer>> currentStats = new HashMap();
    public HashMap<UUID, Hologram> holograms = new HashMap();
    public int rounds = 1;
    public int completedRounds = 0;
    public int betting = -1;
    private boolean over = false;
    private List<Integer> tasks = new ArrayList<Integer>();
    private static ItemStack cover = null;

    public void initializeGC(List<Player> list) {
        Collections.shuffle(list);
        for (Player player : list) {
            Inventory inventory = Bukkit.createInventory(null, (int)this.getGUISize(), (String)(this.getMinigameNameColor() + this.getStringNode("displayName", new String[0])));
            this.players.put(player.getUniqueId(), inventory);
            player.openInventory(inventory);
            LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
            linkedHashMap.put("timesPlayed", 1);
            this.currentStats.put(player.getUniqueId(), linkedHashMap);
            if (!MBG.getInstance().useHolographicDisplays) continue;
            Location location = player.getLocation();
            Hologram hologram = HologramsAPI.createHologram((Plugin)MBG.getInstance(), (Location)new Location(location.getWorld(), location.getX(), location.getY() + 3.0, location.getZ()));
            hologram.appendTextLine(ChatColor.translateAlternateColorCodes((char)'&', (String)Helper.format(ConfigurationManager.getConfigNode("mbg.hologram", String.class), "{game}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0]))));
            this.holograms.put(player.getUniqueId(), hologram);
        }
    }

    public void playSound(UUID uUID, SoundHelper soundHelper, float f, float f2) {
        if (this.isRunning()) {
            for (HumanEntity humanEntity : Bukkit.getPlayer((UUID)uUID).getOpenInventory().getTopInventory().getViewers()) {
                if (humanEntity == null) continue;
                soundHelper.play((Player)humanEntity, f, f2);
            }
        }
    }

    public void playSoundToAll(SoundHelper soundHelper, float f, float f2) {
        if (this.isRunning()) {
            try {
                for (Map.Entry<UUID, Inventory> entry : this.players.entrySet()) {
                    ArrayList<HumanEntity> arrayList = new ArrayList<HumanEntity>();
                    arrayList.addAll(Bukkit.getPlayer((UUID)entry.getKey()).getOpenInventory().getTopInventory().getViewers());
                    for (HumanEntity humanEntity : arrayList) {
                        this.playSound(humanEntity.getUniqueId(), soundHelper, f, f2);
                    }
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    public <E> E getConfigNode(String string, Class<E> clazz) {
        return ConfigurationManager.getGameNode(this.getProgramName(), string, clazz);
    }

    public List<?> getConfigList(String string) {
        return (List)ConfigurationManager.getGameNode(this.getProgramName(), string, Object.class);
    }

    @Override
    public String getStringNode(String string, String ... stringArray) {
        String string2 = this.getConfigNode(string, String.class);
        for (String string3 : stringArray) {
            String[] stringArray2 = string3.split(":");
            string2 = string2.replace(stringArray2[0], stringArray2[1]);
        }
        return ChatColor.translateAlternateColorCodes((char)'&', (String)string2);
    }

    public String getStringNodeFixed(String string, String ... stringArray) {
        String string2 = this.getConfigNode(string, String.class);
        for (String string3 : stringArray) {
            String[] stringArray2 = string3.split("::");
            string2 = string2.replace(stringArray2[0], stringArray2[1]);
        }
        return ChatColor.translateAlternateColorCodes((char)'&', (String)string2);
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        return hashMap;
    }

    public void onGameStart() {
    }

    public void loop() {
    }

    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        inventoryClickEvent.setCancelled(true);
    }

    public void onPlayerCloseGUI(InventoryCloseEvent inventoryCloseEvent) {
        UUID uUID = inventoryCloseEvent.getPlayer().getUniqueId();
        if (inventoryCloseEvent.getInventory() != this.players.get(uUID)) {
            return;
        }
        this.endGame(false, new Player[0]);
        this.players.remove(uUID);
        this.onPlayerLeave((Player)inventoryCloseEvent.getPlayer());
        this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.playerleave", String.class), "{player}:" + ((Player)inventoryCloseEvent.getPlayer()).getDisplayName()));
    }

    public void sendChatMessageAll(String string) {
        if (this.isRunning()) {
            for (Map.Entry<UUID, Inventory> entry : this.players.entrySet()) {
                ArrayList<HumanEntity> arrayList = new ArrayList<HumanEntity>();
                arrayList.addAll(Bukkit.getPlayer((UUID)entry.getKey()).getOpenInventory().getTopInventory().getViewers());
                for (HumanEntity humanEntity : arrayList) {
                    humanEntity.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(Helper.format(ConfigurationManager.getConfigNode("mbg.header_special", String.class), "{subheader}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0])) + " " + string)));
                }
            }
        }
    }

    public void sendChatMessage(UUID uUID, String string) {
        if (this.isRunning()) {
            ArrayList<HumanEntity> arrayList = new ArrayList<HumanEntity>();
            arrayList.addAll(Bukkit.getPlayer((UUID)uUID).getOpenInventory().getTopInventory().getViewers());
            for (HumanEntity humanEntity : arrayList) {
                humanEntity.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(Helper.format(ConfigurationManager.getConfigNode("mbg.header_special", String.class), "{subheader}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0])) + " " + string)));
            }
        }
    }

    public void sendChatBroadcast(String string) {
        if (this.isRunning()) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(Helper.format(ConfigurationManager.getConfigNode("mbg.header_special", String.class), "{subheader}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0])) + " " + string)));
            }
        }
    }

    public void sendTitleAll(String string, String string2) {
        if (this.isRunning()) {
            for (Map.Entry<UUID, Inventory> entry : this.players.entrySet()) {
                ArrayList<HumanEntity> arrayList = new ArrayList<HumanEntity>();
                Player player = Bukkit.getPlayer((UUID)entry.getKey());
                if (player != null && player.getOpenInventory() != null) {
                    arrayList.addAll(player.getOpenInventory().getTopInventory().getViewers());
                }
                for (HumanEntity humanEntity : arrayList) {
                    new Titles(string, string2).send((Player)humanEntity);
                }
            }
            if (!string.isEmpty()) {
                this.sendChatMessageAll(string);
            }
            if (!string2.isEmpty()) {
                this.sendChatMessageAll(string2);
            }
        }
    }

    public void sendTitle(String string, String string2, UUID uUID) {
        if (this.isRunning()) {
            ArrayList<HumanEntity> arrayList = new ArrayList<HumanEntity>();
            arrayList.addAll(Bukkit.getPlayer((UUID)uUID).getOpenInventory().getTopInventory().getViewers());
            for (HumanEntity humanEntity : arrayList) {
                new Titles(string, string2).send((Player)humanEntity);
            }
            if (!string.isEmpty()) {
                this.sendChatMessage(uUID, string);
            }
            if (!string2.isEmpty()) {
                this.sendChatMessage(uUID, string2);
            }
        }
    }

    public void setRecord(UUID uUID, Object object) {
        LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
        linkedHashMap.put("record", object);
        MBG.getDataBaseManager().updateValues(this.getDBName(), uUID, linkedHashMap);
        String string = ConfigurationManager.getOptionalGameNode(this.getProgramName(), "recordCommand", String.class);
        if (string != null) {
            Helper.executeCommandLine(string.replaceAll("\\{player\\}", Bukkit.getPlayer((UUID)uUID).getName()), (CommandSender)Bukkit.getConsoleSender());
        }
    }

    public void endGame(boolean bl, Player ... playerArray) {
        this.endGame(bl, true, playerArray);
    }

    public void endGame(boolean bl, boolean bl2, Player ... playerArray) {
        int n;
        for (n = 0; n < this.tasks.size(); ++n) {
            Bukkit.getScheduler().cancelTask(this.tasks.get(n).intValue());
        }
        if (this.betting != -1) {
            if (playerArray.length == 0 && ConfigurationManager.getConfigNode("mbg.bet.removeMoneyBeforeWin", Boolean.class).booleanValue()) {
                for (Player player2 : this.players.keySet().stream().map(Bukkit::getPlayer).collect(Collectors.toList())) {
                    MBG.econ.depositPlayer((OfflinePlayer)player2, (double)this.betting);
                }
            } else {
                n = 0;
                if (playerArray.length != 0) {
                    n = this.players.size() * this.betting / playerArray.length;
                }
                if (!ConfigurationManager.getConfigNode("mbg.bet.removeMoneyBeforeWin", Boolean.class).booleanValue()) {
                    for (Player player3 : this.players.keySet().stream().map(Bukkit::getPlayer).collect(Collectors.toList())) {
                        MBG.econ.withdrawPlayer((OfflinePlayer)player3, (double)this.betting);
                    }
                }
                Player[] winnerArray = playerArray;
                int n2 = winnerArray.length;
                for (int player4 = 0; player4 < n2; ++player4) {
                    Player winner = winnerArray[player4];
                    MBG.econ.depositPlayer((OfflinePlayer)winner, (double)n);
                }
            }
        }
        if (bl2 && !bl) {
            this.sendTitleAll(this.getCloseMessage()[0], this.getCloseMessage()[1]);
        }
        if (ConfigurationManager.getGameNode(this.getProgramName(), "finalCommand", String.class) != null) {
            for (Player player5 : playerArray) {
                if (player5 == null) continue;
                Helper.executeCommandLine(this.getStringNode("finalCommand", "{player}:" + player5.getName()), (CommandSender)Bukkit.getConsoleSender());
            }
        }
        ++this.completedRounds;
        MBG.getInstance().games.remove(this);
        for (Map.Entry<UUID, Inventory> entry : this.players.entrySet()) {
            ArrayList<HumanEntity> arrayList = new ArrayList<HumanEntity>();
            Player p = Bukkit.getPlayer((UUID)entry.getKey());
            if (p != null && p.getOpenInventory() != null) {
                arrayList.addAll(p.getOpenInventory().getTopInventory().getViewers());
            }
            for (HumanEntity he : arrayList) {
                if (he instanceof Player) ((Player)he).closeInventory();
            }
        }
        for (Map.Entry<UUID, Hologram> holoEntry : this.holograms.entrySet()) {
            holoEntry.getValue().delete();
        }
        if (bl) {
            this.pushStatsToDB();
            Helper.useGameMetrics(this.getProgramName());
            if (this.rounds != this.completedRounds) {
                Object object;
                boolean bl3 = false;
                ArrayList arrayList = new ArrayList();
                boolean bl4 = false;
                for (UUID uUID : this.players.keySet()) {
                    Player pl = Bukkit.getPlayer((UUID)uUID);
                    if (pl != null) {
                        arrayList.add(pl);
                        continue;
                    }
                    bl3 = true;
                }
                if (bl3) {
                    java.util.Iterator<Player> iter = arrayList.iterator();
                    while (iter.hasNext()) {
                        Player player7 = iter.next();
                        player7.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(Helper.format(ConfigurationManager.getConfigNode("mbg.header_special", String.class), "{subheader}:" + this.getMinigameNameColor() + this.getStringNode("displayName", new String[0])) + " " + Helper.format(ConfigurationManager.getConfigNode("mbg.invite.logout", String.class), "{player}:1"))));
                    }
                } else {
                    object = MBG.initializeGame(this.getName(), arrayList, this.owner, -1, this.rounds);
                    if (object instanceof InventoryGame) {
                        ((InventoryGame)object).rounds = this.rounds - 1;
                        ((InventoryGame)object).sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.invite.roundsleft", String.class), "{rounds}:" + ((InventoryGame)object).rounds));
                    }
                }
            }
        }
        this.over = true;
    }

    public Inventory getClientInventory(UUID uUID) {
        return this.players.get(uUID);
    }

    public ItemStack getItem(UUID uUID, int n) {
        return this.getClientInventory(uUID).getItem(n) == null || !this.isRunning() ? new ItemStack(Material.AIR) : this.getClientInventory(uUID).getItem(n);
    }

    public ItemStack sendItem(UUID uUID, int n, Material material, int n2, int n3, String string) {
        if (this.isRunning()) {
            this.getClientInventory(uUID).setItem(n, new ItemStack(material, n3));
            ItemStack itemStack = this.getItem(uUID, n);
            if (material != Material.AIR) {
                ItemMeta itemMeta = itemStack.getItemMeta();
                if (!string.equals("")) {
                    itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes((char)'&', (String)string));
                }
                itemStack.setItemMeta(itemMeta);
            }
            return itemStack;
        }
        return new ItemStack(Material.AIR);
    }

    public ItemStack sendItem(UUID uUID, ItemStack itemStack, int n) {
        if (this.isRunning()) {
            this.getClientInventory(uUID).setItem(n, itemStack);
            return this.getItem(uUID, n);
        }
        return new ItemStack(Material.AIR);
    }

    public ItemStack createItem(Material material, int n, int n2, String string) {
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

    public void mergeItem(UUID uUID, int n, int n2, boolean bl) {
        if (this.isRunning()) {
            ItemStack itemStack = this.getClientInventory(uUID).getItem(n2);
            ItemStack itemStack2 = this.getClientInventory(uUID).getItem(n);
            this.getClientInventory(uUID).setItem(n2, itemStack2);
            if (bl) {
                this.removeItem(uUID, n);
            } else {
                this.getClientInventory(uUID).setItem(n, itemStack);
            }
        }
    }

    public ItemStack removeItem(UUID uUID, int n) {
        if (this.isRunning()) {
            ItemStack itemStack = this.getClientInventory(uUID).getItem(n);
            this.sendItem(uUID, new ItemStack(Material.AIR), n);
            return itemStack;
        }
        return new ItemStack(Material.AIR);
    }

    public void mergeItemAll(int n, int n2, boolean bl) {
        if (this.isRunning()) {
            for (Map.Entry<UUID, Inventory> entry : this.players.entrySet()) {
                this.mergeItem(entry.getKey(), n, n2, bl);
            }
        }
    }

    public void sendToAllClients(ItemStack itemStack, int n) {
        if (this.isRunning()) {
            for (Map.Entry<UUID, Inventory> entry : this.players.entrySet()) {
                this.sendItem(entry.getKey(), itemStack, n);
            }
        }
    }

    public void sendToAllClients(ItemStack itemStack, int n, Material material, int n2, int n3, String string) {
        if (this.isRunning()) {
            for (Map.Entry<UUID, Inventory> entry : this.players.entrySet()) {
                this.sendItem(entry.getKey(), n, material, n2, n3, string);
            }
        }
    }

    public ItemStack getCover() {
        if (cover == null) {
            cover = MaterialFallback.BLACK_STAINED_GLASS_PANE.createItem(0, 1, "&0");
        }
        return cover.clone();
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        return linkedHashMap;
    }

    public HashMap<String, Integer> getPlayerStats(UUID uUID) {
        return this.currentStats.get(uUID);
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

    public void getOnlinePlayerStatAsync(UUID uUID, Consumer<ResultSet> consumer) {
        MBG.getDataBaseManager().queryAsync("SELECT * FROM `" + this.getDBName() + "` WHERE `player` = '" + uUID.toString() + "'", resultSet -> {
            try {
                while (resultSet.next()) {
                    consumer.accept((ResultSet)resultSet);
                }
            }
            catch (Exception exception) {
                MBG.getInstance().getLogger().warning("Error when " + this.getName() + " try to get " + uUID + " pushed stat all (If is default game, report to rodel77)");
                if (exception instanceof SQLException) {
                    MBG.getInstance().getLogger().warning("Error code: " + ((SQLException)exception).getErrorCode());
                }
                exception.printStackTrace();
            }
            consumer.accept(null);
        });
    }

    public int getPlayerStat(UUID uUID, String string) {
        Integer n = this.getPlayerStats(uUID).get(string);
        return n == null ? -1 : n;
    }

    public void incrementStat(UUID uUID, String string, int n) {
        LinkedHashMap<String, Integer> linkedHashMap = this.currentStats.get(uUID);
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

    public int getSlot(int n, int n2) {
        return n2 * 9 + n;
    }

    public Vector2 getSlot(int n) {
        int n2 = 0;
        int n3 = n / 9;
        int n4 = 0;
        for (int i = n3 * 9; i < n3 * 9 + 9; ++i) {
            if (i == n) {
                n2 = n4;
                break;
            }
            ++n4;
        }
        return new Vector2(n2, n3);
    }

    public boolean isDebug() {
        return ConfigurationManager.getConfigNode("mbg.debugmode", Boolean.class);
    }

    public int getWidth() {
        return 8;
    }

    public int getHeight() {
        return this.getGUISize() / 8;
    }

    public int getGUISize() {
        return 54;
    }

    public double getCost() {
        return 0.0;
    }

    @Override
    public String getDisplayName() {
        return this.getMinigameNameColor() + this.getStringNode("displayName", new String[0]);
    }

    public void waitTime(Runnable runnable, long l) {
        if (this.isRunning()) {
            this.tasks.add(Bukkit.getScheduler().runTaskLater((Plugin)MBG.getInstance(), runnable, l).getTaskId());
        }
    }

    public void interval(BukkitRunnable bukkitRunnable, long l, long l2) {
        if (this.isRunning()) {
            this.tasks.add(bukkitRunnable.runTaskTimer((Plugin)MBG.getInstance(), l, l2).getTaskId());
        }
    }

    public void addTask(int n) {
        this.tasks.add(n);
    }

    public String[] getCloseMessage() {
        return new String[]{ConfigurationManager.getConfigNode("mbg.cancel.title", String.class), ConfigurationManager.getConfigNode("mbg.cancel.sub", String.class)};
    }

    @Override
    public String getGameInstructions() {
        return "none";
    }

    public void onPlayerLeave(Player player) {
    }

    public boolean slotIsClear(int n, UUID uUID) {
        return this.isRunning() ? this.getItem(uUID, n) == null || this.getItem(uUID, n).getType() == Material.AIR : false;
    }

    public void setItemWithZeroOrOne(ItemStack itemStack, int n, UUID uUID) {
        if (this.isRunning()) {
            this.sendItem(uUID, itemStack, n);
            if (this.slotIsClear(n, uUID)) {
                itemStack.setAmount(itemStack.getAmount() + 1);
                this.sendItem(uUID, itemStack, n);
            }
        }
    }

    public void setItemWithZeroOrOneAll(ItemStack itemStack, int n) {
        if (this.isRunning()) {
            for (UUID uUID : this.players.keySet()) {
                this.setItemWithZeroOrOne(itemStack, n, uUID);
            }
        }
    }

    public void fillAll(ItemStack itemStack) {
        if (this.isRunning()) {
            for (UUID uUID : this.players.keySet()) {
                this.fill(itemStack, uUID);
            }
        }
    }

    public void fill(ItemStack itemStack, UUID uUID) {
        if (this.isRunning()) {
            for (int i = 0; i < this.getGUISize(); ++i) {
                this.sendItem(uUID, itemStack, i);
            }
        }
    }

    public String getConfigurationRoot() {
        return "minigames." + this.getName().toLowerCase() + ".";
    }

    public UUID getSinglePlayer() {
        return this.players.keySet().toArray(new UUID[0])[0];
    }

    public Player getPlayerSingle() {
        return Bukkit.getPlayer((UUID)this.players.keySet().toArray(new UUID[0])[0]);
    }

    public Player getBPlayer(UUID uUID) {
        return Bukkit.getPlayer((UUID)uUID);
    }

    public boolean allowLeave() {
        return false;
    }

    public boolean isRunning() {
        return !this.over;
    }

    public void setInventoryTitle(UUID uUID, String string) {
        Player player = Bukkit.getPlayer((UUID)uUID);
        if (player != null && this.isRunning() && this.players.containsKey(uUID)) {
            Inventory inventory = this.players.get(uUID);
            Inventory inventory2 = Bukkit.createInventory((InventoryHolder)player, (int)inventory.getSize(), (String)string);
            inventory2.setContents(inventory.getContents());
            this.players.put(player.getUniqueId(), inventory2);
            player.openInventory(inventory2);
            inventory.clear();
        }
    }

    public void setInventoryTitleAll(String string) {
        if (this.isRunning()) {
            for (UUID uUID : this.players.keySet()) {
                this.setInventoryTitle(uUID, string);
            }
        }
    }

    @Override
    public GameType getType() {
        return GameType.INVENTORY;
    }
}

