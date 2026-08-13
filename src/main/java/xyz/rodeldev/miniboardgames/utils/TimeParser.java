/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.utils;

import java.util.ArrayList;

public class TimeParser {
    public static long parseString(String string) {
        ArrayList<String> arrayList = new ArrayList<String>();
        int n = 0;
        for (int i = 0; i < string.length(); ++i) {
            String string2 = String.valueOf(string.charAt(i));
            if (!string2.matches("[a-zA-Z]")) continue;
            arrayList.add(string.substring(n, i + 1));
            n = i + 1;
        }
        long l = 0L;
        for (String string3 : arrayList) {
            char c = string3.charAt(string3.length() - 1);
            if (string3.length() == 1 || !String.valueOf(c).matches("[M,w,d,h,m,s]")) continue;
            long l2 = Math.abs(Integer.parseInt(string3.substring(0, string3.length() - 1)));
            switch (c) {
                case 's': {
                    l += l2 * 1000L;
                    break;
                }
                case 'm': {
                    l += l2 * 1000L * 60L;
                    break;
                }
                case 'h': {
                    l += l2 * 1000L * 3600L;
                    break;
                }
                case 'd': {
                    l += l2 * 1000L * 3600L * 24L;
                    break;
                }
                case 'w': {
                    l += l2 * 1000L * 3600L * 24L * 7L;
                }
            }
        }
        if (l == 0L) {
            return -1L;
        }
        return l;
    }
}

