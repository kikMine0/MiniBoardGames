/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.DyeColor
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.block.banner.PatternType
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.heartstone;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.games.defaultgames.heartstone.HearthStoneCard;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class HearthStoneCards {
    public List<HearthStoneCard> cards = new ArrayList<HearthStoneCard>();

    public HearthStoneCards() {
        this.cards.add(this.createCard("&6Villager", 1, 1, 1, BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.LIME, PatternType.RHOMBUS), new Pattern(DyeColor.BROWN, PatternType.STRIPE_BOTTOM), new Pattern(DyeColor.ORANGE, PatternType.STRIPE_CENTER), new Pattern(DyeColor.BLACK, PatternType.STRIPE_MIDDLE), new Pattern(DyeColor.BROWN, PatternType.BORDER), new Pattern(DyeColor.BROWN, PatternType.HALF_HORIZONTAL)), SoundHelper.ENTITY_VILLAGER_AMBIENT));
        this.cards.add(this.createCard("&9Squid", 1, 1, 1, BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.BLACK, PatternType.CURLY_BORDER), new Pattern(DyeColor.CYAN, PatternType.STRIPE_TOP), new Pattern(DyeColor.CYAN, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.CYAN, PatternType.STRIPE_CENTER), new Pattern(DyeColor.BLUE, PatternType.BORDER), new Pattern(DyeColor.BLACK, PatternType.GRADIENT_UP)), SoundHelper.ENTITY_GENERIC_SPLASH));
        this.cards.add(this.createCard("&eChicken", 0, 1, 1, BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.BLACK, PatternType.STRIPE_TOP), new Pattern(DyeColor.WHITE, PatternType.STRIPE_CENTER), new Pattern(DyeColor.RED, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.WHITE, PatternType.BORDER), new Pattern(DyeColor.YELLOW, PatternType.STRIPE_MIDDLE), new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM)), SoundHelper.ENTITY_CHICKEN_DEATH));
        this.cards.add(this.createCard("&7Snowman", 2, 1, 2, BannerBuilder.build(DyeColor.WHITE, new Pattern(Helper.getSilverDye(), PatternType.STRIPE_CENTER), new Pattern(DyeColor.WHITE, PatternType.BRICKS), new Pattern(DyeColor.ORANGE, PatternType.STRIPE_TOP), new Pattern(DyeColor.BLUE, PatternType.CURLY_BORDER), new Pattern(DyeColor.BLUE, PatternType.BORDER)), SoundHelper.ENTITY_SNOWMAN_DEATH));
        this.cards.add(this.createCard("&8Silverfish", 2, 1, 2, BannerBuilder.build(DyeColor.LIGHT_BLUE, new Pattern(DyeColor.BLACK, PatternType.MOJANG), new Pattern(DyeColor.GRAY, PatternType.FLOWER), new Pattern(DyeColor.GREEN, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.BROWN, PatternType.STRIPE_BOTTOM)), SoundHelper.ENTITY_SILVERFISH_AMBIENT));
        this.cards.add(this.createCard("&aCreeper", 3, 2, 3, BannerBuilder.build(DyeColor.LIME, new Pattern(DyeColor.BLACK, PatternType.CREEPER)), SoundHelper.ENTITY_CREEPER_PRIMED));
        this.cards.add(this.createCard("&3Charged Creeper", 5, 2, 7, BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.LIME, PatternType.GRADIENT_UP), new Pattern(DyeColor.LIME, PatternType.GRADIENT), new Pattern(DyeColor.CYAN, PatternType.SQUARE_BOTTOM_LEFT), new Pattern(DyeColor.CYAN, PatternType.SQUARE_TOP_LEFT), new Pattern(DyeColor.CYAN, PatternType.SQUARE_TOP_RIGHT), new Pattern(DyeColor.CYAN, PatternType.SQUARE_BOTTOM_RIGHT), new Pattern(DyeColor.LIGHT_BLUE, PatternType.STRIPE_LEFT), new Pattern(DyeColor.LIGHT_BLUE, PatternType.STRIPE_RIGHT), new Pattern(DyeColor.BLACK, PatternType.CREEPER), new Pattern(DyeColor.CYAN, PatternType.TRIANGLES_TOP), new Pattern(DyeColor.CYAN, PatternType.TRIANGLES_BOTTOM)), SoundHelper.ENTITY_CREEPER_PRIMED));
        this.cards.add(this.createCard("&2Zombie Villager", 4, 2, 4, BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.RED, PatternType.RHOMBUS), new Pattern(DyeColor.GREEN, PatternType.STRIPE_BOTTOM), new Pattern(DyeColor.LIME, PatternType.STRIPE_CENTER), new Pattern(DyeColor.BLACK, PatternType.STRIPE_MIDDLE), new Pattern(DyeColor.GREEN, PatternType.BORDER), new Pattern(DyeColor.GREEN, PatternType.HALF_HORIZONTAL)), SoundHelper.ENTITY_ZOMBIE_AMBIENT));
        this.cards.add(this.createCard("&7Skeleton", 4, 2, 4, BannerBuilder.build(DyeColor.BLACK, new Pattern(DyeColor.WHITE, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.BLACK, PatternType.HALF_HORIZONTAL), new Pattern(DyeColor.BLACK, PatternType.CROSS), new Pattern(DyeColor.WHITE, PatternType.SKULL), new Pattern(DyeColor.BLACK, PatternType.TRIANGLES_BOTTOM), new Pattern(DyeColor.BLACK, PatternType.BORDER)), SoundHelper.ENTITY_SKELETON_HURT));
        this.cards.add(this.createCard("&4Spider", 5, 1, 5, BannerBuilder.build(DyeColor.RED, new Pattern(DyeColor.BLACK, PatternType.FLOWER), new Pattern(DyeColor.BLACK, PatternType.BORDER), new Pattern(DyeColor.BLACK, PatternType.STRAIGHT_CROSS), new Pattern(DyeColor.BLACK, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.BLACK, PatternType.STRIPE_TOP), new Pattern(DyeColor.BLACK, PatternType.STRIPE_MIDDLE)), SoundHelper.ENTITY_SPIDER_AMBIENT));
        this.cards.add(this.createCard("&3Guardian", 5, 3, 4, BannerBuilder.build(DyeColor.CYAN, new Pattern(DyeColor.WHITE, PatternType.FLOWER), new Pattern(DyeColor.RED, PatternType.CIRCLE), new Pattern(DyeColor.BROWN, PatternType.HALF_HORIZONTAL), new Pattern(DyeColor.CYAN, PatternType.STRIPE_TOP), new Pattern(DyeColor.ORANGE, PatternType.TRIANGLES_TOP), new Pattern(DyeColor.ORANGE, PatternType.TRIANGLES_BOTTOM)), SoundHelper.ENTITY_GUARDIAN_AMBIENT_LAND));
        this.cards.add(this.createCard("&dEnderman", 6, 5, 5, BannerBuilder.build(DyeColor.MAGENTA, new Pattern(DyeColor.PURPLE, PatternType.SMALL_STRIPES), new Pattern(DyeColor.BLACK, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.BLACK, PatternType.STRIPE_TOP), new Pattern(DyeColor.BLACK, PatternType.STRAIGHT_CROSS), new Pattern(DyeColor.BLACK, PatternType.STRIPE_MIDDLE)), SoundHelper.ENTITY_ENDERMEN_SCREAM));
        this.cards.add(this.createCard("&fIron Golem", 6, 4, 7, BannerBuilder.build(DyeColor.BLACK, new Pattern(DyeColor.RED, PatternType.RHOMBUS), new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM), new Pattern(DyeColor.GRAY, PatternType.STRIPE_CENTER), new Pattern(DyeColor.WHITE, PatternType.BORDER), new Pattern(DyeColor.GRAY, PatternType.STRIPE_MIDDLE), new Pattern(DyeColor.WHITE, PatternType.HALF_HORIZONTAL)), SoundHelper.ENTITY_IRONGOLEM_DEATH));
        this.cards.add(this.createCard("&5Shulker", 5, 5, 6, BannerBuilder.build(DyeColor.BLACK, new Pattern(DyeColor.WHITE, PatternType.SKULL), new Pattern(DyeColor.PURPLE, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.PURPLE, PatternType.STRIPE_TOP), new Pattern(DyeColor.BLACK, PatternType.BORDER), new Pattern(DyeColor.BLACK, PatternType.STRIPE_BOTTOM)), SoundHelper.ENTITY_SHULKER_AMBIENT));
        this.cards.add(this.createCard("&4Lava Slime", 4, 5, 3, BannerBuilder.build(DyeColor.RED, new Pattern(DyeColor.YELLOW, PatternType.STRIPE_MIDDLE), new Pattern(DyeColor.RED, PatternType.BORDER), new Pattern(DyeColor.RED, PatternType.STRIPE_CENTER)), SoundHelper.ENTITY_MAGMACUBE_JUMP));
        this.cards.add(this.createCard("&2Slime", 4, 3, 3, BannerBuilder.build(DyeColor.LIME, new Pattern(DyeColor.BLACK, PatternType.STRIPE_MIDDLE), new Pattern(DyeColor.LIME, PatternType.STRIPE_CENTER), new Pattern(DyeColor.BLACK, PatternType.SQUARE_BOTTOM_RIGHT), new Pattern(DyeColor.LIME, PatternType.BORDER)), SoundHelper.ENTITY_SLIME_JUMP));
        this.cards.add(this.createCard("&fPa&0nd&fa", 5, 5, 4, BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.BLACK, PatternType.FLOWER), new Pattern(DyeColor.WHITE, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.BLACK, PatternType.TRIANGLES_TOP), new Pattern(DyeColor.WHITE, PatternType.STRIPE_CENTER), new Pattern(DyeColor.BLACK, PatternType.CREEPER), new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM)), SoundHelper.ENTITY_ENDERDRAGON_GROWL));
        this.cards.add(this.createCard("&6Blaze", 5, 3, 5, BannerBuilder.build(DyeColor.ORANGE, new Pattern(DyeColor.RED, PatternType.GRADIENT_UP), new Pattern(DyeColor.RED, PatternType.GRADIENT_UP), new Pattern(DyeColor.YELLOW, PatternType.CREEPER), new Pattern(DyeColor.ORANGE, PatternType.FLOWER), new Pattern(DyeColor.RED, PatternType.RHOMBUS), new Pattern(DyeColor.ORANGE, PatternType.SKULL)), SoundHelper.ENTITY_BLAZE_AMBIENT));
        this.cards.add(this.createCard("&7Ghast", 5, 1, 6, BannerBuilder.build(DyeColor.BLACK, new Pattern(DyeColor.WHITE, PatternType.STRIPE_DOWNLEFT), new Pattern(DyeColor.WHITE, PatternType.STRIPE_DOWNRIGHT), new Pattern(DyeColor.WHITE, PatternType.TRIANGLE_TOP), new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP), new Pattern(DyeColor.WHITE, PatternType.CREEPER), new Pattern(DyeColor.WHITE, PatternType.CURLY_BORDER)), SoundHelper.ENTITY_GHAST_WARN));
        this.cards.add(this.createCard("&4&l&oWither Boss", 9, 8, 9, BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.LIGHT_BLUE, PatternType.GRADIENT), new Pattern(DyeColor.BLACK, PatternType.SKULL), new Pattern(DyeColor.BLACK, PatternType.CREEPER), new Pattern(DyeColor.GREEN, PatternType.STRIPE_BOTTOM), new Pattern(DyeColor.BROWN, PatternType.TRIANGLES_BOTTOM)), SoundHelper.ENTITY_WITHER_AMBIENT));
        this.cards.add(this.createCard("&5&l&oEnder Dragon", 10, 10, 10, BannerBuilder.build(DyeColor.MAGENTA, new Pattern(DyeColor.PURPLE, PatternType.HALF_HORIZONTAL), new Pattern(DyeColor.BLACK, PatternType.BORDER), new Pattern(DyeColor.BLACK, PatternType.STRIPE_TOP), new Pattern(DyeColor.BLACK, PatternType.STRIPE_BOTTOM), new Pattern(DyeColor.BLACK, PatternType.TRIANGLE_TOP), new Pattern(DyeColor.BLACK, PatternType.STRIPE_MIDDLE)), SoundHelper.ENTITY_ENDERDRAGON_AMBIENT));
        this.cards.add(this.createCard("&8&l&oWithereper", 7, 4, 7, BannerBuilder.build(DyeColor.PURPLE, new Pattern(DyeColor.GRAY, PatternType.GRADIENT_UP), new Pattern(Helper.getSilverDye(), PatternType.TRIANGLES_BOTTOM), new Pattern(DyeColor.GRAY, PatternType.TRIANGLES_BOTTOM), new Pattern(Helper.getSilverDye(), PatternType.TRIANGLES_TOP), new Pattern(DyeColor.GRAY, PatternType.TRIANGLES_TOP), new Pattern(Helper.getSilverDye(), PatternType.CREEPER), new Pattern(DyeColor.GRAY, PatternType.CREEPER), new Pattern(Helper.getSilverDye(), PatternType.FLOWER), new Pattern(DyeColor.GRAY, PatternType.FLOWER), new Pattern(Helper.getSilverDye(), PatternType.SKULL), new Pattern(DyeColor.GRAY, PatternType.SKULL)), SoundHelper.ENTITY_WITHER_BREAK_BLOCK));
        if (Helper.getMonth() == 10) {
            this.cards.add(this.createCard("&5Thanks Giving Turkey", 1, 0, 1, BannerBuilder.build(DyeColor.BROWN, new Pattern(DyeColor.RED, PatternType.TRIANGLE_TOP), new Pattern(DyeColor.WHITE, PatternType.CREEPER), new Pattern(DyeColor.BLACK, PatternType.FLOWER), new Pattern(DyeColor.BROWN, PatternType.CROSS), new Pattern(DyeColor.BROWN, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.LIGHT_BLUE, PatternType.TRIANGLE_BOTTOM), new Pattern(DyeColor.ORANGE, PatternType.RHOMBUS), new Pattern(DyeColor.BLACK, PatternType.CIRCLE)), SoundHelper.ENTITY_CHICKEN_DEATH));
        }
    }

    public HearthStoneCard createCard(final String string, final int n, final int n2, final int n3, final ItemStack itemStack, final SoundHelper soundHelper) {
        return new HearthStoneCard(){

            @Override
            public String getName() {
                return string;
            }

            @Override
            public int getMana() {
                return n;
            }

            @Override
            public int getHeal() {
                return n2;
            }

            @Override
            public int getDamage() {
                return n3;
            }

            @Override
            public ItemStack getCard() {
                return itemStack;
            }

            @Override
            public SoundHelper getSound() {
                return soundHelper;
            }

            @Override
            public String dbName() {
                return HearthStoneCards.getDBName(this.getName());
            }
        };
    }

    public static String getDBName(String string) {
        return ChatColor.stripColor((String)ChatColor.translateAlternateColorCodes((char)'&', (String)string)).replace(" ", "") + "Placed";
    }
}

