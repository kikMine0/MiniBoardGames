package xyz.rodeldev.miniboardgames.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.utils.Helper;

public enum MaterialFallback {
    CLOCK("CLOCK", "WATCH"),
    CLAY_BALL("CLAY_BALL"),
    DIAMOND("DIAMOND"),
    EMERALD("EMERALD"),
    EXPERIENCE_BOTTLE("EXPERIENCE_BOTTLE", "EXP_BOTTLE"),
    NETHER_STAR("NETHER_STAR"),
    WRITABLE_BOOK("WRITABLE_BOOK", "BOOK_AND_QUILL"),
    INK_SAC("BLACK_DYE", "INK_SAC", "INK_SACK"),
    ROSE_RED("RED_DYE", "ROSE_RED"),
    CACTUS_GREEN("GREEN_DYE", "CACTUS_GREEN"),
    COCOA_BEANS("COCOA_BEANS"),
    LAPIS_LAZULI("LAPIS_LAZULI"),
    PURPLE_DYE("PURPLE_DYE"),
    CYAN_DYE("CYAN_DYE"),
    LIGHT_GRAY_DYE("LIGHT_GRAY_DYE"),
    GRAY_DYE("GRAY_DYE"),
    PINK_DYE("PINK_DYE"),
    LIME_DYE("LIME_DYE"),
    DANDELION_YELLOW("YELLOW_DYE", "DANDELION_YELLOW"),
    LIGHT_BLUE_DYE("LIGHT_BLUE_DYE"),
    MAGENTA_DYE("MAGENTA_DYE"),
    ORANGE_DYE("ORANGE_DYE"),
    BONE_MEAL("BONE_MEAL"),
    MUSIC_DISC_CAT("MUSIC_DISC_CAT", "GREEN_RECORD"),
    OAK_BOAT("OAK_BOAT", "BOAT"),
    SKELETON_SKULL("SKELETON_SKULL"),
    WITHER_SKELETON_SKULL("WITHER_SKELETON_SKULL"),
    ZOMBIE_HEAD("ZOMBIE_HEAD"),
    PLAYER_HEAD("PLAYER_HEAD"),
    CREEPER_HEAD("CREEPER_HEAD"),
    OAK_SLAB("OAK_SLAB", "WOOD_STEP"),
    NETHER_WART("NETHER_WART", "NETHER_STALK"),
    MAP("MAP", "EMPTY_MAP"),
    FILLED_MAP("FILLED_MAP"),
    WOODEN_SWORD("WOODEN_SWORD", "WOOD_SWORD"),
    SNOWBALL("SNOWBALL", "SNOW_BALL"),
    WHITE_WOOL("WHITE_WOOL", "WOOL"),
    OAK_STAIRS("OAK_STAIRS", "WOOD_STAIRS"),
    WHITE_STAINED_GLASS_PANE("WHITE_STAINED_GLASS_PANE"),
    LIGHT_BLUE_STAINED_GLASS_PANE("LIGHT_BLUE_STAINED_GLASS_PANE"),
    YELLOW_STAINED_GLASS_PANE("YELLOW_STAINED_GLASS_PANE"),
    LIME_STAINED_GLASS_PANE("LIME_STAINED_GLASS_PANE"),
    GRAY_STAINED_GLASS_PANE("GRAY_STAINED_GLASS_PANE"),
    LIGHT_GRAY_STAINED_GLASS_PANE("LIGHT_GRAY_STAINED_GLASS_PANE"),
    BROWN_STAINED_GLASS_PANE("BROWN_STAINED_GLASS_PANE"),
    RED_STAINED_GLASS_PANE("RED_STAINED_GLASS_PANE"),
    BLACK_STAINED_GLASS_PANE("BLACK_STAINED_GLASS_PANE");

    private Material material;

    private MaterialFallback(String ... names) {
        for (String name : names) {
            this.material = Material.getMaterial(name);
            if (this.material != null) break;
        }
    }

    public ItemStack createItem(int data, int amount, String displayName) {
        return Helper.createItem(this.material, 0, amount, displayName);
    }

    public boolean compare(ItemStack itemStack) {
        return itemStack != null && itemStack.getType() == this.material;
    }

    public Material material() {
        return this.material;
    }
}
