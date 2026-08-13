/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.sudoku;

public class SudokuSolver {
    public int[][] mBoard;
    private int mBoardSize;
    private int mBoxSize;
    private boolean[][] mRowSubset;
    private boolean[][] mColSubset;
    private boolean[][] mBoxSubset;

    public SudokuSolver(int[][] nArray) {
        this.mBoard = nArray;
        this.mBoardSize = this.mBoard.length;
        this.mBoxSize = (int)Math.sqrt(this.mBoardSize);
    }

    public void initSubsets() {
        this.mRowSubset = new boolean[this.mBoardSize][this.mBoardSize];
        this.mColSubset = new boolean[this.mBoardSize][this.mBoardSize];
        this.mBoxSubset = new boolean[this.mBoardSize][this.mBoardSize];
        for (int i = 0; i < this.mBoard.length; ++i) {
            for (int j = 0; j < this.mBoard.length; ++j) {
                int n = this.mBoard[i][j];
                if (n == 0) continue;
                this.setSubsetValue(i, j, n, true);
            }
        }
    }

    private void setSubsetValue(int n, int n2, int n3, boolean bl) {
        this.mRowSubset[n][n3 - 1] = bl;
        this.mColSubset[n2][n3 - 1] = bl;
        this.mBoxSubset[this.computeBoxNo((int)n, (int)n2)][n3 - 1] = bl;
    }

    public boolean solve() {
        return this.solve(0, 0);
    }

    public boolean solve(int n, int n2) {
        if (n == this.mBoardSize) {
            n = 0;
            if (++n2 == this.mBoardSize) {
                return true;
            }
        }
        if (this.mBoard[n][n2] != 0) {
            return this.solve(n + 1, n2);
        }
        for (int i = 1; i <= this.mBoardSize; ++i) {
            if (!this.isValid(n, n2, i)) continue;
            this.mBoard[n][n2] = i;
            this.setSubsetValue(n, n2, i, true);
            if (this.solve(n + 1, n2)) {
                return true;
            }
            this.setSubsetValue(n, n2, i, false);
        }
        this.mBoard[n][n2] = 0;
        return false;
    }

    private boolean isValid(int n, int n2, int n3) {
        boolean bl = this.mRowSubset[n][--n3] || this.mColSubset[n2][n3] || this.mBoxSubset[this.computeBoxNo(n, n2)][n3];
        return !bl;
    }

    private int computeBoxNo(int n, int n2) {
        int n3 = n / this.mBoxSize;
        int n4 = n2 / this.mBoxSize;
        return n3 * this.mBoxSize + n4;
    }
}

