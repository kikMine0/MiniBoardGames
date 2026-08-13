/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.util.NumberConversions
 */
package xyz.rodeldev.miniboardgames.utils;

import org.bukkit.util.NumberConversions;

public class Vector2 {
    private int x = 0;
    private int y = 0;
    public static final Vector2 LEFT = new Vector2(-1, 0);
    public static final Vector2 RIGHT = new Vector2(1, 0);
    public static final Vector2 UP = new Vector2(0, -1);
    public static final Vector2 DOWN = new Vector2(0, 1);

    public Vector2() {
    }

    public Vector2(int n, int n2) {
        this.x = n;
        this.y = n2;
    }

    public static Vector2 createVector(int n, int n2) {
        return new Vector2(n, n2);
    }

    public Vector2 add(Vector2 vector2) {
        return Vector2.createVector(this.x + vector2.x, this.y + vector2.y);
    }

    public boolean equals(Object object) {
        if (object instanceof Vector2) {
            return ((Vector2)object).x == this.x && ((Vector2)object).y == this.y;
        }
        return super.equals(object);
    }

    public Vector2 sub(Vector2 vector2) {
        return Vector2.createVector(this.x - vector2.x, this.y - vector2.y);
    }

    public Vector2 mult(int n) {
        return Vector2.createVector(this.x * n, this.y * n);
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public void setX(int n) {
        this.x = n;
    }

    public void setY(int n) {
        this.y = n;
    }

    public void incrementX(int n) {
        this.x += n;
    }

    public void incrementY(int n) {
        this.y += n;
    }

    public double distanceSquared(Vector2 vector2) {
        return NumberConversions.square((double)(this.x - vector2.x)) + NumberConversions.square((double)(this.y - vector2.y));
    }

    public double distance(Vector2 vector2) {
        return Math.sqrt(this.distanceSquared(vector2));
    }

    public void zero() {
        this.x = 0;
        this.y = 0;
    }

    public Vector2 swap() {
        int n = this.x;
        this.x = this.y;
        this.y = n;
        return this;
    }

    public String toString() {
        return this.x + " - " + this.y;
    }
}

