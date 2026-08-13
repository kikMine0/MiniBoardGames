/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.shaders;

import java.awt.Color;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.shaders.Shader;

public class InterpolateShader
implements Shader {
    @Override
    public Color main(int n, int n2, Color color, MapGame mapGame) {
        Color color2 = (n + n2 & 1) == 0 ? color : color.darker();
        return color2.equals(color) ? color.brighter().brighter() : color2;
    }
}

