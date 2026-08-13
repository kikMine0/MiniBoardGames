/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.battleship;

import java.util.ArrayList;
import java.util.List;

public class CaptainData {
    private List<Integer> used = new ArrayList<Integer>();
    private int current_ship = -1;
    public int[][] board = new int[6][8];
    public int[][] attack_board = new int[6][8];
    public Board currentBoard = Board.SELF_BOARD;

    public int[][] getCurrentBoard() {
        return this.currentBoard == Board.ATTACK_BOARD ? this.attack_board : this.board;
    }

    public boolean isInUse(int n) {
        return this.used.contains(n);
    }

    public void setInUse(int n) {
        if (!this.isInUse(n)) {
            this.used.add(n);
        }
    }

    public void setSelected(int n) {
        this.current_ship = n;
    }

    public int getSelectedShip() {
        return this.current_ship;
    }

    public boolean hasSelectedShip() {
        return this.getSelectedShip() != -1;
    }

    public int placed() {
        return this.used.size();
    }

    public static enum Board {
        SELF_BOARD,
        ATTACK_BOARD;

    }
}

