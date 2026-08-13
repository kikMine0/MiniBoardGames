/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.utils;

import java.awt.AWTError;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import xyz.rodeldev.miniboardgames.utils.Vector2;

public class ImageUtils {
    public static BufferedImage flip(BufferedImage bufferedImage) {
        AffineTransform affineTransform = AffineTransform.getScaleInstance(-1.0, 1.0);
        affineTransform.translate(-bufferedImage.getWidth(), 0.0);
        AffineTransformOp affineTransformOp = new AffineTransformOp(affineTransform, 1);
        return affineTransformOp.filter(bufferedImage, null);
    }

    public static ImageWithVector rotate(BufferedImage bufferedImage, double d, int n, int n2) {
        double d2 = bufferedImage.getWidth() / 2;
        double d3 = bufferedImage.getHeight() / 2;
        double d4 = Math.abs(bufferedImage.getWidth() - bufferedImage.getHeight());
        double d5 = d;
        double d6 = Math.abs(Math.cos(d5));
        double d7 = Math.abs(Math.sin(d5));
        double d8 = d6;
        double d9 = d7;
        if (bufferedImage.getWidth() < bufferedImage.getHeight()) {
            d8 = d7;
            d9 = d6;
        }
        int n3 = n - (int)d2 - (int)(d8 * d4);
        int n4 = n2 - (int)d3 - (int)(d9 * d4);
        AffineTransform affineTransform = new AffineTransform();
        affineTransform.translate(d8 * d4, d9 * d4);
        affineTransform.rotate(d5, d2, d3);
        AffineTransformOp affineTransformOp = new AffineTransformOp(affineTransform, 1);
        return new ImageWithVector(affineTransformOp.filter(bufferedImage, null), Vector2.createVector(n3, n4));
    }

    public static BufferedImage resize(BufferedImage bufferedImage, int n, int n2) {
        try {
            Image image = bufferedImage.getScaledInstance(n, n2, 4);
            BufferedImage bufferedImage2 = new BufferedImage(n, n2, 2);
            Graphics2D graphics2D = bufferedImage2.createGraphics();
            graphics2D.drawImage(image, 0, 0, null);
            graphics2D.dispose();
            return bufferedImage2;
        }
        catch (AWTError aWTError) {
            return bufferedImage;
        }
    }

    public static int[][] getImagePixels(BufferedImage bufferedImage) {
        byte[] byArray = ((DataBufferByte)bufferedImage.getRaster().getDataBuffer()).getData();
        int n = bufferedImage.getWidth();
        int n2 = bufferedImage.getHeight();
        boolean bl = bufferedImage.getAlphaRaster() != null;
        int[][] nArray = new int[n2][n];
        if (bl) {
            int n3 = 4;
            int n4 = 0;
            int n5 = 0;
            for (int i = 0; i < byArray.length; i += 4) {
                int n6 = 0;
                n6 += (byArray[i] & 0xFF) << 24;
                n6 += byArray[i + 1] & 0xFF;
                n6 += (byArray[i + 2] & 0xFF) << 8;
                nArray[n4][n5] = n6 += (byArray[i + 3] & 0xFF) << 16;
                if (++n5 != n) continue;
                n5 = 0;
                ++n4;
            }
        } else {
            int n7 = 3;
            int n8 = 0;
            int n9 = 0;
            for (int i = 0; i < byArray.length; i += 3) {
                int n10 = 0;
                n10 -= 0x1000000;
                n10 += byArray[i] & 0xFF;
                n10 += (byArray[i + 1] & 0xFF) << 8;
                nArray[n8][n9] = n10 += (byArray[i + 2] & 0xFF) << 16;
                if (++n9 != n) continue;
                n9 = 0;
                ++n8;
            }
        }
        return nArray;
    }

    public static class ImageWithVector {
        public BufferedImage image;
        public Vector2 vector2;

        public ImageWithVector(BufferedImage bufferedImage, Vector2 vector2) {
            this.image = bufferedImage;
            this.vector2 = vector2;
        }
    }
}

