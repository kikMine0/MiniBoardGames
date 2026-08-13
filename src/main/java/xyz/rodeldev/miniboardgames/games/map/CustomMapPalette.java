/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

public final class CustomMapPalette {
    static final Color[] colors = new Color[]{CustomMapPalette.c(0, 0, 0), CustomMapPalette.c(0, 0, 0), CustomMapPalette.c(0, 0, 0), CustomMapPalette.c(0, 0, 0), CustomMapPalette.c(89, 125, 39), CustomMapPalette.c(109, 153, 48), CustomMapPalette.c(127, 178, 56), CustomMapPalette.c(67, 94, 29), CustomMapPalette.c(174, 164, 115), CustomMapPalette.c(213, 201, 140), CustomMapPalette.c(247, 233, 163), CustomMapPalette.c(130, 123, 86), CustomMapPalette.c(140, 140, 140), CustomMapPalette.c(171, 171, 171), CustomMapPalette.c(199, 199, 199), CustomMapPalette.c(105, 105, 105), CustomMapPalette.c(180, 0, 0), CustomMapPalette.c(220, 0, 0), CustomMapPalette.c(255, 0, 0), CustomMapPalette.c(135, 0, 0), CustomMapPalette.c(112, 112, 180), CustomMapPalette.c(138, 138, 220), CustomMapPalette.c(160, 160, 255), CustomMapPalette.c(84, 84, 135), CustomMapPalette.c(117, 117, 117), CustomMapPalette.c(144, 144, 144), CustomMapPalette.c(167, 167, 167), CustomMapPalette.c(88, 88, 88), CustomMapPalette.c(0, 87, 0), CustomMapPalette.c(0, 106, 0), CustomMapPalette.c(0, 124, 0), CustomMapPalette.c(0, 65, 0), CustomMapPalette.c(180, 180, 180), CustomMapPalette.c(220, 220, 220), CustomMapPalette.c(255, 255, 255), CustomMapPalette.c(135, 135, 135), CustomMapPalette.c(115, 118, 129), CustomMapPalette.c(141, 144, 158), CustomMapPalette.c(164, 168, 184), CustomMapPalette.c(86, 88, 97), CustomMapPalette.c(106, 76, 54), CustomMapPalette.c(130, 94, 66), CustomMapPalette.c(151, 109, 77), CustomMapPalette.c(79, 57, 40), CustomMapPalette.c(79, 79, 79), CustomMapPalette.c(96, 96, 96), CustomMapPalette.c(112, 112, 112), CustomMapPalette.c(59, 59, 59), CustomMapPalette.c(45, 45, 180), CustomMapPalette.c(55, 55, 220), CustomMapPalette.c(64, 64, 255), CustomMapPalette.c(33, 33, 135), CustomMapPalette.c(100, 84, 50), CustomMapPalette.c(123, 102, 62), CustomMapPalette.c(143, 119, 72), CustomMapPalette.c(75, 63, 38), CustomMapPalette.c(180, 177, 172), CustomMapPalette.c(220, 217, 211), CustomMapPalette.c(255, 252, 245), CustomMapPalette.c(135, 133, 129), CustomMapPalette.c(152, 89, 36), CustomMapPalette.c(186, 109, 44), CustomMapPalette.c(216, 127, 51), CustomMapPalette.c(114, 67, 27), CustomMapPalette.c(125, 53, 152), CustomMapPalette.c(153, 65, 186), CustomMapPalette.c(178, 76, 216), CustomMapPalette.c(94, 40, 114), CustomMapPalette.c(72, 108, 152), CustomMapPalette.c(88, 132, 186), CustomMapPalette.c(102, 153, 216), CustomMapPalette.c(54, 81, 114), CustomMapPalette.c(161, 161, 36), CustomMapPalette.c(197, 197, 44), CustomMapPalette.c(229, 229, 51), CustomMapPalette.c(121, 121, 27), CustomMapPalette.c(89, 144, 17), CustomMapPalette.c(109, 176, 21), CustomMapPalette.c(127, 204, 25), CustomMapPalette.c(67, 108, 13), CustomMapPalette.c(170, 89, 116), CustomMapPalette.c(208, 109, 142), CustomMapPalette.c(242, 127, 165), CustomMapPalette.c(128, 67, 87), CustomMapPalette.c(53, 53, 53), CustomMapPalette.c(65, 65, 65), CustomMapPalette.c(76, 76, 76), CustomMapPalette.c(40, 40, 40), CustomMapPalette.c(108, 108, 108), CustomMapPalette.c(132, 132, 132), CustomMapPalette.c(153, 153, 153), CustomMapPalette.c(81, 81, 81), CustomMapPalette.c(53, 89, 108), CustomMapPalette.c(65, 109, 132), CustomMapPalette.c(76, 127, 153), CustomMapPalette.c(40, 67, 81), CustomMapPalette.c(89, 44, 125), CustomMapPalette.c(109, 54, 153), CustomMapPalette.c(127, 63, 178), CustomMapPalette.c(67, 33, 94), CustomMapPalette.c(36, 53, 125), CustomMapPalette.c(44, 65, 153), CustomMapPalette.c(51, 76, 178), CustomMapPalette.c(27, 40, 94), CustomMapPalette.c(72, 53, 36), CustomMapPalette.c(88, 65, 44), CustomMapPalette.c(102, 76, 51), CustomMapPalette.c(54, 40, 27), CustomMapPalette.c(72, 89, 36), CustomMapPalette.c(88, 109, 44), CustomMapPalette.c(102, 127, 51), CustomMapPalette.c(54, 67, 27), CustomMapPalette.c(108, 36, 36), CustomMapPalette.c(132, 44, 44), CustomMapPalette.c(153, 51, 51), CustomMapPalette.c(81, 27, 27), CustomMapPalette.c(17, 17, 17), CustomMapPalette.c(21, 21, 21), CustomMapPalette.c(25, 25, 25), CustomMapPalette.c(13, 13, 13), CustomMapPalette.c(176, 168, 54), CustomMapPalette.c(215, 205, 66), CustomMapPalette.c(250, 238, 77), CustomMapPalette.c(132, 126, 40), CustomMapPalette.c(64, 154, 150), CustomMapPalette.c(79, 188, 183), CustomMapPalette.c(92, 219, 213), CustomMapPalette.c(48, 115, 112), CustomMapPalette.c(52, 90, 180), CustomMapPalette.c(63, 110, 220), CustomMapPalette.c(74, 128, 255), CustomMapPalette.c(39, 67, 135), CustomMapPalette.c(0, 153, 40), CustomMapPalette.c(0, 187, 50), CustomMapPalette.c(0, 217, 58), CustomMapPalette.c(0, 114, 30), CustomMapPalette.c(91, 60, 34), CustomMapPalette.c(111, 74, 42), CustomMapPalette.c(129, 86, 49), CustomMapPalette.c(68, 45, 25), CustomMapPalette.c(79, 1, 0), CustomMapPalette.c(96, 1, 0), CustomMapPalette.c(112, 2, 0), CustomMapPalette.c(59, 1, 0)};
    @Deprecated
    public static final byte TRANSPARENT = 0;
    @Deprecated
    public static final byte LIGHT_GREEN = 4;
    @Deprecated
    public static final byte LIGHT_BROWN = 8;
    @Deprecated
    public static final byte GRAY_1 = 12;
    @Deprecated
    public static final byte RED = 16;
    @Deprecated
    public static final byte PALE_BLUE = 20;
    @Deprecated
    public static final byte GRAY_2 = 24;
    @Deprecated
    public static final byte DARK_GREEN = 28;
    @Deprecated
    public static final byte WHITE = 32;
    @Deprecated
    public static final byte LIGHT_GRAY = 36;
    @Deprecated
    public static final byte BROWN = 40;
    @Deprecated
    public static final byte DARK_GRAY = 44;
    @Deprecated
    public static final byte BLUE = 48;
    @Deprecated
    public static final byte DARK_BROWN = 52;

    private CustomMapPalette() {
    }

    private static Color c(int n, int n2, int n3) {
        return new Color(n, n2, n3);
    }

    private static double getDistance(Color color, Color color2) {
        double d = (double)(color.getRed() + color2.getRed()) / 2.0;
        double d2 = color.getRed() - color2.getRed();
        double d3 = color.getGreen() - color2.getGreen();
        int n = color.getBlue() - color2.getBlue();
        double d4 = 2.0 + d / 256.0;
        double d5 = 4.0;
        double d6 = 2.0 + (255.0 - d) / 256.0;
        return d4 * d2 * d2 + d5 * d3 * d3 + d6 * (double)n * (double)n;
    }

    public static BufferedImage resizeImage(Image image) {
        BufferedImage bufferedImage = new BufferedImage(128, 128, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.drawImage(image, 0, 0, 128, 128, null);
        graphics2D.dispose();
        return bufferedImage;
    }

    @Deprecated
    public static byte[] imageToBytes(Image image) {
        BufferedImage bufferedImage = new BufferedImage(image.getWidth(null), image.getHeight(null), 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.drawImage(image, 0, 0, null);
        graphics2D.dispose();
        int[] nArray = new int[bufferedImage.getWidth() * bufferedImage.getHeight()];
        bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), nArray, 0, bufferedImage.getWidth());
        byte[] byArray = new byte[bufferedImage.getWidth() * bufferedImage.getHeight()];
        for (int i = 0; i < nArray.length; ++i) {
            byArray[i] = CustomMapPalette.matchColor(new Color(nArray[i], true));
        }
        return byArray;
    }

    @Deprecated
    public static byte matchColor(int n, int n2, int n3) {
        return CustomMapPalette.matchColor(new Color(n, n2, n3));
    }

    @Deprecated
    public static byte matchColor(Color color) {
        if (color.getAlpha() < 128) {
            return 0;
        }
        int n = 0;
        double d = -1.0;
        for (int i = 4; i < colors.length; ++i) {
            double d2 = CustomMapPalette.getDistance(color, colors[i]);
            if (!(d2 < d) && d != -1.0) continue;
            d = d2;
            n = i;
        }
        return (byte)(n < 128 ? n : -129 + (n - 127));
    }

    @Deprecated
    public static Color getColor(byte n) {
        if (n > -113 && n < 0 || n > 127) {
            throw new IndexOutOfBoundsException();
        }
        return colors[n >= 0 ? n : n + 256];
    }
}

