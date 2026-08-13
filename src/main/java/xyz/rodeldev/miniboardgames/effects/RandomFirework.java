/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.FireworkEffect
 *  org.bukkit.FireworkEffect$Type
 *  org.bukkit.Location
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Firework
 *  org.bukkit.inventory.meta.FireworkMeta
 */
package xyz.rodeldev.miniboardgames.effects;

import java.util.Random;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;

public class RandomFirework {
    public static void spawn(Location location) {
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
        int n5 = random.nextInt(2) + 1;
        fireworkMeta.setPower(n5);
        firework.setFireworkMeta(fireworkMeta);
    }

    public static Firework spawnAndGet(Location location) {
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
        int n5 = random.nextInt(2) + 1;
        fireworkMeta.setPower(n5);
        firework.setFireworkMeta(fireworkMeta);
        return firework;
    }
}
