/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.G2048;

public enum ColorSchema2048 {
    N2(15656154, 0),
    N4(15589576, 0),
    N8(15905145, new int[0]),
    N16(16094563, new int[0]),
    N32(16153695, new int[0]),
    N64(16145979, new int[0]),
    N128(15584557, new int[0]),
    N256(16445005, new int[0]),
    N512(0x700200, new int[0]),
    N1024(0x993333, new int[0]),
    N2048(15543267, new int[0]);

    public int bc;
    public int tc;

    private ColorSchema2048(int n2, int ... nArray) {
        this.bc = n2;
        this.tc = nArray.length == 0 ? 0xFFFFFF : nArray[0];
    }
}

