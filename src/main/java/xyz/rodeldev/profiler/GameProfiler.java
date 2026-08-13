/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.profiler;

import java.util.HashMap;
import xyz.rodeldev.profiler.PerformanceInfo;

public class GameProfiler {
    public static HashMap<String, PerformanceInfo> profiles = new HashMap();

    public static void register_action(String string, String string2, long l) {
        if (profiles.get(string) == null) {
            profiles.put(string, new PerformanceInfo());
        }
        profiles.get(string).addTiming(l);
    }
}

