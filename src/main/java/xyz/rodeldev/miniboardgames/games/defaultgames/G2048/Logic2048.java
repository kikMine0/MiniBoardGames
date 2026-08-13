/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.G2048;

import java.util.Arrays;
import java.util.function.Consumer;

public class Logic2048 {
    public int[][] matrix = new int[4][4];
    public int score = 0;
    public Runnable fullCallback = null;
    public Consumer<Integer> mergeCallback = null;
    public Runnable endCallback = null;

    public void init(Runnable runnable, Runnable runnable2, Consumer<Integer> consumer) {
        this.spawnRandom();
        this.fullCallback = runnable2;
        this.mergeCallback = consumer;
        this.endCallback = runnable;
    }

    public int checkValue(int n, int n2) {
        return this.matrix[n][n2];
    }

    public void setValue(int n, int n2, int n3) {
        this.matrix[n][n2] = n3;
    }

    public boolean canMove(int n, int n2) {
        return !this.isOutside(n, n2) && this.checkValue(n, n2) == 0;
    }

    public boolean isOutside(int n, int n2) {
        return n < 0 || n2 < 0 || n > 3 || n2 > 3;
    }

    public void changeTile(int n, int n2, int n3, int n4) {
        if (this.checkValue(n, n2) != 0 && this.canMove(n3, n4)) {
            this.setValue(n3, n4, this.checkValue(n, n2));
            this.setValue(n, n2, 0);
        }
    }

    public void move(Direction2048 direction2048) {
        if (this.isFull()) {
            this.fullCallback.run();
            return;
        }
        String string = Arrays.deepToString((Object[])this.matrix);
        switch (direction2048) {
            case DOWN: {
                this.shiftAllDown();
                break;
            }
            case LEFT: {
                this.shiftAllLeft();
                break;
            }
            case RIGHT: {
                this.shiftAllRight();
                break;
            }
            case UP: {
                this.shiftAllUp();
                break;
            }
        }
        if (!string.equals(Arrays.deepToString((Object[])this.matrix))) {
            this.spawnRandom();
        }
    }

    public void spawnRandom() {
        int n;
        int n2;
        while (this.checkValue(n2 = (int)Math.floor(Math.random() * 4.0), n = (int)Math.floor(Math.random() * 4.0)) != 0) {
        }
        this.setValue(n2, n, Math.random() * 100.0 < 60.0 ? 2 : 4);
    }

    public boolean isFull() {
        for (int i = 0; i < this.matrix.length; ++i) {
            for (int j = 0; j < this.matrix[i].length; ++j) {
                if (this.checkValue(i, j) != 0) continue;
                return false;
            }
        }
        return true;
    }

    public void shiftAllUp() {
        boolean bl = false;
        for (int i = 0; i < 2; ++i) {
            for (int j = 0; j < this.matrix.length; ++j) {
                for (int k = 0; k < this.matrix[j].length; ++k) {
                    if (i == 0) {
                        this.shiftTile(j, k, -1, 0);
                        continue;
                    }
                    if (!this.isSame(j, k, j - 1, k)) continue;
                    this.merge(j, k, j - 1, k);
                    bl = true;
                }
            }
        }
        if (bl) {
            this.shiftAllUp();
        }
    }

    public void shiftAllDown() {
        boolean bl = false;
        for (int i = 0; i < 2; ++i) {
            for (int j = this.matrix.length - 1; j > -1; --j) {
                for (int k = 0; k < this.matrix[j].length; ++k) {
                    if (i == 0) {
                        this.shiftTile(j, k, 1, 0);
                        continue;
                    }
                    if (!this.isSame(j, k, j + 1, k)) continue;
                    this.merge(j, k, j + 1, k);
                    bl = true;
                }
            }
        }
        if (bl) {
            this.shiftAllDown();
        }
    }

    public void shiftAllRight() {
        boolean bl = false;
        for (int i = 0; i < 2; ++i) {
            for (int j = this.matrix.length - 1; j > -1; --j) {
                for (int k = 0; k < this.matrix[j].length; ++k) {
                    if (i == 0) {
                        this.shiftTile(j, k, 0, 1);
                        continue;
                    }
                    if (!this.isSame(j, k, j, k + 1)) continue;
                    this.merge(j, k, j, k + 1);
                    bl = true;
                }
            }
        }
        if (bl) {
            this.shiftAllRight();
        }
    }

    public void shiftAllLeft() {
        boolean bl = false;
        for (int i = 0; i < 2; ++i) {
            for (int j = this.matrix.length - 1; j > -1; --j) {
                for (int k = this.matrix[j].length - 1; k > -1; --k) {
                    if (i == 0) {
                        this.shiftTile(j, k, 0, -1);
                        continue;
                    }
                    if (!this.isSame(j, k, j, k - 1)) continue;
                    this.merge(j, k, j, k - 1);
                    bl = true;
                }
            }
        }
        if (bl) {
            this.shiftAllLeft();
        }
    }

    public void merge(int n, int n2, int n3, int n4) {
        if (!this.isOutside(n, n2) && !this.isOutside(n3, n4)) {
            int n5 = this.checkValue(n, n2) + this.checkValue(n3, n4);
            this.score += n5;
            this.setValue(n3, n4, n5);
            this.setValue(n, n2, 0);
            if (n5 == 2048) {
                this.endCallback.run();
            }
            this.mergeCallback.accept(n5);
        }
    }

    public boolean isSame(int n, int n2, int n3, int n4) {
        if (!this.isOutside(n, n2) && !this.isOutside(n3, n4)) {
            int n5 = this.checkValue(n, n2);
            int n6 = this.checkValue(n3, n4);
            return n5 != 0 && n6 != 0 && n5 == n6;
        }
        return false;
    }

    public void shiftTile(int n, int n2, int n3, int n4) {
        int n5;
        int n6;
        while (!this.isOutside(n6 = n + n3, n5 = n2 + n4) && this.checkValue(n6, n5) == 0) {
            this.changeTile(n, n2, n6, n5);
            n = n6;
            n2 = n5;
        }
    }

    public static enum Direction2048 {
        UP,
        DOWN,
        RIGHT,
        LEFT;

    }
}

