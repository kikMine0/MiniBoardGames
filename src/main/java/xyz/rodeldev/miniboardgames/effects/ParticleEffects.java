package xyz.rodeldev.miniboardgames.effects;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public enum ParticleEffects {
    EXPLOSION_NORMAL("explode", 0, -1, Particle.POOF, ParticleProperty.DIRECTIONAL),
    EXPLOSION_LARGE("largeexplode", 1, -1, Particle.EXPLOSION, new ParticleProperty[0]),
    EXPLOSION_HUGE("hugeexplosion", 2, -1, Particle.EXPLOSION_EMITTER, new ParticleProperty[0]),
    FIREWORKS_SPARK("fireworksSpark", 3, -1, Particle.FIREWORK, ParticleProperty.DIRECTIONAL),
    WATER_BUBBLE("bubble", 4, -1, Particle.BUBBLE, ParticleProperty.DIRECTIONAL, ParticleProperty.REQUIRES_WATER),
    WATER_SPLASH("splash", 5, -1, Particle.SPLASH, ParticleProperty.DIRECTIONAL),
    WATER_WAKE("wake", 6, 7, Particle.FISHING, ParticleProperty.DIRECTIONAL),
    SUSPENDED("suspended", 7, -1, Particle.UNDERWATER, ParticleProperty.REQUIRES_WATER),
    SUSPENDED_DEPTH("depthSuspend", 8, -1, Particle.UNDERWATER, ParticleProperty.DIRECTIONAL),
    CRIT("crit", 9, -1, Particle.CRIT, ParticleProperty.DIRECTIONAL),
    CRIT_MAGIC("magicCrit", 10, -1, Particle.ENCHANTED_HIT, ParticleProperty.DIRECTIONAL),
    SMOKE_NORMAL("smoke", 11, -1, Particle.SMOKE, ParticleProperty.DIRECTIONAL),
    SMOKE_LARGE("largesmoke", 12, -1, Particle.LARGE_SMOKE, ParticleProperty.DIRECTIONAL),
    SPELL("spell", 13, -1, Particle.EFFECT, new ParticleProperty[0]),
    SPELL_INSTANT("instantSpell", 14, -1, Particle.INSTANT_EFFECT, new ParticleProperty[0]),
    SPELL_MOB("mobSpell", 15, -1, Particle.ENTITY_EFFECT, ParticleProperty.COLORABLE),
    SPELL_MOB_AMBIENT("mobSpellAmbient", 16, -1, Particle.ENTITY_EFFECT, ParticleProperty.COLORABLE),
    SPELL_WITCH("witchMagic", 17, -1, Particle.WITCH, new ParticleProperty[0]),
    DRIP_WATER("dripWater", 18, -1, Particle.DRIPPING_WATER, new ParticleProperty[0]),
    DRIP_LAVA("dripLava", 19, -1, Particle.DRIPPING_LAVA, new ParticleProperty[0]),
    VILLAGER_ANGRY("angryVillager", 20, -1, Particle.ANGRY_VILLAGER, new ParticleProperty[0]),
    VILLAGER_HAPPY("happyVillager", 21, -1, Particle.HAPPY_VILLAGER, ParticleProperty.DIRECTIONAL),
    TOWN_AURA("townaura", 22, -1, Particle.MYCELIUM, ParticleProperty.DIRECTIONAL),
    NOTE("note", 23, -1, Particle.NOTE, ParticleProperty.COLORABLE),
    PORTAL("portal", 24, -1, Particle.PORTAL, ParticleProperty.DIRECTIONAL),
    ENCHANTMENT_TABLE("enchantmenttable", 25, -1, Particle.ENCHANT, ParticleProperty.DIRECTIONAL),
    FLAME("flame", 26, -1, Particle.FLAME, ParticleProperty.DIRECTIONAL),
    LAVA("lava", 27, -1, Particle.LAVA, new ParticleProperty[0]),
    FOOTSTEP("footstep", 28, -1, Particle.POOF, new ParticleProperty[0]),
    CLOUD("cloud", 29, -1, Particle.CLOUD, ParticleProperty.DIRECTIONAL),
    REDSTONE("reddust", 30, -1, Particle.DUST, ParticleProperty.COLORABLE),
    SNOWBALL("snowballpoof", 31, -1, Particle.ITEM_SNOWBALL, new ParticleProperty[0]),
    SNOW_SHOVEL("snowshovel", 32, -1, Particle.POOF, ParticleProperty.DIRECTIONAL),
    SLIME("slime", 33, -1, Particle.ITEM_SLIME, new ParticleProperty[0]),
    HEART("heart", 34, -1, Particle.HEART, new ParticleProperty[0]),
    BARRIER("barrier", 35, 8, Particle.BLOCK_MARKER, new ParticleProperty[0]),
    ITEM_CRACK("iconcrack", 36, -1, Particle.ITEM, ParticleProperty.DIRECTIONAL, ParticleProperty.REQUIRES_DATA),
    BLOCK_CRACK("blockcrack", 37, -1, Particle.BLOCK, ParticleProperty.REQUIRES_DATA),
    BLOCK_DUST("blockdust", 38, 7, Particle.BLOCK, ParticleProperty.DIRECTIONAL, ParticleProperty.REQUIRES_DATA),
    WATER_DROP("droplet", 39, 8, Particle.RAIN, new ParticleProperty[0]),
    ITEM_TAKE("take", 40, 8, Particle.POOF, new ParticleProperty[0]),
    MOB_APPEARANCE("mobappearance", 41, 8, Particle.ELDER_GUARDIAN, new ParticleProperty[0]);

    private static final Map<String, ParticleEffects> NAME_MAP;
    private static final Map<Integer, ParticleEffects> ID_MAP;
    private final String name;
    private final int id;
    private final int requiredVersion;
    private final Particle bukkitParticle;
    private final List<ParticleProperty> properties;

    private ParticleEffects(String name, int id, int requiredVersion, Particle bukkitParticle, ParticleProperty... properties) {
        this.name = name;
        this.id = id;
        this.requiredVersion = requiredVersion;
        this.bukkitParticle = bukkitParticle;
        this.properties = Arrays.asList(properties);
    }

    public String getName() {
        return this.name;
    }

    public int getId() {
        return this.id;
    }

    public int getRequiredVersion() {
        return this.requiredVersion;
    }

    public Particle getBukkitParticle() {
        return this.bukkitParticle;
    }

    public boolean hasProperty(ParticleProperty property) {
        return this.properties.contains(property);
    }

    public boolean isSupported() {
        return true;
    }

    public static ParticleEffects fromName(String name) {
        for (Map.Entry<String, ParticleEffects> entry : NAME_MAP.entrySet()) {
            if (!entry.getKey().equalsIgnoreCase(name)) continue;
            return entry.getValue();
        }
        return null;
    }

    public static ParticleEffects fromId(int id) {
        for (Map.Entry<Integer, ParticleEffects> entry : ID_MAP.entrySet()) {
            if (entry.getKey() != id) continue;
            return entry.getValue();
        }
        return null;
    }

    private static boolean isWater(Location location) {
        Material material = location.getBlock().getType();
        return material == Material.WATER;
    }

    private static boolean isLongDistance(Location location, List<Player> players) {
        String worldName = location.getWorld().getName();
        for (Player player : players) {
            Location playerLoc = player.getLocation();
            if (!worldName.equals(playerLoc.getWorld().getName()) || playerLoc.distanceSquared(location) < 65536.0) continue;
            return true;
        }
        return false;
    }

    private static boolean isDataCorrect(ParticleEffects effect, ParticleData data) {
        return (effect == BLOCK_CRACK || effect == BLOCK_DUST) && data instanceof BlockData
                || effect == ITEM_CRACK && data instanceof ItemData;
    }

    private static boolean isColorCorrect(ParticleEffects effect, ParticleColor color) {
        return (effect == SPELL_MOB || effect == SPELL_MOB_AMBIENT || effect == REDSTONE) && color instanceof OrdinaryColor
                || effect == NOTE && color instanceof NoteColor;
    }

    // --- Display methods: offset-based ---

    public void display(float offsetX, float offsetY, float offsetZ, float speed, int amount, Location location, double range) {
        if (this.hasProperty(ParticleProperty.REQUIRES_DATA)) {
            throw new ParticleDataException("This particle effect requires additional data");
        }
        if (this.hasProperty(ParticleProperty.REQUIRES_WATER) && !isWater(location)) {
            throw new IllegalArgumentException("There is no water at the center location");
        }
        spawnParticle(location, amount, offsetX, offsetY, offsetZ, speed, null, range);
    }

    public void display(float offsetX, float offsetY, float offsetZ, float speed, int amount, Location location, List<Player> players) {
        if (this.hasProperty(ParticleProperty.REQUIRES_DATA)) {
            throw new ParticleDataException("This particle effect requires additional data");
        }
        if (this.hasProperty(ParticleProperty.REQUIRES_WATER) && !isWater(location)) {
            throw new IllegalArgumentException("There is no water at the center location");
        }
        spawnParticle(location, amount, offsetX, offsetY, offsetZ, speed, null, players);
    }

    public void display(float offsetX, float offsetY, float offsetZ, float speed, int amount, Location location, Player... players) {
        this.display(offsetX, offsetY, offsetZ, speed, amount, location, Arrays.asList(players));
    }

    // --- Display methods: directional (Vector) ---

    public void display(Vector direction, float speed, Location location, double range) {
        if (this.hasProperty(ParticleProperty.REQUIRES_DATA)) {
            throw new ParticleDataException("This particle effect requires additional data");
        }
        if (!this.hasProperty(ParticleProperty.DIRECTIONAL)) {
            throw new IllegalArgumentException("This particle effect is not directional");
        }
        if (this.hasProperty(ParticleProperty.REQUIRES_WATER) && !isWater(location)) {
            throw new IllegalArgumentException("There is no water at the center location");
        }
        spawnParticle(location, 0, (float) direction.getX(), (float) direction.getY(), (float) direction.getZ(), speed, null, range);
    }

    public void display(Vector direction, float speed, Location location, List<Player> players) {
        if (this.hasProperty(ParticleProperty.REQUIRES_DATA)) {
            throw new ParticleDataException("This particle effect requires additional data");
        }
        if (!this.hasProperty(ParticleProperty.DIRECTIONAL)) {
            throw new IllegalArgumentException("This particle effect is not directional");
        }
        if (this.hasProperty(ParticleProperty.REQUIRES_WATER) && !isWater(location)) {
            throw new IllegalArgumentException("There is no water at the center location");
        }
        spawnParticle(location, 0, (float) direction.getX(), (float) direction.getY(), (float) direction.getZ(), speed, null, players);
    }

    public void display(Vector direction, float speed, Location location, Player... players) {
        this.display(direction, speed, location, Arrays.asList(players));
    }

    // --- Display methods: colored ---

    public void display(ParticleColor color, Location location, double range) {
        if (!this.hasProperty(ParticleProperty.COLORABLE)) {
            throw new ParticleColorException("This particle effect is not colorable");
        }
        if (!isColorCorrect(this, color)) {
            throw new ParticleColorException("The particle color type is incorrect");
        }
        Object data = buildColorData(color);
        if (data != null) {
            spawnParticle(location, 1, 0, 0, 0, 0, data, range);
        } else if (this == NOTE && color instanceof NoteColor) {
            // For NOTE particles, use offsetX as note value with amount=0
            spawnParticle(location, 0, color.getValueX(), 0, 0, 1, null, range);
        } else {
            spawnParticle(location, 0, color.getValueX(), color.getValueY(), color.getValueZ(), 1, null, range);
        }
    }

    public void display(ParticleColor color, Location location, List<Player> players) {
        if (!this.hasProperty(ParticleProperty.COLORABLE)) {
            throw new ParticleColorException("This particle effect is not colorable");
        }
        if (!isColorCorrect(this, color)) {
            throw new ParticleColorException("The particle color type is incorrect");
        }
        Object data = buildColorData(color);
        if (data != null) {
            spawnParticle(location, 1, 0, 0, 0, 0, data, players);
        } else if (this == NOTE && color instanceof NoteColor) {
            spawnParticle(location, 0, color.getValueX(), 0, 0, 1, null, players);
        } else {
            spawnParticle(location, 0, color.getValueX(), color.getValueY(), color.getValueZ(), 1, null, players);
        }
    }

    public void display(ParticleColor color, Location location, Player... players) {
        this.display(color, location, Arrays.asList(players));
    }

    // --- Display methods: with ParticleData ---

    public void display(ParticleData particleData, float offsetX, float offsetY, float offsetZ, float speed, int amount, Location location, double range) {
        if (!this.hasProperty(ParticleProperty.REQUIRES_DATA)) {
            throw new ParticleDataException("This particle effect does not require additional data");
        }
        if (!isDataCorrect(this, particleData)) {
            throw new ParticleDataException("The particle data type is incorrect");
        }
        Object data = buildParticleData(particleData);
        spawnParticle(location, amount, offsetX, offsetY, offsetZ, speed, data, range);
    }

    public void display(ParticleData particleData, float offsetX, float offsetY, float offsetZ, float speed, int amount, Location location, List<Player> players) {
        if (!this.hasProperty(ParticleProperty.REQUIRES_DATA)) {
            throw new ParticleDataException("This particle effect does not require additional data");
        }
        if (!isDataCorrect(this, particleData)) {
            throw new ParticleDataException("The particle data type is incorrect");
        }
        Object data = buildParticleData(particleData);
        spawnParticle(location, amount, offsetX, offsetY, offsetZ, speed, data, players);
    }

    public void display(ParticleData particleData, float offsetX, float offsetY, float offsetZ, float speed, int amount, Location location, Player... players) {
        this.display(particleData, offsetX, offsetY, offsetZ, speed, amount, location, Arrays.asList(players));
    }

    public void display(ParticleData particleData, Vector direction, float speed, Location location, double range) {
        if (!this.hasProperty(ParticleProperty.REQUIRES_DATA)) {
            throw new ParticleDataException("This particle effect does not require additional data");
        }
        if (!isDataCorrect(this, particleData)) {
            throw new ParticleDataException("The particle data type is incorrect");
        }
        Object data = buildParticleData(particleData);
        spawnParticle(location, 0, (float) direction.getX(), (float) direction.getY(), (float) direction.getZ(), speed, data, range);
    }

    public void display(ParticleData particleData, Vector direction, float speed, Location location, List<Player> players) {
        if (!this.hasProperty(ParticleProperty.REQUIRES_DATA)) {
            throw new ParticleDataException("This particle effect does not require additional data");
        }
        if (!isDataCorrect(this, particleData)) {
            throw new ParticleDataException("The particle data type is incorrect");
        }
        Object data = buildParticleData(particleData);
        spawnParticle(location, 0, (float) direction.getX(), (float) direction.getY(), (float) direction.getZ(), speed, data, players);
    }

    public void display(ParticleData particleData, Vector direction, float speed, Location location, Player... players) {
        this.display(particleData, direction, speed, location, Arrays.asList(players));
    }

    // --- Internal spawn helpers ---

    private Object buildColorData(ParticleColor color) {
        if ((this == REDSTONE || this == SPELL_MOB || this == SPELL_MOB_AMBIENT) && color instanceof OrdinaryColor) {
            OrdinaryColor oc = (OrdinaryColor) color;
            Color bukkitColor = Color.fromRGB(oc.getRed(), oc.getGreen(), oc.getBlue());
            if (this.bukkitParticle == Particle.DUST) {
                return new Particle.DustOptions(bukkitColor, 1.0f);
            }
            // ENTITY_EFFECT in 1.21 accepts Color as data
            return bukkitColor;
        }
        return null;
    }

    private Object buildParticleData(ParticleData particleData) {
        if (particleData instanceof BlockData) {
            return particleData.getMaterial().createBlockData();
        } else if (particleData instanceof ItemData) {
            return new ItemStack(particleData.getMaterial());
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private <T> void spawnParticle(Location location, int amount, float offsetX, float offsetY, float offsetZ, float speed, Object data, double range) {
        World world = location.getWorld();
        if (world == null) return;
        String worldName = world.getName();
        double rangeSq = range * range;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.getWorld().getName().equals(worldName)) continue;
            if (player.getLocation().distanceSquared(location) > rangeSq) continue;
            player.spawnParticle(this.bukkitParticle, location, amount, offsetX, offsetY, offsetZ, speed, (T) data);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void spawnParticle(Location location, int amount, float offsetX, float offsetY, float offsetZ, float speed, Object data, List<Player> players) {
        if (players.isEmpty()) {
            throw new IllegalArgumentException("The player list is empty");
        }
        for (Player player : players) {
            player.spawnParticle(this.bukkitParticle, location, amount, offsetX, offsetY, offsetZ, speed, (T) data);
        }
    }

    // --- Static initializer ---

    static {
        NAME_MAP = new HashMap<String, ParticleEffects>();
        ID_MAP = new HashMap<Integer, ParticleEffects>();
        for (ParticleEffects effect : ParticleEffects.values()) {
            NAME_MAP.put(effect.name, effect);
            ID_MAP.put(effect.id, effect);
        }
    }

    // --- Inner classes ---

    public static enum ParticleProperty {
        REQUIRES_WATER,
        REQUIRES_DATA,
        DIRECTIONAL,
        COLORABLE;
    }

    public static abstract class ParticleColor {
        public abstract float getValueX();
        public abstract float getValueY();
        public abstract float getValueZ();
    }

    public static final class OrdinaryColor extends ParticleColor {
        private final int red;
        private final int green;
        private final int blue;

        public OrdinaryColor(int red, int green, int blue) {
            if (red < 0) throw new IllegalArgumentException("The red value is lower than 0");
            if (red > 255) throw new IllegalArgumentException("The red value is higher than 255");
            this.red = red;
            if (green < 0) throw new IllegalArgumentException("The green value is lower than 0");
            if (green > 255) throw new IllegalArgumentException("The green value is higher than 255");
            this.green = green;
            if (blue < 0) throw new IllegalArgumentException("The blue value is lower than 0");
            if (blue > 255) throw new IllegalArgumentException("The blue value is higher than 255");
            this.blue = blue;
        }

        public OrdinaryColor(Color color) {
            this(color.getRed(), color.getGreen(), color.getBlue());
        }

        public int getRed() { return this.red; }
        public int getGreen() { return this.green; }
        public int getBlue() { return this.blue; }

        @Override
        public float getValueX() { return (float) this.red / 255.0f; }
        @Override
        public float getValueY() { return (float) this.green / 255.0f; }
        @Override
        public float getValueZ() { return (float) this.blue / 255.0f; }
    }

    public static final class NoteColor extends ParticleColor {
        private final int note;

        public NoteColor(int note) {
            if (note < 0) throw new IllegalArgumentException("The note value is lower than 0");
            if (note > 24) throw new IllegalArgumentException("The note value is higher than 24");
            this.note = note;
        }

        @Override
        public float getValueX() { return (float) this.note / 24.0f; }
        @Override
        public float getValueY() { return 0.0f; }
        @Override
        public float getValueZ() { return 0.0f; }
    }

    public static abstract class ParticleData {
        private final Material material;
        private final byte data;

        public ParticleData(Material material, byte data) {
            this.material = material;
            this.data = data;
        }

        public Material getMaterial() { return this.material; }
        public byte getData() { return this.data; }
    }

    public static final class BlockData extends ParticleData {
        public BlockData(Material material, byte data) {
            super(material, data);
            if (!material.isBlock()) {
                throw new IllegalArgumentException("The material is not a block");
            }
        }
    }

    public static final class ItemData extends ParticleData {
        public ItemData(Material material, byte data) {
            super(material, data);
        }
    }

    // --- Exception classes ---

    private static final class ParticleVersionException extends RuntimeException {
        private static final long serialVersionUID = 3203085387160737484L;
        public ParticleVersionException(String message) { super(message); }
    }

    private static final class ParticleDataException extends RuntimeException {
        private static final long serialVersionUID = 3203085387160737484L;
        public ParticleDataException(String message) { super(message); }
    }

    private static final class ParticleColorException extends RuntimeException {
        private static final long serialVersionUID = 3203085387160737484L;
        public ParticleColorException(String message) { super(message); }
    }
}
