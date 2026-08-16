/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Player
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapPalette
 *  org.bukkit.map.MapRenderer
 *  org.bukkit.map.MapView
 */
package xyz.rodeldev.miniboardgames.games.map;

import java.awt.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapPalette;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.messages.ActionBar;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class ColorModelDebugMap
extends MapRenderer {
    Location loc = null;
    static final Color[] colors = new Color[]{ColorModelDebugMap.c(0, 0, 0), ColorModelDebugMap.c(0, 0, 0), ColorModelDebugMap.c(0, 0, 0), ColorModelDebugMap.c(0, 0, 0), ColorModelDebugMap.c(89, 125, 39), ColorModelDebugMap.c(109, 153, 48), ColorModelDebugMap.c(127, 178, 56), ColorModelDebugMap.c(67, 94, 29), ColorModelDebugMap.c(174, 164, 115), ColorModelDebugMap.c(213, 201, 140), ColorModelDebugMap.c(247, 233, 163), ColorModelDebugMap.c(130, 123, 86), ColorModelDebugMap.c(140, 140, 140), ColorModelDebugMap.c(171, 171, 171), ColorModelDebugMap.c(199, 199, 199), ColorModelDebugMap.c(105, 105, 105), ColorModelDebugMap.c(180, 0, 0), ColorModelDebugMap.c(220, 0, 0), ColorModelDebugMap.c(255, 0, 0), ColorModelDebugMap.c(135, 0, 0), ColorModelDebugMap.c(112, 112, 180), ColorModelDebugMap.c(138, 138, 220), ColorModelDebugMap.c(160, 160, 255), ColorModelDebugMap.c(84, 84, 135), ColorModelDebugMap.c(117, 117, 117), ColorModelDebugMap.c(144, 144, 144), ColorModelDebugMap.c(167, 167, 167), ColorModelDebugMap.c(88, 88, 88), ColorModelDebugMap.c(0, 87, 0), ColorModelDebugMap.c(0, 106, 0), ColorModelDebugMap.c(0, 124, 0), ColorModelDebugMap.c(0, 65, 0), ColorModelDebugMap.c(180, 180, 180), ColorModelDebugMap.c(220, 220, 220), ColorModelDebugMap.c(255, 255, 255), ColorModelDebugMap.c(135, 135, 135), ColorModelDebugMap.c(115, 118, 129), ColorModelDebugMap.c(141, 144, 158), ColorModelDebugMap.c(164, 168, 184), ColorModelDebugMap.c(86, 88, 97), ColorModelDebugMap.c(106, 76, 54), ColorModelDebugMap.c(130, 94, 66), ColorModelDebugMap.c(151, 109, 77), ColorModelDebugMap.c(79, 57, 40), ColorModelDebugMap.c(79, 79, 79), ColorModelDebugMap.c(96, 96, 96), ColorModelDebugMap.c(112, 112, 112), ColorModelDebugMap.c(59, 59, 59), ColorModelDebugMap.c(45, 45, 180), ColorModelDebugMap.c(55, 55, 220), ColorModelDebugMap.c(64, 64, 255), ColorModelDebugMap.c(33, 33, 135), ColorModelDebugMap.c(100, 84, 50), ColorModelDebugMap.c(123, 102, 62), ColorModelDebugMap.c(143, 119, 72), ColorModelDebugMap.c(75, 63, 38), ColorModelDebugMap.c(180, 177, 172), ColorModelDebugMap.c(220, 217, 211), ColorModelDebugMap.c(255, 252, 245), ColorModelDebugMap.c(135, 133, 129), ColorModelDebugMap.c(152, 89, 36), ColorModelDebugMap.c(186, 109, 44), ColorModelDebugMap.c(216, 127, 51), ColorModelDebugMap.c(114, 67, 27), ColorModelDebugMap.c(125, 53, 152), ColorModelDebugMap.c(153, 65, 186), ColorModelDebugMap.c(178, 76, 216), ColorModelDebugMap.c(94, 40, 114), ColorModelDebugMap.c(72, 108, 152), ColorModelDebugMap.c(88, 132, 186), ColorModelDebugMap.c(102, 153, 216), ColorModelDebugMap.c(54, 81, 114), ColorModelDebugMap.c(161, 161, 36), ColorModelDebugMap.c(197, 197, 44), ColorModelDebugMap.c(229, 229, 51), ColorModelDebugMap.c(121, 121, 27), ColorModelDebugMap.c(89, 144, 17), ColorModelDebugMap.c(109, 176, 21), ColorModelDebugMap.c(127, 204, 25), ColorModelDebugMap.c(67, 108, 13), ColorModelDebugMap.c(170, 89, 116), ColorModelDebugMap.c(208, 109, 142), ColorModelDebugMap.c(242, 127, 165), ColorModelDebugMap.c(128, 67, 87), ColorModelDebugMap.c(53, 53, 53), ColorModelDebugMap.c(65, 65, 65), ColorModelDebugMap.c(76, 76, 76), ColorModelDebugMap.c(40, 40, 40), ColorModelDebugMap.c(108, 108, 108), ColorModelDebugMap.c(132, 132, 132), ColorModelDebugMap.c(153, 153, 153), ColorModelDebugMap.c(81, 81, 81), ColorModelDebugMap.c(53, 89, 108), ColorModelDebugMap.c(65, 109, 132), ColorModelDebugMap.c(76, 127, 153), ColorModelDebugMap.c(40, 67, 81), ColorModelDebugMap.c(89, 44, 125), ColorModelDebugMap.c(109, 54, 153), ColorModelDebugMap.c(127, 63, 178), ColorModelDebugMap.c(67, 33, 94), ColorModelDebugMap.c(36, 53, 125), ColorModelDebugMap.c(44, 65, 153), ColorModelDebugMap.c(51, 76, 178), ColorModelDebugMap.c(27, 40, 94), ColorModelDebugMap.c(72, 53, 36), ColorModelDebugMap.c(88, 65, 44), ColorModelDebugMap.c(102, 76, 51), ColorModelDebugMap.c(54, 40, 27), ColorModelDebugMap.c(72, 89, 36), ColorModelDebugMap.c(88, 109, 44), ColorModelDebugMap.c(102, 127, 51), ColorModelDebugMap.c(54, 67, 27), ColorModelDebugMap.c(108, 36, 36), ColorModelDebugMap.c(132, 44, 44), ColorModelDebugMap.c(153, 51, 51), ColorModelDebugMap.c(81, 27, 27), ColorModelDebugMap.c(17, 17, 17), ColorModelDebugMap.c(21, 21, 21), ColorModelDebugMap.c(25, 25, 25), ColorModelDebugMap.c(13, 13, 13), ColorModelDebugMap.c(176, 168, 54), ColorModelDebugMap.c(215, 205, 66), ColorModelDebugMap.c(250, 238, 77), ColorModelDebugMap.c(132, 126, 40), ColorModelDebugMap.c(64, 154, 150), ColorModelDebugMap.c(79, 188, 183), ColorModelDebugMap.c(92, 219, 213), ColorModelDebugMap.c(48, 115, 112), ColorModelDebugMap.c(52, 90, 180), ColorModelDebugMap.c(63, 110, 220), ColorModelDebugMap.c(74, 128, 255), ColorModelDebugMap.c(39, 67, 135), ColorModelDebugMap.c(0, 153, 40), ColorModelDebugMap.c(0, 187, 50), ColorModelDebugMap.c(0, 217, 58), ColorModelDebugMap.c(0, 114, 30), ColorModelDebugMap.c(91, 60, 34), ColorModelDebugMap.c(111, 74, 42), ColorModelDebugMap.c(129, 86, 49), ColorModelDebugMap.c(68, 45, 25), ColorModelDebugMap.c(79, 1, 0), ColorModelDebugMap.c(96, 1, 0), ColorModelDebugMap.c(112, 2, 0), ColorModelDebugMap.c(59, 1, 0)};

    public void render(MapView mapView, MapCanvas mapCanvas, Player player) {
        int n;
        int n2;
        if (this.loc == null) {
            this.loc = player.getLocation();
        }
        for (n2 = 0; n2 < 128; ++n2) {
            for (n = 0; n < 128; ++n) {
                mapCanvas.setPixel(n2, n, (byte)32);
            }
        }
        for (n2 = 0; n2 < colors.length; ++n2) {
            for (n = 0; n < 128; ++n) {
                mapCanvas.setPixel(n2, n, MapPalette.matchColor((Color)colors[n2]));
            }
        }
        n2 = Math.round(player.getLocation().getBlockX() - this.loc.getBlockX());
        mapCanvas.setPixel(n2, 40, (byte)0);
        mapCanvas.setPixel(n2, 42, (byte)0);
        mapCanvas.setPixel(n2, 44, (byte)0);
        mapCanvas.setPixel(n2, 46, (byte)0);
        new ActionBar(Helper.format(ConfigurationManager.getMessageNode("debug.colormodel.pixel", String.class), "{index}:" + n2)).send(player);
    }

    private static Color c(int n, int n2, int n3) {
        return new Color(n, n2, n3);
    }
}

