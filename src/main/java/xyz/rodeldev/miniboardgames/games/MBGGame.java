/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games;

import java.util.HashMap;
import java.util.LinkedHashMap;
import xyz.rodeldev.miniboardgames.games.GameInfo;

public interface MBGGame
extends GameInfo {
    public String getDisplayName();

    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> var1);

    public String getGameInstructions();

    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> var1);

    public String getStringNode(String var1, String ... var2);

    public String getShortName();

    default public double getDefaultCost() {
        return 0.0;
    }

    default public boolean isRecordTime() {
        return false;
    }

    default public boolean isSingle() {
        return this.getMaxPlayers() == 1 && this.getMinPlayers() == 1;
    }
}

