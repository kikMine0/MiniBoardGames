/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.sudoku;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.sudoku.SudokuSolver;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class SudokuLogic {
    List<Integer> numbers = new ArrayList<Integer>(9);
    public int[][] matrix = new int[9][9];
    public int[][] available = new int[9][9];

    public SudokuLogic(int n) {
        int n2;
        for (n2 = 1; n2 <= 9; ++n2) {
            this.numbers.add(n2);
        }
        for (n2 = 0; n2 < 9; n2 += 3) {
            this.fillBox(n2, n2);
        }
        SudokuSolver sudokuSolver = new SudokuSolver(this.matrix);
        sudokuSolver.initSubsets();
        sudokuSolver.solve();
        for (int i = 0; i < 81 - n; ++i) {
            int n3;
            int n4;
            while (this.matrix[n4 = Helper.random.nextInt(9)][n3 = Helper.random.nextInt(9)] == 0) {
            }
            this.matrix[n4][n3] = 0;
        }
    }

    public void fillBox(int n, int n2) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(9);
        arrayList.addAll(this.numbers);
        for (int i = 0; i <= 1; ++i) {
            for (int j = 0; j < 3; ++j) {
                for (int k = 0; k < 3; ++k) {
                    if ((j + k & 1) != i) continue;
                    int n3 = 0;
                    if (i == 0) {
                        n3 = (Integer)arrayList.remove(Helper.random.nextInt(arrayList.size()));
                    } else {
                        Iterator iterator = arrayList.iterator();
                        while (iterator.hasNext()) {
                            int n4;
                            int n5 = (Integer)iterator.next();
                            boolean bl = true;
                            for (n4 = 0; n4 < 3; ++n4) {
                                if (this.matrix[n + n4][n2 + k] != n5) continue;
                                bl = false;
                            }
                            for (n4 = 0; n4 < 3; ++n4) {
                                if (this.matrix[n + j][n2 + n4] != n5) continue;
                                bl = false;
                            }
                            if (!bl) continue;
                            arrayList.remove((Object)n5);
                            n3 = n5;
                            break;
                        }
                    }
                    this.matrix[n + j][n2 + k] = n3;
                }
            }
        }
    }

    public int[][] getErrorMatrix(int n, int n2) {
        int n3;
        int[][] nArray = new int[9][9];
        int n4 = this.matrix[n][n2];
        boolean bl = false;
        int n5 = n / 3;
        int n6 = n2 / 3;
        for (n3 = n5 * 3; n3 < n5 * 3 + 3; ++n3) {
            for (int i = n6 * 3; i < n6 * 3 + 3; ++i) {
                if ((n3 != n || i != n2) && this.matrix[n3][i] == n4 && this.matrix[n3][i] != 0) {
                    bl = true;
                }
                nArray[n3][i] = 1;
            }
        }
        if (bl) {
            return nArray;
        }
        nArray = new int[9][9];
        for (n3 = 0; n3 < this.matrix.length; ++n3) {
            if (n3 != n && this.matrix[n3][n2] == n4 && this.matrix[n3][n2] != 0) {
                bl = true;
            }
            nArray[n3][n2] = 1;
        }
        if (bl) {
            return nArray;
        }
        nArray = new int[9][9];
        for (n3 = 0; n3 < this.matrix[n].length; ++n3) {
            if (n3 != n2 && this.matrix[n][n3] == n4 && this.matrix[n][n3] != 0) {
                bl = true;
            }
            nArray[n][n3] = 1;
        }
        if (bl) {
            return nArray;
        }
        nArray = new int[9][9];
        return nArray;
    }
}

