/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.SplittableRandom;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.Chimeney;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.PointsSign;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.ThisIsXmas;
import xyz.rodeldev.miniboardgames.games.map.prefabs.ScreenShake;
import xyz.rodeldev.miniboardgames.utils.ImageUtils;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Gif
extends GameObject {
    double rads = 0.0;
    double speed = 2.0;
    boolean bonus = false;
    Color gifColor;
    Color change = Color.YELLOW;
    boolean firstCall = true;

    public Gif() {
        if (Math.round(Math.random() * 5.0) == 0L) {
            this.bonus = true;
        }
        Color[] colorArray = new Color[]{Color.YELLOW, Color.BLUE, Color.RED, Color.GREEN, Color.MAGENTA.darker()};
        this.gifColor = colorArray[new SplittableRandom().nextInt(colorArray.length)];
        if (this.bonus) {
            this.gifColor = colorArray[0];
        }
        this.rads = Math.toRadians(new SplittableRandom().nextDouble(360.0));
        ThisIsXmas.setupAssets();
        this.image = ThisIsXmas.assets.get(1);
        this.image = Gif.replace(this.image, -4915200, this.gifColor.getRGB());
        this.image = Gif.replace(this.image, -6029312, this.gifColor.darker().getRGB());
        if (this.bonus) {
            this.image = Gif.replace(this.image, -13789696, this.change.getRGB());
            this.image = Gif.replace(this.image, -14121472, this.change.darker().getRGB());
        }
    }

    @Override
    public void draw(MapGame mapGame) {
        if (this.firstCall) {
            this.firstCall = false;
            mapGame.incrementStat(mapGame.player.getUniqueId(), this.bonus ? "thrownBonusGifs" : "thrownGifs", 1);
        }
        if (this.bonus) {
            SoundHelper.playSound(mapGame.player, SoundHelper.BLOCK_NOTE_PLING, 1.0f, 2.0f);
        }
        ThisIsXmas thisIsXmas = (ThisIsXmas)mapGame;
        this.rads += 0.1;
        this.y = (int)((double)this.y + this.speed);
        this.speed += 0.4;
        BufferedImage bufferedImage = this.image;
        thisIsXmas.drawImage(this.x, this.y, ImageUtils.rotate((BufferedImage)bufferedImage, (double)this.rads, (int)this.x, (int)this.y).image);
        if (this.y > 128) {
            SoundHelper.playSound(mapGame.player, SoundHelper.ENTITY_LIGHTNING_IMPACT, 1.0f, 1.0f);
            mapGame.createInstance(0, 0, new ScreenShake(1000L));
            thisIsXmas.destoyHearth();
            thisIsXmas.incrementStat(thisIsXmas.player.getUniqueId(), "failedGifs", 1);
            thisIsXmas.gameObject.remove(this);
        }
        for (int i = 0; i < thisIsXmas.gameObject.size(); ++i) {
            GameObject gameObject = (GameObject)thisIsXmas.gameObject.get(i);
            if (!(gameObject instanceof Chimeney) || !this.isTouching(gameObject) || !((Chimeney)gameObject).dde) continue;
            ((Chimeney)gameObject).dde = false;
            ((Chimeney)gameObject).up = false;
            if (this.bonus) {
                thisIsXmas.createInstance(this.x, this.y, new PointsSign(thisIsXmas.getStringNode("gainPoints", "{points}:10"), Color.WHITE, Color.YELLOW, Color.YELLOW));
                thisIsXmas.points += 10;
            } else {
                thisIsXmas.createInstance(this.x, this.y, new PointsSign(thisIsXmas.getStringNode("gainPoints", "{points}:5")));
                thisIsXmas.points += 5;
            }
            if (this.bonus) {
                SoundHelper.playSound(mapGame.player, SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
            } else {
                SoundHelper.playSound(mapGame.player, SoundHelper.BLOCK_NOTE_PLING, 1.0f, 0.0f);
            }
            thisIsXmas.incrementStat(thisIsXmas.player.getUniqueId(), "kidsWithGifs", 1);
            thisIsXmas.gameObject.remove(this);
        }
    }

    public static BufferedImage replace(BufferedImage bufferedImage, int n, int n2) {
        int n3 = bufferedImage.getWidth();
        int n4 = bufferedImage.getHeight();
        BufferedImage bufferedImage2 = new BufferedImage(n3, n4, bufferedImage.getType());
        for (int i = 0; i < n3; ++i) {
            for (int j = 0; j < n4; ++j) {
                int n5 = bufferedImage.getRGB(i, j);
                if (n5 == n) {
                    bufferedImage2.setRGB(i, j, n2);
                    continue;
                }
                bufferedImage2.setRGB(i, j, n5);
            }
        }
        return bufferedImage2;
    }
}

