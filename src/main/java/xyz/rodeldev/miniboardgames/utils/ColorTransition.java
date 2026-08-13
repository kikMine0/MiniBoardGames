/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.utils;

import java.awt.Color;
import java.util.SplittableRandom;

public class ColorTransition {
    private int r;
    private int g;
    private int b;
    private int rS;
    private int gS;
    private int bS = 1;
    private SplittableRandom random = new SplittableRandom();

    public ColorTransition() {
        this.r = this.random.nextInt(255);
        this.g = this.random.nextInt(255);
        this.b = this.random.nextInt(255);
        this.rS = this.randomSide();
        this.gS = this.randomSide();
        this.bS = this.randomSide();
    }

    private int randomSide() {
        return Math.round(Math.floor(Math.random() * 2.0)) == 0L ? -1 : 1;
    }

    private int setSide(int n, int n2) {
        if (n == 0) {
            return 1;
        }
        if (n == 255) {
            return -1;
        }
        return n2;
    }

    public Color get() {
        this.rS = this.setSide(this.r, this.rS);
        this.gS = this.setSide(this.g, this.gS);
        this.bS = this.setSide(this.b, this.bS);
        this.r += this.rS;
        this.g += this.gS;
        this.b += this.bS;
        return new Color(this.r, this.g, this.b);
    }
}

